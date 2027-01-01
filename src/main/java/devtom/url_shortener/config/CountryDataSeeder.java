package devtom.url_shortener.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import devtom.url_shortener.persistence.entity.Country;
import devtom.url_shortener.persistence.repository.CountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;

@Component
@RequiredArgsConstructor
public class CountryDataSeeder implements CommandLineRunner {

    private static final String COUNTRIES_RESOURCE = "json/countries.json";

    private final CountryRepository countryRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        try (InputStream inputStream = new ClassPathResource(COUNTRIES_RESOURCE).getInputStream()) {
            JsonNode countries = objectMapper.readTree(inputStream).path("countries");

            for (JsonNode countryNode : countries) {
                String code = countryNode.path("code").asText();

                if (countryRepository.existsByCode(code)) {
                    continue;
                }

                countryRepository.save(Country.builder()
                        .name(countryNode.path("name").asText())
                        .code(code)
                        .capital(countryNode.path("capital").asText())
                        .region(countryNode.path("region").asText())
                        .currency(countryNode.path("currency").asText())
                        .build());
            }
        }
    }
}
