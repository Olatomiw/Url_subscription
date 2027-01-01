package devtom.url_shortener.service;

import devtom.url_shortener.model.request.LoginRequest;
import devtom.url_shortener.model.response.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
