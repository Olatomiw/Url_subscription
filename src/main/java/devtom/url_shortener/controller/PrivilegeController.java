package devtom.url_shortener.controller;

import devtom.url_shortener.model.request.PrivilegeCreateRequest;
import devtom.url_shortener.model.request.PrivilegeUpdateRequest;
import devtom.url_shortener.model.response.PaginatedResponse;
import devtom.url_shortener.model.response.PrivilegeResponse;
import devtom.url_shortener.service.PrivilegeService;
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
@RequestMapping("/privilege")
@Tag(name = "Privilege")
public class PrivilegeController {

    private final PrivilegeService privilegeService;

    @PostMapping("/add")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Boolean> addPrivilege(@Valid @RequestBody PrivilegeCreateRequest request) {
        return ResponseEntity.ok(privilegeService.addPrivilege(request));
    }

    @PutMapping("/update")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Boolean> updatePrivilege(@Valid @RequestBody PrivilegeUpdateRequest request) {
        return ResponseEntity.ok(privilegeService.updatePrivilege(request));
    }

    @PatchMapping("/delete")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Boolean> deletePrivilege(@RequestParam Long id) {
        return ResponseEntity.ok(privilegeService.deletePrivilege(id));
    }

    @GetMapping("/find-by-id")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<PrivilegeResponse> findPrivilegeById(@RequestParam Long id) {
        return ResponseEntity.ok(privilegeService.findPrivilegeById(id));
    }

    @GetMapping("/find-all")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<PaginatedResponse<PrivilegeResponse>> findAllPrivileges(
            @RequestParam(defaultValue = "1") int start,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(privilegeService.findAllPrivileges(start, limit));
    }

    @GetMapping("/find-all-by-status")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<PaginatedResponse<PrivilegeResponse>> findAllPrivilegesByStatus(
            @RequestParam List<String> status,
            @RequestParam(defaultValue = "1") int start,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(
                privilegeService.findAllPrivilegesByStatus(status, start, limit)
        );
    }
}
