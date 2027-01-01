package devtom.url_shortener.model.response;

import devtom.url_shortener.model.enums.AppStatus;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString
public class BaseResponse implements Serializable {
    private Long id;
    private AppStatus status;
    private String createdAt;
    private String createdBy;
    private String updatedAt;
    private String updatedBy;
}
