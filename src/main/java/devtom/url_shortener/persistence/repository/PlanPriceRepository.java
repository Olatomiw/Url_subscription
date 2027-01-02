package devtom.url_shortener.persistence.repository;

import devtom.url_shortener.model.enums.BillingInterval;
import devtom.url_shortener.persistence.entity.Plan;
import devtom.url_shortener.persistence.entity.PlanPrice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanPriceRepository extends JpaRepository<PlanPrice, Long> {

    boolean existsByPlanAndBillingIntervalAndCurrency(
            Plan plan,
            BillingInterval billingInterval,
            String currency
    );

    boolean existsByPlanAndBillingIntervalAndCurrencyAndIdNot(
            Plan plan,
            BillingInterval billingInterval,
            String currency,
            Long id
    );

    Page<PlanPrice> findAllByPlanAndStatus(Plan plan, String status, Pageable pageable);
}
