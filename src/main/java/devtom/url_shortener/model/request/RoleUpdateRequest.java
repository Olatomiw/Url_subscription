package devtom.url_shortener.model.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class RoleUpdateRequest {

    @NotNull(message = "Role ID cannot be null")
    private Long id;

    @NotBlank(message = "Role name cannot be blank")
    @Size(max = 50, message = "Role name cannot exceed 50 characters")
    private String name;

    private boolean isAdminRole;

    @NotNull(message = "Privilege IDs cannot be null")
    @NotEmpty(message = "Privilege IDs cannot be empty")
    private Set<Long> privilegeIds;

    @JsonProperty("isAdminRole")
    public boolean isAdminRole() {
        return isAdminRole;
    }

    @JsonProperty("isAdminRole")
    public void setAdminRole(boolean isAdminRole) {
        this.isAdminRole = isAdminRole;
    }
}
