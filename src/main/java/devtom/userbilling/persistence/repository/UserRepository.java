package devtom.userbilling.persistence.repository;

import devtom.userbilling.persistence.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByUsernameAndIdNot(String username, Long id);

    boolean existsByEmailAndIdNot(String email, Long id);

    Page<User> findByEnabled(boolean enabled, Pageable pageable);

    Page<User> findByStatusIn(List<String> statuses, Pageable pageable);

    Page<User> findByStatusInAndEnabled(List<String> statuses, boolean enabled, Pageable pageable);
}
