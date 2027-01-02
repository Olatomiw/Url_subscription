package devtom.url_shortener.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SubscriptionStatus {
    ACTIVE ("ACTIVE"),
    PAST_DUE ("PAST_DUE"),
    CANCELLED ("CANCELLED"),
    EXPIRED ("EXPIRED");

    private final String subscriptionStatus;
}
