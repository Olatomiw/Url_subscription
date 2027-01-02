package devtom.url_shortener.persistence.repository;

import devtom.url_shortener.persistence.entity.ShortLink;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShortLinkRepository extends JpaRepository<ShortLink, Long> {

    boolean existsByShortCode(String shortCode);
}
