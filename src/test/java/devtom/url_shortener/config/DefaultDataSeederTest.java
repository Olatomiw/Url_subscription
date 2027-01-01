package devtom.url_shortener.config;

import devtom.url_shortener.model.enums.AppStatus;
import devtom.url_shortener.persistence.entity.Role;
import devtom.url_shortener.persistence.entity.User;
import devtom.url_shortener.persistence.repository.RoleRepository;
import devtom.url_shortener.persistence.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultDataSeederTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private DefaultDataSeeder defaultDataSeeder;

    @Test
    void seedsDefaultRolesAndUsers() {
        when(roleRepository.findByName("USER")).thenReturn(Optional.empty());
        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.empty());
        when(roleRepository.save(any(Role.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(userRepository.findByUsername("admin")).thenReturn(Optional.empty());
        when(userRepository.findByUsername("user")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("admin123")).thenReturn("encoded-admin-password");
        when(passwordEncoder.encode("user123")).thenReturn("encoded-user-password");
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        defaultDataSeeder.run();

        ArgumentCaptor<Role> roleCaptor = ArgumentCaptor.forClass(Role.class);
        verify(roleRepository, times(2)).save(roleCaptor.capture());
        List<Role> savedRoles = roleCaptor.getAllValues();
        assertEquals("USER", savedRoles.get(0).getName());
        assertFalse(savedRoles.get(0).isAdminRole());
        assertEquals("ADMIN", savedRoles.get(1).getName());
        assertTrue(savedRoles.get(1).isAdminRole());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(2)).save(userCaptor.capture());
        List<User> savedUsers = userCaptor.getAllValues();

        User savedAdmin = savedUsers.get(0);
        assertEquals("admin", savedAdmin.getUsername());
        assertEquals("admin@example.com", savedAdmin.getEmail());
        assertEquals("encoded-admin-password", savedAdmin.getPassword());
        assertEquals("Admin", savedAdmin.getFirstName());
        assertEquals("User", savedAdmin.getLastName());
        assertTrue(savedAdmin.isEnabled());
        assertEquals(AppStatus.ACTIVE.getAppStatus(), savedAdmin.getStatus());
        assertEquals(1, savedAdmin.getRoles().size());
        assertTrue(savedAdmin.getRoles().stream()
                .anyMatch(role -> "ADMIN".equals(role.getName())));

        User savedUser = savedUsers.get(1);
        assertEquals("user", savedUser.getUsername());
        assertEquals("user@example.com", savedUser.getEmail());
        assertEquals("encoded-user-password", savedUser.getPassword());
        assertEquals("Normal", savedUser.getFirstName());
        assertEquals("User", savedUser.getLastName());
        assertTrue(savedUser.isEnabled());
        assertEquals(AppStatus.ACTIVE.getAppStatus(), savedUser.getStatus());
        assertEquals(1, savedUser.getRoles().size());
        assertTrue(savedUser.getRoles().stream()
                .anyMatch(role -> "USER".equals(role.getName())));
    }

    @Test
    void doesNotRecreateExistingData() {
        Role userRole = Role.builder().name("USER").build();
        Role adminRole = Role.builder().name("ADMIN").isAdminRole(true).build();
        User admin = User.builder()
                .username("admin")
                .email("admin@example.com")
                .password("encoded-admin-password")
                .firstName("Admin")
                .lastName("User")
                .roles(new HashSet<>(Set.of(adminRole)))
                .build();
        User user = User.builder()
                .username("user")
                .email("user@example.com")
                .password("encoded-user-password")
                .firstName("Normal")
                .lastName("User")
                .roles(new HashSet<>(Set.of(userRole)))
                .build();
        when(roleRepository.findByName("USER")).thenReturn(Optional.of(userRole));
        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(adminRole));
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(userRepository.findByUsername("user")).thenReturn(Optional.of(user));

        defaultDataSeeder.run();

        verify(roleRepository, never()).save(any());
        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void createUserIfNotExistsCanCreateAnotherUser() {
        Role userRole = Role.builder().name("USER").build();
        when(userRepository.findByUsername("bob")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("secret123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User createdUser = defaultDataSeeder.createUserIfNotExists(
                "bob",
                "bob@example.com",
                "secret123",
                "Bob",
                "Builder",
                Set.of(userRole)
        );

        assertEquals("bob", createdUser.getUsername());
        assertEquals("bob@example.com", createdUser.getEmail());
        assertEquals("encoded-password", createdUser.getPassword());
        assertEquals("Bob", createdUser.getFirstName());
        assertEquals("Builder", createdUser.getLastName());
        assertTrue(createdUser.isEnabled());
        assertEquals(AppStatus.ACTIVE.getAppStatus(), createdUser.getStatus());
        assertTrue(createdUser.getRoles().contains(userRole));
        verify(userRepository).save(createdUser);
        verify(passwordEncoder).encode("secret123");
    }
}
