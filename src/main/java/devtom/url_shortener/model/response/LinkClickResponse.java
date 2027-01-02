package devtom.url_shortener.model.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LinkClickResponse extends BaseResponse {

    private ShortLinkResponse shortLink;
    private String referrer;
    private String ipAddress;
    private String userAgent;
    private String countryCode;
}
