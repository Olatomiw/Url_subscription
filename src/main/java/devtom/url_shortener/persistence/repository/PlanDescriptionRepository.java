package devtom.url_shortener.persistence.repository;

import devtom.url_shortener.persistence.entity.Plan;
import devtom.url_shortener.persistence.entity.PlanDescription;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanDescriptionRepository extends JpaRepository<PlanDescription, Long> {
}
