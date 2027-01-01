package devtom.url_shortener.persistence.repository;

import devtom.url_shortener.persistence.entity.Country;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CountryRepository extends JpaRepository<Country, Long> {

    boolean existsByCode(String code);
}
