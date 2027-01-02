package devtom.url_shortener.config;

import devtom.url_shortener.model.enums.AppStatus;
import devtom.url_shortener.model.enums.RoleName;
import devtom.url_shortener.persistence.entity.Role;
import devtom.url_shortener.persistence.entity.User;
import devtom.url_shortener.persistence.repository.RoleRepository;
import devtom.url_shortener.persistence.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DefaultDataSeeder implements CommandLineRunner {

    private static final String DEFAULT_ADMIN_USERNAME = "admin";
    private static final String DEFAULT_ADMIN_EMAIL = "admin@example.com";
    private static final String DEFAULT_ADMIN_PASSWORD = "admin123";
    private static final String DEFAULT_ADMIN_FIRST_NAME = "Admin";
    private static final String DEFAULT_ADMIN_LAST_NAME = "User";

    private static final String DEFAULT_USER_USERNAME = "user";
    private static final String DEFAULT_USER_EMAIL = "user@example.com";
    private static final String DEFAULT_USER_PASSWORD = "user123";
    private static final String DEFAULT_USER_FIRST_NAME = "Normal";
    private static final String DEFAULT_USER_LAST_NAME = "User";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        Role userRole = createRoleIfNotExists(RoleName.USER, false);
        Role adminRole = createRoleIfNotExists(RoleName.ADMIN, true);

        createUserIfNotExists(
                DEFAULT_ADMIN_USERNAME,
                DEFAULT_ADMIN_EMAIL,
                DEFAULT_ADMIN_PASSWORD,
                DEFAULT_ADMIN_FIRST_NAME,
                DEFAULT_ADMIN_LAST_NAME,
                true,
                Set.of(adminRole)
        );

        createUserIfNotExists(
                DEFAULT_USER_USERNAME,
                DEFAULT_USER_EMAIL,
                DEFAULT_USER_PASSWORD,
                DEFAULT_USER_FIRST_NAME,
                DEFAULT_USER_LAST_NAME,
                false,
                Set.of(userRole)
        );
    }

    @Transactional
    public User createUserIfNotExists(String username,
                                      String email,
                                      String rawPassword,
                                      String firstName,
                                      String lastName,
                                      boolean admin,
                                      Set<Role> roles) {
        return userRepository.findByUsername(username)
                .orElseGet(() -> {
                    User user = new User(
                            username,
                            email,
                            passwordEncoder.encode(rawPassword),
                            firstName,
                            lastName,
                            true,
                            admin,
                            new HashSet<>(roles)
                    );
                    user.setStatus(AppStatus.ACTIVE.getAppStatus());

                    return userRepository.save(user);
                });
    }

    private Role createRoleIfNotExists(RoleName roleName, boolean isAdminRole) {
        return roleRepository.findByName(roleName.name())
                .orElseGet(() -> roleRepository.save(Role.builder()
                        .name(roleName.name())
                        .isAdminRole(isAdminRole)
                        .build()));
    }
}
