package devtom.url_shortener.model.request;

import devtom.url_shortener.model.enums.PlanCode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class PlanCreateRequest {

    @NotBlank(message = "Plan code cannot be blank")
    private String code;

    @NotBlank(message = "Plan name cannot be blank")
    @Size(max = 100, message = "Plan name cannot exceed 100 characters")
    private String name;

    @NotNull(message = "Descriptions cannot be null")
    @NotEmpty(message = "Descriptions cannot be blank")
    private Set<String> descriptions;
}
