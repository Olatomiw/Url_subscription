package devtom.url_shortener.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShortLinkCreateRequest {

    @NotBlank(message = "Original URL cannot be blank")
    @Size(max = 2048, message = "Original URL cannot exceed 2048 characters")
    private String originalUrl;
}
