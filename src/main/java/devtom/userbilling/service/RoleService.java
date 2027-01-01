package devtom.userbilling.service;

import devtom.userbilling.model.request.RoleCreateRequest;
import devtom.userbilling.model.request.RoleUpdateRequest;
import devtom.userbilling.model.response.PaginatedResponse;
import devtom.userbilling.model.response.RoleResponse;

import java.util.List;

public interface RoleService {

    boolean addRole(RoleCreateRequest request);

    boolean updateRole(RoleUpdateRequest request);

    boolean deleteRole(Long id);

    RoleResponse findRoleById(Long id);

    PaginatedResponse<RoleResponse> findAllRoles(int start, int limit);

    PaginatedResponse<RoleResponse> findAllRolesByStatus(List<String> statuses,
                                                       int start,
                                                       int limit);
}
