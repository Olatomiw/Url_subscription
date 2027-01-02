package devtom.url_shortener.model.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShortLinkResponse extends BaseResponse {

    private String originalUrl;
    private String shortCode;
    private UserResponse owner;
}
