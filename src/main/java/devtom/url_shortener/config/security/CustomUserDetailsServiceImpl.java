package devtom.url_shortener.config.security;

import devtom.url_shortener.persistence.entity.User;
import devtom.url_shortener.model.enums.AppStatus;
import devtom.url_shortener.persistence.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        if (!user.isEnabled()
                || !AppStatus.ACTIVE.getAppStatus().equals(user.getStatus())) {
            throw new UsernameNotFoundException("User is not active: " + email);
        }

        return new CustomUserDetails(user);
    }
}
