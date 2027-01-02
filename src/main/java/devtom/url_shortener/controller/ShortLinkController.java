package devtom.url_shortener.controller;

import devtom.url_shortener.model.request.ShortLinkCreateRequest;
import devtom.url_shortener.model.response.ShortLinkResponse;
import devtom.url_shortener.service.ShortLinkService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/short-link")
@Tag(name = "Short Link")
public class ShortLinkController {

    private final ShortLinkService shortLinkService;

    @PostMapping("/add")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ShortLinkResponse> addShortLink(
            @Valid @RequestBody ShortLinkCreateRequest request) {

        return ResponseEntity.ok(shortLinkService.addShortLink(request));
    }
}
