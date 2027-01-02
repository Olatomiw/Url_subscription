package devtom.url_shortener.service;

import devtom.url_shortener.model.request.ShortLinkCreateRequest;
import devtom.url_shortener.model.response.ShortLinkResponse;

public interface ShortLinkService {

    ShortLinkResponse addShortLink(ShortLinkCreateRequest request);
}
