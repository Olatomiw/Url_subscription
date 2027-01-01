package devtom.url_shortener.model.response;

import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class UserResponse extends BaseResponse{
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private boolean enabled;
    private Set<RoleResponse> roles;
}
