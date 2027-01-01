package devtom.url_shortener.model.utils;

import devtom.url_shortener.exception.CustomException;
import devtom.url_shortener.model.enums.AppStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
public final class VUtils {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private VUtils() {
    }

    public static void validateNotNull(Object value, String fieldName) {
        if (Objects.isNull(value)) {
            throw new CustomException(fieldName + " cannot be null", HttpStatus.BAD_REQUEST);
        }
    }

    public static void validateNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new CustomException(fieldName + " cannot be blank", HttpStatus.BAD_REQUEST);
        }
    }

    public static void validatePositive(Long value, String fieldName) {
        validateNotNull(value, fieldName);
        if (value <= 0) {
            throw new CustomException(fieldName + " must be greater than zero", HttpStatus.BAD_REQUEST);
        }
    }

    public static <E extends Enum<E>> E validateEnum(String value, Class<E> enumType) {
        validateNotBlank(value, enumType.getSimpleName());

        try {
            return Enum.valueOf(enumType, value.trim());
        } catch (IllegalArgumentException exception) {
            throw new CustomException(
                    "Invalid " + enumType.getSimpleName() + " value: " + value
                            + ". Allowed values: " + Arrays.toString(enumType.getEnumConstants()),
                    HttpStatus.BAD_REQUEST
            );
        }
    }

    public static void validateAppStatuses(List<String>appStatuses){
        if (appStatuses == null || appStatuses.isEmpty()) {
            throw new CustomException("Statuses cannot be blank", HttpStatus.BAD_REQUEST);
        }
        Set<String> validStatuses = Arrays.stream(AppStatus.values())
                .map(AppStatus::getAppStatus)
                .collect(Collectors.toSet());

        for (String status : appStatuses) {
            if (!validStatuses.contains(status)) {
                throw new CustomException("Statuses is not valid", HttpStatus.BAD_REQUEST);
            }
        }

    }

    public static void validateStrongPassword(String password,
                                              String firstName,
                                              String lastName) {
        validateNotBlank(password, "Password");

        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new CustomException(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters long",
                    HttpStatus.BAD_REQUEST
            );
        }

        boolean hasLowercase = false;
        boolean hasUppercase = false;
        boolean hasNumber = false;
        boolean hasSymbol = false;

        for (char character : password.toCharArray()) {
            if (Character.isLowerCase(character)) {
                hasLowercase = true;
            } else if (Character.isUpperCase(character)) {
                hasUppercase = true;
            } else if (Character.isDigit(character)) {
                hasNumber = true;
            } else if (!Character.isWhitespace(character)) {
                hasSymbol = true;
            }
        }

        if (!hasLowercase) {
            throw new CustomException(
                    "Password must contain at least one lowercase letter",
                    HttpStatus.BAD_REQUEST
            );
        }

        if (!hasUppercase) {
            throw new CustomException(
                    "Password must contain at least one uppercase letter",
                    HttpStatus.BAD_REQUEST
            );
        }

        if (!hasNumber) {
            throw new CustomException(
                    "Password must contain at least one number",
                    HttpStatus.BAD_REQUEST
            );
        }

        if (!hasSymbol) {
            throw new CustomException(
                    "Password must contain at least one symbol",
                    HttpStatus.BAD_REQUEST
            );
        }

        validatePasswordDoesNotContainName(password, firstName, "first name");
        validatePasswordDoesNotContainName(password, lastName, "last name");
    }

    private static void validatePasswordDoesNotContainName(String password,
                                                           String name,
                                                           String nameLabel) {
        if (name == null || name.isBlank()) {
            return;
        }

        String normalizedPassword = password.toLowerCase(Locale.ROOT);
        String normalizedName = name.trim().toLowerCase(Locale.ROOT);

        if (normalizedPassword.contains(normalizedName)) {
            throw new CustomException(
                    "Password must not contain the " + nameLabel,
                    HttpStatus.BAD_REQUEST
            );
        }
    }
}
