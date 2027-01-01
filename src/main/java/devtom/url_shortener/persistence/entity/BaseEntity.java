package devtom.url_shortener.persistence.entity;


import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import devtom.url_shortener.model.enums.AppStatus;

import java.sql.Timestamp;


@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString
public class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "status")
    @Builder.Default
    private String status = AppStatus.ACTIVE.getAppStatus();

    @Column(name = "created_at")
    @CreatedDate
    private Timestamp createdAt;

    @Column(name = "created_by", length = 200)
    @CreatedBy
    private String createdBy;

    @Column(name = "updated_at")
    @LastModifiedDate
    private Timestamp updatedAt;

    @Column(name = "updated_by", length = 200)
    @LastModifiedBy
    private String updatedBy;

    @Version
    private Long version;
}
