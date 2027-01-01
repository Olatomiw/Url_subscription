package devtom.url_shortener.model.utils;

import devtom.url_shortener.exception.CustomException;
import devtom.url_shortener.model.enums.AppStatus;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VUtilsTest {

    @Test
    void validateEnumReturnsMatchingConstant() {
        assertEquals(AppStatus.ACTIVE, VUtils.validateEnum("ACTIVE", AppStatus.class));
    }

    @Test
    void validateEnumRejectsUnknownValue() {
        CustomException exception = assertThrows(
                CustomException.class,
                () -> VUtils.validateEnum("UNKNOWN", AppStatus.class)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    @Test
    void validateStrongPasswordAcceptsValidPassword() {
        assertDoesNotThrow(() ->
                VUtils.validateStrongPassword("Str0ng@Pass!", "Alice", "Smith"));
    }

    @Test
    void validateStrongPasswordRejectsShortPassword() {
        CustomException exception = assertThrows(
                CustomException.class,
                () -> VUtils.validateStrongPassword("Aa1@b", "Alice", "Smith")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    @Test
    void validateStrongPasswordRejectsMissingCharacterTypes() {
        CustomException noLowercase = assertThrows(
                CustomException.class,
                () -> VUtils.validateStrongPassword("STR0NG@PASS!", "Alice", "Smith")
        );
        assertEquals(HttpStatus.BAD_REQUEST, noLowercase.getStatus());

        CustomException noUppercase = assertThrows(
                CustomException.class,
                () -> VUtils.validateStrongPassword("str0ng@pass!", "Alice", "Smith")
        );
        assertEquals(HttpStatus.BAD_REQUEST, noUppercase.getStatus());

        CustomException noNumber = assertThrows(
                CustomException.class,
                () -> VUtils.validateStrongPassword("Str@ngPass!", "Alice", "Smith")
        );
        assertEquals(HttpStatus.BAD_REQUEST, noNumber.getStatus());

        CustomException noSymbol = assertThrows(
                CustomException.class,
                () -> VUtils.validateStrongPassword("Str0ngPass1", "Alice", "Smith")
        );
        assertEquals(HttpStatus.BAD_REQUEST, noSymbol.getStatus());
    }

    @Test
    void validateStrongPasswordRejectsFirstNameCaseInsensitively() {
        CustomException exception = assertThrows(
                CustomException.class,
                () -> VUtils.validateStrongPassword("xAlice@123", "Alice", "Smith")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    @Test
    void validateStrongPasswordRejectsLastNameCaseInsensitively() {
        CustomException exception = assertThrows(
                CustomException.class,
                () -> VUtils.validateStrongPassword("xY7@smithZ", "Alice", "Smith")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    @Test
    void validateNotNullRejectsNull() {
        CustomException exception = assertThrows(
                CustomException.class,
                () -> VUtils.validateNotNull(null, "User ID")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    @Test
    void validateNotBlankRejectsBlank() {
        CustomException exception = assertThrows(
                CustomException.class,
                () -> VUtils.validateNotBlank("   ", "Username")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    @Test
    void validatePositiveRejectsZero() {
        CustomException exception = assertThrows(
                CustomException.class,
                () -> VUtils.validatePositive(0L, "User ID")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }
}
