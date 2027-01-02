package devtom.url_shortener.persistence.repository;

import devtom.url_shortener.model.enums.PlanCode;
import devtom.url_shortener.persistence.entity.Plan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanRepository extends JpaRepository<Plan, Long> {

    boolean existsByCode(PlanCode code);

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    Page<Plan> findAllByStatus(String status, Pageable pageable);
}
