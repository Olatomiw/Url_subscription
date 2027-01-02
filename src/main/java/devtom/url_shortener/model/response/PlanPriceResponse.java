package devtom.url_shortener.model.response;

import devtom.url_shortener.model.enums.BillingInterval;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PlanPriceResponse extends BaseResponse {

    private PlanResponse plan;
    private BillingInterval billingInterval;
    private BigDecimal price;
    private String currency;
    private boolean active;
}
