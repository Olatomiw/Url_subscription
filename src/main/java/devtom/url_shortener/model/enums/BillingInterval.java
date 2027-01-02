package devtom.url_shortener.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BillingInterval {
    MONTHLY(1),
    QUARTERLY(3),
    SEMI_ANNUAL(6),
    YEARLY(12);

    private final int months;
}
