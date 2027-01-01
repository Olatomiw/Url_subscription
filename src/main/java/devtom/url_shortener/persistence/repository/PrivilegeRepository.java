package devtom.url_shortener.persistence.repository;

import devtom.url_shortener.persistence.entity.Privilege;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface PrivilegeRepository extends JpaRepository<Privilege, Long> {

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    List<Privilege> findAllByStatus(String status);

    Page<Privilege> findByStatusIn(Collection<String> statuses, Pageable pageable);
}
