package devtom.url_shortener.controller;

import devtom.url_shortener.model.request.PlanCreateRequest;
import devtom.url_shortener.model.request.PlanDescriptionCreateRequest;
import devtom.url_shortener.model.request.PlanDescriptionUpdateRequest;
import devtom.url_shortener.model.request.PlanPriceCreateRequest;
import devtom.url_shortener.model.request.PlanPriceUpdateRequest;
import devtom.url_shortener.model.request.PlanUpdateRequest;
import devtom.url_shortener.model.response.PaginatedResponse;
import devtom.url_shortener.model.response.PlanDescriptionResponse;
import devtom.url_shortener.model.response.PlanPriceResponse;
import devtom.url_shortener.model.response.PlanResponse;
import devtom.url_shortener.service.PlanService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/plan")
@Tag(name = "Plan")
public class PlanController {

    private final PlanService planService;

    @PostMapping("/add")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Boolean> addPlan(@Valid @RequestBody PlanCreateRequest request) {
        return ResponseEntity.ok(planService.addPlan(request));
    }

    @PutMapping("/update")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Boolean> updatePlan(@Valid @RequestBody PlanUpdateRequest request) {
        return ResponseEntity.ok(planService.updatePlan(request));
    }

    @PostMapping("/description/add")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Boolean> addPlanDescription(
            @Valid @RequestBody PlanDescriptionCreateRequest request) {

        return ResponseEntity.ok(planService.addPlanDescription(request));
    }

    @PutMapping("/description/update")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Boolean> updatePlanDescription(
            @Valid @RequestBody PlanDescriptionUpdateRequest request) {

        return ResponseEntity.ok(planService.updatePlanDescription(request));
    }

    @PostMapping("/price/add")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Boolean> addPrice(@Valid @RequestBody PlanPriceCreateRequest request) {
        return ResponseEntity.ok(planService.addPrice(request));
    }

    @PutMapping("/price/update")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Boolean> updatePrice(@Valid @RequestBody PlanPriceUpdateRequest request) {
        return ResponseEntity.ok(planService.updatePice(request));
    }

    @GetMapping("/find-by-id")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<PlanResponse> findPlanById(@RequestParam Long id) {
        return ResponseEntity.ok(planService.findPlanById(id));
    }

    @GetMapping("/find-all")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<PaginatedResponse<PlanResponse>> findAllPlans(
            @RequestParam(defaultValue = "1") int start,
            @RequestParam(defaultValue = "10") int limit) {

        return ResponseEntity.ok(planService.findAllPlans(start, limit));
    }

    @GetMapping("/description/find-by-id")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<PlanDescriptionResponse> findPlanDescriptionById(@RequestParam Long id) {
        return ResponseEntity.ok(planService.findPlanDescriptionById(id));
    }

    @GetMapping("/description/find-all")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<PaginatedResponse<PlanDescriptionResponse>> findAllPlanDescriptionsByPlan(
            @RequestParam Long planId,
            @RequestParam(defaultValue = "1") int start,
            @RequestParam(defaultValue = "10") int limit) {

        return ResponseEntity.ok(planService.findAllPlanDescriptionsByPlan(planId, start, limit));
    }

    @GetMapping("/price/find-by-id")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<PlanPriceResponse> findPlanPriceById(@RequestParam Long id) {
        return ResponseEntity.ok(planService.findPlanPriceById(id));
    }

    @GetMapping("/price/find-all")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<PaginatedResponse<PlanPriceResponse>> findAllPlanPricesByPlan(
            @RequestParam Long planId,
            @RequestParam(defaultValue = "1") int start,
            @RequestParam(defaultValue = "10") int limit) {

        return ResponseEntity.ok(planService.findAllPlanPricesByPlan(planId, start, limit));
    }
}
