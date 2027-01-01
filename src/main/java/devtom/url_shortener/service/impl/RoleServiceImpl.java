package devtom.url_shortener.service.impl;

import devtom.url_shortener.exception.CustomException;
import devtom.url_shortener.model.enums.AppStatus;
import devtom.url_shortener.model.request.RoleCreateRequest;
import devtom.url_shortener.model.request.RoleUpdateRequest;
import devtom.url_shortener.model.response.PaginatedResponse;
import devtom.url_shortener.model.response.PrivilegeResponse;
import devtom.url_shortener.model.response.RoleResponse;
import devtom.url_shortener.model.utils.ModelMapperUtils;
import devtom.url_shortener.model.utils.VUtils;
import devtom.url_shortener.persistence.entity.Privilege;
import devtom.url_shortener.persistence.entity.Role;
import devtom.url_shortener.persistence.repository.PrivilegeRepository;
import devtom.url_shortener.persistence.repository.RoleRepository;
import devtom.url_shortener.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private static final String ACTIVE_STATUS = AppStatus.ACTIVE.getAppStatus();

    private final RoleRepository roleRepository;
    private final PrivilegeRepository privilegeRepository;

    @Override
    @Transactional
    public boolean addRole(RoleCreateRequest request) {
        String name = request.getName().trim();

        if (roleRepository.existsByName(name)) {
            throw new CustomException("Role already exists: " + name, HttpStatus.CONFLICT);
        }

        Set<Privilege> privileges = resolveActivePrivileges(request.getPrivilegeIds());

        Role role = Role.builder()
                .name(name)
                .isAdminRole(request.isAdminRole())
                .privileges(privileges)
                .build();

        roleRepository.save(role);
        return true;
    }

    @Override
    @Transactional
    public boolean updateRole(RoleUpdateRequest request) {
        Role role = getActiveRole(request.getId());

        String name = request.getName().trim();
        if (roleRepository.existsByNameAndIdNot(name, role.getId())) {
            throw new CustomException("Role already exists: " + name, HttpStatus.CONFLICT);
        }

        Set<Privilege> privileges = resolveActivePrivileges(request.getPrivilegeIds());

        role.setName(name);
        role.setAdminRole(request.isAdminRole());
        role.setPrivileges(privileges);
        roleRepository.save(role);
        return true;
    }

    @Override
    @Transactional
    public boolean deleteRole(Long id) {
        Role role = getActiveRole(id);
        role.setStatus(AppStatus.DELETED.getAppStatus());
        roleRepository.save(role);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponse findRoleById(Long id) {
        return mapToRoleResponse(getActiveRole(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<RoleResponse> findAllRoles(int start, int limit) {
        Pageable pageable = getPageable(start, limit);
        Page<Role> roles = roleRepository.findAll(pageable);
        return ModelMapperUtils.mapPage(roles, this::mapToRoleResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<RoleResponse> findAllRolesByStatus(List<String> statuses,
                                                               int start,
                                                               int limit) {
        Set<String> validatedStatuses = validateStatuses(statuses);
        Pageable pageable = getPageable(start, limit);
        Page<Role> roles = roleRepository.findByStatusIn(validatedStatuses, pageable);
        return ModelMapperUtils.mapPage(roles, this::mapToRoleResponse);
    }

    private Role getActiveRole(Long id) {
        if (Objects.isNull(id)) {
            throw new CustomException("Role ID cannot be null", HttpStatus.BAD_REQUEST);
        }

        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new CustomException("Role not found: " + id, HttpStatus.NOT_FOUND));

        if (!ACTIVE_STATUS.equals(role.getStatus())) {
            throw new CustomException("Role not found: " + id, HttpStatus.NOT_FOUND);
        }

        return role;
    }

    private Set<Privilege> resolveActivePrivileges(Set<Long> privilegeIds) {
        if (privilegeIds == null || privilegeIds.isEmpty()) {
            return new HashSet<>();
        }

        List<Privilege> privileges = privilegeRepository.findAllById(privilegeIds);
        Set<Long> activeIds = new HashSet<>();

        privileges.forEach(privilege -> {
            if (ACTIVE_STATUS.equals(privilege.getStatus())) {
                activeIds.add(privilege.getId());
            }
        });

        if (activeIds.size() != privilegeIds.size()) {
            Set<Long> invalidIds = new HashSet<>(privilegeIds);
            invalidIds.removeAll(activeIds);
            throw new CustomException("Privileges not found: " + invalidIds, HttpStatus.BAD_REQUEST);
        }

        return new HashSet<>(privileges);
    }

    private RoleResponse mapToRoleResponse(Role role) {
        RoleResponse response =
                ModelMapperUtils.map(role, RoleResponse.class, "privileges");
        response.setPrivileges(mapActivePrivileges(role));
        return response;
    }

    private Set<PrivilegeResponse> mapActivePrivileges(Role role) {
        Set<PrivilegeResponse> privileges = new HashSet<>();
        role.getPrivileges().forEach(privilege -> {
            if (ACTIVE_STATUS.equals(privilege.getStatus())) {
                privileges.add(ModelMapperUtils.map(privilege, PrivilegeResponse.class));
            }
        });
        return privileges;
    }

    private Pageable getPageable(int start, int limit) {
        if (start < 1) {
            throw new CustomException("Start must be at least 1", HttpStatus.BAD_REQUEST);
        }

        if (limit < 1) {
            throw new CustomException("Limit must be at least 1", HttpStatus.BAD_REQUEST);
        }

        return PageRequest.of(start - 1, limit, Sort.by(Sort.Order.desc("id")));
    }

    private Set<String> validateStatuses(List<String> statuses) {
        if (Objects.isNull(statuses) || statuses.isEmpty()) {
            throw new CustomException("Status list cannot be empty", HttpStatus.BAD_REQUEST);
        }

        Set<String> validatedStatuses = new HashSet<>();
        statuses.forEach(status -> validatedStatuses.add(
                VUtils.validateEnum(status, AppStatus.class).name()
        ));
        return validatedStatuses;
    }
}
