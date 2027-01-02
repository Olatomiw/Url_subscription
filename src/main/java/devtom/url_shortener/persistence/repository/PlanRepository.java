package devtom.url_shortener.persistence.repository;

import devtom.url_shortener.persistence.entity.Plan;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanRepository extends JpaRepository<Plan, Long> {
}
