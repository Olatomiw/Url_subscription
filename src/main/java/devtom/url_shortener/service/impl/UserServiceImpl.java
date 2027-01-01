package devtom.url_shortener.service.impl;

import devtom.url_shortener.config.security.AuthUtils;
import devtom.url_shortener.exception.CustomException;
import devtom.url_shortener.model.enums.AppStatus;
import devtom.url_shortener.model.enums.RoleName;
import devtom.url_shortener.model.request.UserChangePasswordRequest;
import devtom.url_shortener.model.request.UserCreateRequest;
import devtom.url_shortener.model.request.UserUpdateRequest;
import devtom.url_shortener.model.response.PaginatedResponse;
import devtom.url_shortener.model.response.UserResponse;
import devtom.url_shortener.model.utils.ModelMapperUtils;
import devtom.url_shortener.model.utils.VUtils;
import devtom.url_shortener.persistence.entity.Role;
import devtom.url_shortener.persistence.entity.User;
import devtom.url_shortener.persistence.repository.RoleRepository;
import devtom.url_shortener.persistence.repository.UserRepository;
import devtom.url_shortener.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthUtils authUtils;

    @Override
    @Transactional
    public boolean addUser(UserCreateRequest request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim();
        String firstName = request.getFirstName().trim();
        String lastName = request.getLastName().trim();

        VUtils.validateStrongPassword(request.getPassword(), firstName, lastName);

        if (userRepository.existsByUsername(username)) {
            throw new CustomException("Username already exists: " + username, HttpStatus.CONFLICT);
        }

        if (userRepository.existsByEmail(email)) {
            throw new CustomException("Email already exists: " + email, HttpStatus.CONFLICT);
        }

        Role userRole = roleRepository.findByName(RoleName.USER.name())
                .filter(role -> AppStatus.ACTIVE.getAppStatus().equals(role.getStatus()))
                .orElseThrow(() -> new CustomException(
                        "Role not found: " + RoleName.USER.name(),
                        HttpStatus.INTERNAL_SERVER_ERROR
                ));

        User user = User.builder()
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(firstName)
                .lastName(lastName)
                .enabled(true)
                .roles(Set.of(userRole))
                .build();
        userRepository.save(user);
        return true;
    }

    @Override
    @Transactional
    public boolean updateUser(UserUpdateRequest request) {
        User user = getUser();

        String username = request.getUsername().trim();
        String email = request.getEmail().trim();
        String firstName = request.getFirstName().trim();
        String lastName = request.getLastName().trim();

        if (userRepository.existsByUsernameAndIdNot(username, user.getId())) {
            throw new CustomException("Username already exists: " + username, HttpStatus.CONFLICT);
        }

        if (userRepository.existsByEmailAndIdNot(email, user.getId())) {
            throw new CustomException("Email already exists: " + email, HttpStatus.CONFLICT);
        }

        user.setUsername(username);
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        userRepository.save(user);
        return true;
    }

    @Override
    @Transactional
    public boolean changePassword(UserChangePasswordRequest request) {
        User user = getUser();

        if (!Objects.equals(request.getNewPassword(), request.getConfirmNewPassword())) {
            throw new CustomException(
                    "New password and confirm new password do not match",
                    HttpStatus.BAD_REQUEST
            );
        }

        VUtils.validateStrongPassword(request.getNewPassword(), user.getFirstName(), user.getLastName());

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        return true;
    }

    @Override
    @Transactional
    public boolean changeUserEnabled(Long id, Boolean enabled) {
        if (Objects.isNull(id)) {
            throw new CustomException("User ID cannot be null", HttpStatus.BAD_REQUEST);
        }

        if (Objects.isNull(enabled)) {
            throw new CustomException("Enabled flag cannot be null", HttpStatus.BAD_REQUEST);
        }

        User user = getTargetUser(id);
        user.setEnabled(enabled);
        userRepository.save(user);
        return true;
    }

    @Override
    @Transactional
    public boolean deleteUser(Long id) {
        User user = getTargetUser(id);
        user.setStatus(AppStatus.DELETED.getAppStatus());
        userRepository.save(user);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse findLoggedInUser() {
        User user = getUser();
        return ModelMapperUtils.map(user, UserResponse.class);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<UserResponse> findAllUsers(int start, int limit, Boolean enabled) {
        if(Objects.isNull(enabled)){
            throw new CustomException("boolean value cannot be null",HttpStatus.BAD_REQUEST);
        }
        Page<User> users = userRepository.findByEnabled(enabled,
                PageRequest.of(start - 1, limit, Sort.by(Sort.Order.desc("id"))));
        return ModelMapperUtils.mapPage(users, UserResponse.class);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<UserResponse> findAllUsersByStatus(List<String> statuses, int start, int limit, Boolean enabled) {
        VUtils.validateAppStatuses(statuses);
        if(Objects.isNull(enabled)){
            throw new CustomException("boolean value cannot be null",HttpStatus.BAD_REQUEST);
        }
        Page<User> users = userRepository.findByStatusInAndEnabled(statuses, enabled, PageRequest.of(start - 1, limit, Sort.by(Sort.Order.desc("id"))));
        return ModelMapperUtils.mapPage(users, UserResponse.class);
    }

    private User getUser() {
        Long userId = authUtils.getAuthUserId();
        return userRepository.findById(userId)
                .orElseThrow(() -> new CustomException("User not found", HttpStatus.NOT_FOUND));
    }

    private User getTargetUser(Long id) {
        if (Objects.isNull(id)) {
            throw new CustomException("User ID cannot be null", HttpStatus.BAD_REQUEST);
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new CustomException("User not found: " + id, HttpStatus.NOT_FOUND));

        if (!AppStatus.ACTIVE.getAppStatus().equals(user.getStatus())) {
            throw new CustomException("User not found: " + id, HttpStatus.NOT_FOUND);
        }

        return user;
    }

    private Pageable getPageable(int start, int limit) {
        return PageRequest.of(start - 1, limit, Sort.by(Sort.Order.desc("id")));
    }

}
