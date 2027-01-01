package devtom.url_shortener.service.impl;

import devtom.url_shortener.exception.CustomException;
import devtom.url_shortener.model.enums.AppStatus;
import devtom.url_shortener.model.request.PrivilegeCreateRequest;
import devtom.url_shortener.model.request.PrivilegeUpdateRequest;
import devtom.url_shortener.model.response.PaginatedResponse;
import devtom.url_shortener.model.response.PrivilegeResponse;
import devtom.url_shortener.model.utils.ModelMapperUtils;
import devtom.url_shortener.model.utils.VUtils;
import devtom.url_shortener.persistence.entity.Privilege;
import devtom.url_shortener.persistence.repository.PrivilegeRepository;
import devtom.url_shortener.service.PrivilegeService;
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
public class PrivilegeServiceImpl implements PrivilegeService {

    private static final String ACTIVE_STATUS = AppStatus.ACTIVE.getAppStatus();

    private final PrivilegeRepository privilegeRepository;

    @Override
    @Transactional
    public boolean addPrivilege(PrivilegeCreateRequest request) {
        String name = request.getName().trim();

        if (privilegeRepository.existsByName(name)) {
            throw new CustomException("Privilege already exists: " + name, HttpStatus.CONFLICT);
        }

        String description = request.getDescription();
        if (description != null) {
            description = description.trim();
        }

        Privilege privilege = Privilege.builder()
                .name(name)
                .description(description)
                .build();

        privilegeRepository.save(privilege);
        return true;
    }

    @Override
    @Transactional
    public boolean updatePrivilege(PrivilegeUpdateRequest request) {
        Privilege privilege = getActivePrivilege(request.getId());

        String name = request.getName().trim();
        if (privilegeRepository.existsByNameAndIdNot(name, privilege.getId())) {
            throw new CustomException("Privilege already exists: " + name, HttpStatus.CONFLICT);
        }

        String description = request.getDescription();
        if (description != null) {
            description = description.trim();
        }

        privilege.setName(name);
        privilege.setDescription(description);
        privilegeRepository.save(privilege);
        return true;
    }

    @Override
    @Transactional
    public boolean deletePrivilege(Long id) {
        Privilege privilege = getActivePrivilege(id);
        privilege.setStatus(AppStatus.DELETED.getAppStatus());
        privilegeRepository.save(privilege);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public PrivilegeResponse findPrivilegeById(Long id) {
        return ModelMapperUtils.map(getActivePrivilege(id), PrivilegeResponse.class);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<PrivilegeResponse> findAllPrivileges(int start, int limit) {
        Pageable pageable = getPageable(start, limit);
        Page<Privilege> privileges = privilegeRepository.findAll(pageable);
        return ModelMapperUtils.mapPage(privileges, PrivilegeResponse.class);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<PrivilegeResponse> findAllPrivilegesByStatus(List<String> statuses,
                                                                         int start,
                                                                         int limit) {
        Set<String> validatedStatuses = validateStatuses(statuses);
        Pageable pageable = getPageable(start, limit);
        Page<Privilege> privileges = privilegeRepository.findByStatusIn(validatedStatuses, pageable);
        return ModelMapperUtils.mapPage(privileges, PrivilegeResponse.class);
    }

    private Privilege getActivePrivilege(Long id) {
        if (Objects.isNull(id)) {
            throw new CustomException("Privilege ID cannot be null", HttpStatus.BAD_REQUEST);
        }

        Privilege privilege = privilegeRepository.findById(id)
                .orElseThrow(() -> new CustomException("Privilege not found: " + id, HttpStatus.NOT_FOUND));

        if (!ACTIVE_STATUS.equals(privilege.getStatus())) {
            throw new CustomException("Privilege not found: " + id, HttpStatus.NOT_FOUND);
        }

        return privilege;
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
