package devtom.url_shortener.service.impl;

import devtom.url_shortener.config.security.AuthUtils;
import devtom.url_shortener.exception.CustomException;
import devtom.url_shortener.model.enums.AppStatus;
import devtom.url_shortener.model.request.ShortLinkCreateRequest;
import devtom.url_shortener.model.response.ShortLinkResponse;
import devtom.url_shortener.model.utils.ModelMapperUtils;
import devtom.url_shortener.persistence.entity.ShortLink;
import devtom.url_shortener.persistence.entity.User;
import devtom.url_shortener.persistence.repository.ShortLinkRepository;
import devtom.url_shortener.persistence.repository.UserRepository;
import devtom.url_shortener.service.ShortLinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.URISyntaxException;
import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
public class ShortLinkServiceImpl implements ShortLinkService {

    private static final int SHORT_CODE_LENGTH = 6;
    private static final int MAX_CODE_GENERATION_ATTEMPTS = 10;
    private static final String SHORT_CODE_CHARACTERS =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final ShortLinkRepository shortLinkRepository;
    private final UserRepository userRepository;


    @Override
    @Transactional
    public ShortLinkResponse addShortLink(ShortLinkCreateRequest request) {
        String originalUrl = normalizeAndValidateOriginalUrl(request.getOriginalUrl());
        User owner = getUser();

        ShortLink shortLink = ShortLink.builder()
                .originalUrl(originalUrl)
                .shortCode(generateUniqueShortCode())
                .owner(owner)
                .build();
        ShortLink save = shortLinkRepository.save(shortLink);

        return ModelMapperUtils.map(save, ShortLinkResponse.class);
    }

    private String generateUniqueShortCode() {
        for (int attempt = 0; attempt < MAX_CODE_GENERATION_ATTEMPTS; attempt++) {
            String shortCode = generateShortCode();

            if (!shortLinkRepository.existsByShortCode(shortCode)) {
                return shortCode;
            }
        }

        throw new CustomException(
                "Could not generate a unique short code",
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }

    private String generateShortCode() {
        StringBuilder shortCode = new StringBuilder(SHORT_CODE_LENGTH);

        for (int position = 0; position < SHORT_CODE_LENGTH; position++) {
            shortCode.append(SHORT_CODE_CHARACTERS.charAt(
                    SECURE_RANDOM.nextInt(SHORT_CODE_CHARACTERS.length())
            ));
        }

        return shortCode.toString();
    }

    private String normalizeAndValidateOriginalUrl(String originalUrl) {
        String trimmedUrl = originalUrl == null ? "" : originalUrl.trim();

        try {
            URI uri = new URI(trimmedUrl);
            String scheme = uri.getScheme();

            if (scheme == null
                    || uri.getHost() == null
                    || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) {
                throw invalidUrlException();
            }
        } catch (URISyntaxException exception) {
            throw invalidUrlException();
        }

        return trimmedUrl;
    }

    private CustomException invalidUrlException() {
        return new CustomException(
                "Original URL must be a valid HTTP or HTTPS URL",
                HttpStatus.BAD_REQUEST
        );
    }

    private User getUser(){
        Long authUserId = AuthUtils.getAuthUserId();
        User user = userRepository.findById(authUserId)
                .orElseThrow(() -> new CustomException("User not found", HttpStatus.BAD_REQUEST));

        if (!AppStatus.ACTIVE.getAppStatus().equals(user.getStatus())) {
            throw new CustomException("app.exception.user.invalid",
                    HttpStatus.BAD_REQUEST
            );
        }

        return user;
    }

    private User getAdminUser(){
        User user = getUser();

        if(!user.isAdmin()){
            throw new CustomException(
                    "app.exception.user.invalid", HttpStatus.BAD_REQUEST);
        }
        return user;
    }

    private User getNonAdminUser(){
        User user = getUser();

        if(user.isAdmin()){
            throw new CustomException(
                    "app.exception.user.invalid", HttpStatus.BAD_REQUEST);
        }
        return user;
    }
}
