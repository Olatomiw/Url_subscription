package devtom.url_shortener.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PlanPriceUpdateRequest {

    @NotNull(message = "Plan price ID cannot be null")
    private Long id;

    @NotNull(message = "Plan ID cannot be null")
    private Long planId;

    @NotBlank(message = "Billing interval cannot be blank")
    @Size(max = 20, message = "Billing interval cannot exceed 20 characters")
    private String billingInterval;

    @NotNull(message = "Price cannot be null")
    private BigDecimal price;

    @NotBlank(message = "Currency cannot be blank")
    @Size(max = 3, message = "Currency cannot exceed 3 characters")
    private String currency;

    @NotNull(message = "Active cannot be null")
    private Boolean active;
}
