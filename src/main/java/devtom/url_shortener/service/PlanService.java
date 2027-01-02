package devtom.url_shortener.service;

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

public interface PlanService {

    boolean addPlan(PlanCreateRequest planCreateRequest);

    boolean updatePlan(PlanUpdateRequest planUpdateRequest);

    boolean addPlanDescription(PlanDescriptionCreateRequest planDescriptionCreateRequest);

    boolean updatePlanDescription(PlanDescriptionUpdateRequest planDescriptionUpdateRequest);

    boolean addPrice(PlanPriceCreateRequest planPriceCreateRequest);

    boolean updatePice(PlanPriceUpdateRequest planPriceUpdateRequest);

    PlanResponse findPlanById(Long id);

    PaginatedResponse<PlanResponse> findAllPlans(int start, int limit);

    PlanDescriptionResponse findPlanDescriptionById(Long id);

    PaginatedResponse<PlanDescriptionResponse> findAllPlanDescriptionsByPlan(
            Long planId,
            int start,
            int limit
    );

    PlanPriceResponse findPlanPriceById(Long id);

    PaginatedResponse<PlanPriceResponse> findAllPlanPricesByPlan(
            Long planId,
            int start,
            int limit
    );
}
