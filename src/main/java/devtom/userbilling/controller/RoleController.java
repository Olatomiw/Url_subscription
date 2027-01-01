package devtom.userbilling.controller;

import devtom.userbilling.model.request.RoleCreateRequest;
import devtom.userbilling.model.request.RoleUpdateRequest;
import devtom.userbilling.model.response.PaginatedResponse;
import devtom.userbilling.model.response.RoleResponse;
import devtom.userbilling.service.RoleService;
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
@RequestMapping("/role")
@Tag(name = "Role")
public class RoleController {

    private final RoleService roleService;

    @PostMapping("/add")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Boolean> addRole(@Valid @RequestBody RoleCreateRequest request) {
        return ResponseEntity.ok(roleService.addRole(request));
    }

    @PutMapping("/update")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Boolean> updateRole(@Valid @RequestBody RoleUpdateRequest request) {
        return ResponseEntity.ok(roleService.updateRole(request));
    }

    @PatchMapping("/delete")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Boolean> deleteRole(@RequestParam Long id) {
        return ResponseEntity.ok(roleService.deleteRole(id));
    }

    @GetMapping("/find-by-id")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<RoleResponse> findRoleById(@RequestParam Long id) {
        return ResponseEntity.ok(roleService.findRoleById(id));
    }

    @GetMapping("/find-all")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<PaginatedResponse<RoleResponse>> findAllRoles(
            @RequestParam(defaultValue = "1") int start,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(roleService.findAllRoles(start, limit));
    }

    @GetMapping("/find-all-by-status")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<PaginatedResponse<RoleResponse>> findAllRolesByStatus(
            @RequestParam List<String> status,
            @RequestParam(defaultValue = "1") int start,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(roleService.findAllRolesByStatus(status, start, limit));
    }
}
