package devtom.url_shortener.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlanUpdateRequest {

    @NotNull(message = "Plan ID cannot be null")
    private Long id;

    @NotBlank(message = "Plan name cannot be blank")
    @Size(max = 100, message = "Plan name cannot exceed 100 characters")
    private String name;

    @NotNull(message = "Active cannot be null")
    private Boolean active;
}
