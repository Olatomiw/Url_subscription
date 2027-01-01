package devtom.url_shortener.model.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class RoleResponse extends BaseResponse{

    private String name;
    private boolean isAdminRole;
    private Set<PrivilegeResponse> privileges;

    @JsonProperty("isAdminRole")
    public boolean isAdminRole() {
        return isAdminRole;
    }

    @JsonProperty("isAdminRole")
    public void setAdminRole(boolean isAdminRole) {
        this.isAdminRole = isAdminRole;
    }
}
