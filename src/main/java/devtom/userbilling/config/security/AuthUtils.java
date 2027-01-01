package devtom.userbilling.config.security;

import devtom.userbilling.exception.CustomException;
import devtom.userbilling.persistence.entity.User;
import devtom.userbilling.persistence.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@RequiredArgsConstructor
public class AuthUtils {

    private final UserRepository userRepository;

    public Long getAuthUserId() {
        return getCurrentUserDetails().getId();
    }

    public String getAuthUserEmail() {
        return getCurrentUserDetails().getUsername();
    }

    public User getAuthUser() {
        return userRepository.findById(getAuthUserId())
                .orElseThrow(() -> new CustomException("User not found", HttpStatus.NOT_FOUND));
    }

    private CustomUserDetails getCurrentUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (Objects.isNull(authentication) || !authentication.isAuthenticated()) {
            throw new CustomException("User is not authenticated", HttpStatus.UNAUTHORIZED);
        }

        if (!(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new CustomException("User is not authenticated", HttpStatus.UNAUTHORIZED);
        }

        return userDetails;
    }
}
