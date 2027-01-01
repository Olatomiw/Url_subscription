package devtom.url_shortener.service;

import devtom.url_shortener.model.request.PrivilegeCreateRequest;
import devtom.url_shortener.model.request.PrivilegeUpdateRequest;
import devtom.url_shortener.model.response.PaginatedResponse;
import devtom.url_shortener.model.response.PrivilegeResponse;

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
