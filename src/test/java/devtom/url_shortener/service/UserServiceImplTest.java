package devtom.url_shortener.service;

import devtom.url_shortener.exception.CustomException;
import devtom.url_shortener.model.enums.AppStatus;
import devtom.url_shortener.model.request.UserCreateRequest;
import devtom.url_shortener.persistence.entity.Role;
import devtom.url_shortener.persistence.entity.User;
import devtom.url_shortener.persistence.repository.RoleRepository;
import devtom.url_shortener.persistence.repository.UserRepository;
import devtom.url_shortener.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void addsUserWithUserRoleAndEncodedPassword() {
        Role userRole = Role.builder().name("USER").build();
        when(userRepository.existsByUsername("alice")).thenReturn(false);
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(roleRepository.findByName("USER")).thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode("Str0ng@Pass!")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        boolean result = userService.addUser(request());

        assertTrue(result);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();

        assertEquals("alice", savedUser.getUsername());
        assertEquals("alice@example.com", savedUser.getEmail());
        assertEquals("encoded-password", savedUser.getPassword());
        assertEquals("Alice", savedUser.getFirstName());
        assertEquals("Smith", savedUser.getLastName());
        assertEquals(AppStatus.ACTIVE.getAppStatus(), savedUser.getStatus());
        assertTrue(savedUser.isEnabled());
        assertEquals(1, savedUser.getRoles().size());
        assertTrue(savedUser.getRoles().contains(userRole));
    }

    @Test
    void rejectsDuplicateUsername() {
        when(userRepository.existsByUsername("alice")).thenReturn(true);

        CustomException exception = assertThrows(
                CustomException.class,
                () -> userService.addUser(request())
        );
        assertEquals(HttpStatus.CONFLICT, exception.getStatus());

        verify(userRepository, never()).save(any());
        verifyNoInteractions(roleRepository, passwordEncoder);
    }

    @Test
    void rejectsDuplicateEmail() {
        when(userRepository.existsByUsername("alice")).thenReturn(false);
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(true);

        CustomException exception = assertThrows(
                CustomException.class,
                () -> userService.addUser(request())
        );
        assertEquals(HttpStatus.CONFLICT, exception.getStatus());

        verify(userRepository, never()).save(any());
        verifyNoInteractions(roleRepository, passwordEncoder);
    }

    @Test
    void rejectsWhenDefaultUserRoleIsMissing() {
        when(userRepository.existsByUsername("alice")).thenReturn(false);
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(roleRepository.findByName("USER")).thenReturn(Optional.empty());

        CustomException exception = assertThrows(
                CustomException.class,
                () -> userService.addUser(request())
        );
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatus());

        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void rejectsWeakPassword() {
        UserCreateRequest request = request();
        request.setPassword("weakpass");

        CustomException exception = assertThrows(
                CustomException.class,
                () -> userService.addUser(request)
        );
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());

        verifyNoInteractions(userRepository, roleRepository, passwordEncoder);
    }

    private UserCreateRequest request() {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("alice");
        request.setEmail("alice@example.com");
        request.setPassword("Str0ng@Pass!");
        request.setFirstName("Alice");
        request.setLastName("Smith");
        return request;
    }
}
