package devtom.userbilling.service;

import devtom.userbilling.model.request.PrivilegeCreateRequest;
import devtom.userbilling.model.request.PrivilegeUpdateRequest;
import devtom.userbilling.model.response.PaginatedResponse;
import devtom.userbilling.model.response.PrivilegeResponse;

import java.util.List;

public interface PrivilegeService {

    boolean addPrivilege(PrivilegeCreateRequest request);

    boolean updatePrivilege(PrivilegeUpdateRequest request);

    boolean deletePrivilege(Long id);

    PrivilegeResponse findPrivilegeById(Long id);

    PaginatedResponse<PrivilegeResponse> findAllPrivileges(int start, int limit);

    PaginatedResponse<PrivilegeResponse> findAllPrivilegesByStatus(List<String> statuses,
                                                                 int start,
                                                                 int limit);
}
