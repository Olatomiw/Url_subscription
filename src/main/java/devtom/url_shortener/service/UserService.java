package devtom.url_shortener.service;

import devtom.url_shortener.model.request.UserChangePasswordRequest;
import devtom.url_shortener.model.request.UserCreateRequest;
import devtom.url_shortener.model.request.UserUpdateRequest;
import devtom.url_shortener.model.response.PaginatedResponse;
import devtom.url_shortener.model.response.UserResponse;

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
