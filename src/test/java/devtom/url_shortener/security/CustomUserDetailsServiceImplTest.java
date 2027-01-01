package devtom.url_shortener.security;

import devtom.url_shortener.config.security.CustomUserDetailsServiceImpl;
import devtom.url_shortener.model.enums.AppStatus;
import devtom.url_shortener.persistence.entity.User;
import devtom.url_shortener.persistence.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceImplTest {

    private static final String EMAIL = "alice@example.com";

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsServiceImpl customUserDetailsServiceImpl;

    @Test
    void loadsActiveUser() {
        User user = user("ACTIVE", true);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        UserDetails userDetails = customUserDetailsServiceImpl.loadUserByUsername(EMAIL);

        assertEquals(EMAIL, userDetails.getUsername());
        assertTrue(userDetails.isEnabled());
    }

    @Test
    void rejectsInactiveStatus() {
        User user = user(AppStatus.INACTIVE.getAppStatus(), true);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        assertThrows(UsernameNotFoundException.class,
                () -> customUserDetailsServiceImpl.loadUserByUsername(EMAIL));
    }

    @Test
    void rejectsDisabledUser() {
        User user = user(AppStatus.ACTIVE.getAppStatus(), false);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        assertThrows(UsernameNotFoundException.class,
                () -> customUserDetailsServiceImpl.loadUserByUsername(EMAIL));
    }

    @Test
    void rejectsMissingUser() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> customUserDetailsServiceImpl.loadUserByUsername(EMAIL));
    }

    private User user(String status, boolean enabled) {
        User user = new User();
        user.setUsername("alice");
        user.setEmail(EMAIL);
        user.setPassword("encoded-password");
        user.setEnabled(enabled);
        user.setStatus(status);
        return user;
    }
}
