package devtom.url_shortener.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PrivilegeUpdateRequest {

    @NotNull(message = "Privilege ID cannot be null")
    private Long id;

    @NotBlank(message = "Privilege name cannot be blank")
    @Size(max = 100, message = "Privilege name cannot exceed 100 characters")
    private String name;

    @Size(max = 120, message = "Privilege description cannot exceed 120 characters")
    private String description;
}
