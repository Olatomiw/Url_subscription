package devtom.url_shortener.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "countries")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class Country extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "code", nullable = false, unique = true, length = 2)
    private String code;

    @Column(name = "capital", nullable = false, length = 100)
    private String capital;

    @Column(name = "region", nullable = false, length = 50)
    private String region;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;
}
