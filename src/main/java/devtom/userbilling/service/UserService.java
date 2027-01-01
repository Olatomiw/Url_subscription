package devtom.userbilling.service;

import devtom.userbilling.model.request.UserChangePasswordRequest;
import devtom.userbilling.model.request.UserCreateRequest;
import devtom.userbilling.model.request.UserUpdateRequest;
import devtom.userbilling.model.response.PaginatedResponse;
import devtom.userbilling.model.response.UserResponse;

import java.util.List;

public interface UserService {

    boolean addUser(UserCreateRequest request);

    boolean updateUser(UserUpdateRequest request);

    boolean changePassword(UserChangePasswordRequest request);

    boolean changeUserEnabled(Long id, Boolean enabled);

    boolean deleteUser(Long id);

    UserResponse findLoggedInUser();

    PaginatedResponse<UserResponse> findAllUsers(int start, int limit, Boolean enabled);

    PaginatedResponse<UserResponse> findAllUsersByStatus(List<String> statuses,
                                                        int start,
                                                        int limit,
                                                        Boolean enabled);
}
