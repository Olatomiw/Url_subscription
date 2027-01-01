package devtom.url_shortener.service;

import devtom.url_shortener.model.request.RoleCreateRequest;
import devtom.url_shortener.model.request.RoleUpdateRequest;
import devtom.url_shortener.model.response.PaginatedResponse;
import devtom.url_shortener.model.response.RoleResponse;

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
