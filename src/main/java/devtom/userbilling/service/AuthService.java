package devtom.userbilling.service;

import devtom.userbilling.model.request.LoginRequest;
import devtom.userbilling.model.response.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
