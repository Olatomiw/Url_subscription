package devtom.url_shortener.controller;

import devtom.url_shortener.model.request.UserChangePasswordRequest;
import devtom.url_shortener.model.request.UserCreateRequest;
import devtom.url_shortener.model.request.UserUpdateRequest;
import devtom.url_shortener.model.response.PaginatedResponse;
import devtom.url_shortener.model.response.UserResponse;
import devtom.url_shortener.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/user")
@Tag(name = "User")
public class UserController {

    private final UserService userService;

    @PostMapping("/add")
    public ResponseEntity<Boolean> addUser(@Valid @RequestBody UserCreateRequest request) {
        return ResponseEntity.ok(userService.addUser(request));
    }

    @PutMapping("/update")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Boolean> updateUser(@Valid @RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok(userService.updateUser(request));
    }

    @PatchMapping("/delete")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Boolean> deleteUser(@RequestParam Long id) {
        return ResponseEntity.ok(userService.deleteUser(id));
    }

    @PutMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Boolean> changePassword(
            @Valid @RequestBody UserChangePasswordRequest request) {
        return ResponseEntity.ok(userService.changePassword(request));
    }

    @PatchMapping("/update-enabled")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Boolean> updateUserEnabled(
            @RequestParam Long id,
            @RequestParam Boolean enabled) {
        return ResponseEntity.ok(userService.changeUserEnabled(id, enabled));
    }

    @GetMapping("/find-all")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<PaginatedResponse<UserResponse>> findAllUsers(
            @RequestParam(defaultValue = "1") int start,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) Boolean enabled) {
        return ResponseEntity.ok(userService.findAllUsers(start, limit, enabled));
    }

    @GetMapping("/find-all-by-status")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<PaginatedResponse<UserResponse>> findAllUsersByStatus(
            @RequestParam List<String> status,
            @RequestParam(defaultValue = "1") int start,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) Boolean enabled) {
        return ResponseEntity.ok(
                userService.findAllUsersByStatus(status, start, limit, enabled)
        );
    }

    @GetMapping("/get-logged-in-user")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponse> getLoggedInUser() {
        return ResponseEntity.ok(userService.findLoggedInUser());
    }
}
