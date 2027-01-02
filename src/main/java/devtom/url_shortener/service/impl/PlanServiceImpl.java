package devtom.url_shortener.service.impl;

import devtom.url_shortener.config.security.AuthUtils;
import devtom.url_shortener.exception.CustomException;
import devtom.url_shortener.model.enums.AppStatus;
import devtom.url_shortener.model.enums.BillingInterval;
import devtom.url_shortener.model.enums.PlanCode;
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
import devtom.url_shortener.model.utils.ModelMapperUtils;
import devtom.url_shortener.model.utils.VUtils;
import devtom.url_shortener.persistence.entity.Plan;
import devtom.url_shortener.persistence.entity.PlanDescription;
import devtom.url_shortener.persistence.entity.PlanPrice;
import devtom.url_shortener.persistence.entity.User;
import devtom.url_shortener.persistence.repository.PlanDescriptionRepository;
import devtom.url_shortener.persistence.repository.PlanPriceRepository;
import devtom.url_shortener.persistence.repository.PlanRepository;
import devtom.url_shortener.persistence.repository.UserRepository;
import devtom.url_shortener.service.PlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class PlanServiceImpl implements PlanService {

    private final PlanRepository planRepository;
    private final PlanDescriptionRepository planDescriptionRepository;
    private final PlanPriceRepository planPriceRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public boolean addPlan(PlanCreateRequest planCreateRequest) {
        User user= getAdminUser();
        PlanCode code = VUtils.validateEnum(planCreateRequest.getCode(), PlanCode.class);
        String name = normalizeRequired(planCreateRequest.getName(), "Plan name");
        planCreateRequest.getDescriptions().forEach(this::validateDescription);

        if (planRepository.existsByCode(code)) {
            throw new CustomException("Plan code already exists: " + code, HttpStatus.CONFLICT);
        }

        if (planRepository.existsByName(name)) {
            throw new CustomException("Plan name already exists: " + name, HttpStatus.CONFLICT);
        }

        Plan plan = planRepository.save(Plan.builder()
                .code(code)
                .name(name)
                .build());

        planCreateRequest.getDescriptions().forEach(description ->
                planDescriptionRepository.save(PlanDescription.builder()
                        .description(description.trim())
                        .plan(plan)
                        .build())
        );

        return true;
    }

    @Override
    @Transactional
    public boolean updatePlan(PlanUpdateRequest planUpdateRequest) {
        VUtils.validateNotNull(planUpdateRequest.getId(), "Plan ID");

        Plan plan = getPlan(planUpdateRequest.getId());
        String name = normalizeRequired(planUpdateRequest.getName(), "Plan name");
        boolean active = validateActive(planUpdateRequest.getActive());

        if (planRepository.existsByNameAndIdNot(name, plan.getId())) {
            throw new CustomException("Plan name already exists: " + name, HttpStatus.CONFLICT);
        }

        plan.setName(name);
        plan.setActive(active);
        planRepository.save(plan);

        return true;
    }

    @Override
    @Transactional
    public boolean addPlanDescription(PlanDescriptionCreateRequest planDescriptionCreateRequest) {
        Plan plan = getActivePlan(planDescriptionCreateRequest.getPlanId());
        validateDescription(planDescriptionCreateRequest.getDescription());

        planDescriptionRepository.save(PlanDescription.builder()
                .description(planDescriptionCreateRequest.getDescription().trim())
                .plan(plan)
                .build());

        return true;
    }

    @Override
    @Transactional
    public boolean updatePlanDescription(PlanDescriptionUpdateRequest planDescriptionUpdateRequest) {
        VUtils.validateNotNull(planDescriptionUpdateRequest.getId(), "Plan description ID");

        PlanDescription planDescription = getPlanDescription(planDescriptionUpdateRequest.getId());
        validateDescription(planDescriptionUpdateRequest.getDescription());

        planDescription.setDescription(planDescriptionUpdateRequest.getDescription().trim());
        planDescriptionRepository.save(planDescription);

        return true;
    }

    @Override
    @Transactional
    public boolean addPrice(PlanPriceCreateRequest planPriceCreateRequest) {
        User user= getAdminUser();
        Plan plan = getActivePlan(planPriceCreateRequest.getPlanId());
        BillingInterval billingInterval = VUtils.validateEnum(
                planPriceCreateRequest.getBillingInterval(),
                BillingInterval.class
        );
        String currency = normalizeCurrency(planPriceCreateRequest.getCurrency());
        BigDecimal price = validatePrice(planPriceCreateRequest.getPrice());
        boolean active = validateActive(planPriceCreateRequest.getActive());

        if (planPriceRepository.existsByPlanAndBillingIntervalAndCurrency(plan, billingInterval, currency)) {
            throw priceAlreadyExists();
        }

        planPriceRepository.save(PlanPrice.builder()
                .plan(plan)
                .billingInterval(billingInterval)
                .price(price)
                .currency(currency)
                .active(active)
                .build());

        return true;
    }

    @Override
    @Transactional
    public boolean updatePice(PlanPriceUpdateRequest planPriceUpdateRequest) {
        User user= getAdminUser();
        VUtils.validateNotNull(planPriceUpdateRequest.getId(), "Plan price ID");

        PlanPrice planPrice = planPriceRepository.findById(planPriceUpdateRequest.getId())
                .orElseThrow(() -> new CustomException(
                        "Plan price not found: " + planPriceUpdateRequest.getId(),
                        HttpStatus.NOT_FOUND
                ));

        if (!AppStatus.ACTIVE.getAppStatus().equals(planPrice.getStatus())) {
            throw new CustomException(
                    "Plan price not found: " + planPriceUpdateRequest.getId(),
                    HttpStatus.NOT_FOUND
            );
        }

        Plan plan = getActivePlan(planPriceUpdateRequest.getPlanId());
        BillingInterval billingInterval = VUtils.validateEnum(
                planPriceUpdateRequest.getBillingInterval(),
                BillingInterval.class
        );
        String currency = normalizeCurrency(planPriceUpdateRequest.getCurrency());
        BigDecimal price = validatePrice(planPriceUpdateRequest.getPrice());
        boolean active = validateActive(planPriceUpdateRequest.getActive());

        if (planPriceRepository.existsByPlanAndBillingIntervalAndCurrencyAndIdNot(
                plan,
                billingInterval,
                currency,
                planPrice.getId()
        )) {
            throw priceAlreadyExists();
        }

        planPrice.setPlan(plan);
        planPrice.setBillingInterval(billingInterval);
        planPrice.setPrice(price);
        planPrice.setCurrency(currency);
        planPrice.setActive(active);
        planPriceRepository.save(planPrice);

        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public PlanResponse findPlanById(Long id) {
        return ModelMapperUtils.map(getPlan(id), PlanResponse.class);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<PlanResponse> findAllPlans(int start, int limit) {
        Page<Plan> plans = planRepository.findAllByStatus(
                AppStatus.ACTIVE.getAppStatus(),
                getPageable(start, limit)
        );
        return ModelMapperUtils.mapPage(plans, PlanResponse.class);
    }

    @Override
    @Transactional(readOnly = true)
    public PlanDescriptionResponse findPlanDescriptionById(Long id) {
        return ModelMapperUtils.map(getPlanDescription(id), PlanDescriptionResponse.class);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<PlanDescriptionResponse> findAllPlanDescriptionsByPlan(
            Long planId,
            int start,
            int limit
    ) {
        Plan plan = getPlan(planId);
        Page<PlanDescription> descriptions = planDescriptionRepository.findAllByPlanAndStatus(
                plan,
                AppStatus.ACTIVE.getAppStatus(),
                getPageable(start, limit)
        );
        return ModelMapperUtils.mapPage(descriptions, PlanDescriptionResponse.class);
    }

    @Override
    @Transactional(readOnly = true)
    public PlanPriceResponse findPlanPriceById(Long id) {
        return ModelMapperUtils.map(getPlanPrice(id), PlanPriceResponse.class);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<PlanPriceResponse> findAllPlanPricesByPlan(
            Long planId,
            int start,
            int limit
    ) {
        Plan plan = getPlan(planId);
        Page<PlanPrice> prices = planPriceRepository.findAllByPlanAndStatus(
                plan,
                AppStatus.ACTIVE.getAppStatus(),
                getPageable(start, limit)
        );
        return ModelMapperUtils.mapPage(prices, PlanPriceResponse.class);
    }

    private Plan getPlan(Long id) {
        VUtils.validateNotNull(id, "Plan ID");

        Plan plan = planRepository.findById(id)
                .orElseThrow(() -> new CustomException(
                        "Plan not found: " + id,
                        HttpStatus.NOT_FOUND
                ));

        if (!AppStatus.ACTIVE.getAppStatus().equals(plan.getStatus())) {
            throw new CustomException("Plan not found: " + id, HttpStatus.NOT_FOUND);
        }

        return plan;
    }

    private Plan getActivePlan(Long id) {
        Plan plan = getPlan(id);

        if (!plan.isActive()) {
            throw new CustomException("Plan not found: " + id, HttpStatus.NOT_FOUND);
        }

        return plan;
    }

    private PlanDescription getPlanDescription(Long id) {
        VUtils.validateNotNull(id, "Plan description ID");

        PlanDescription planDescription = planDescriptionRepository.findById(id)
                .orElseThrow(() -> new CustomException(
                        "Plan description not found: " + id,
                        HttpStatus.NOT_FOUND
                ));

        if (!AppStatus.ACTIVE.getAppStatus().equals(planDescription.getStatus())
                || !AppStatus.ACTIVE.getAppStatus().equals(planDescription.getPlan().getStatus())) {
            throw new CustomException(
                    "Plan description not found: " + id,
                    HttpStatus.NOT_FOUND
            );
        }

        return planDescription;
    }

    private PlanPrice getPlanPrice(Long id) {
        VUtils.validateNotNull(id, "Plan price ID");

        PlanPrice planPrice = planPriceRepository.findById(id)
                .orElseThrow(() -> new CustomException(
                        "Plan price not found: " + id,
                        HttpStatus.NOT_FOUND
                ));

        if (!AppStatus.ACTIVE.getAppStatus().equals(planPrice.getStatus())
                || !AppStatus.ACTIVE.getAppStatus().equals(planPrice.getPlan().getStatus())) {
            throw new CustomException("Plan price not found: " + id, HttpStatus.NOT_FOUND);
        }

        return planPrice;
    }

    private void validateDescription(String description) {
        String trimmedDescription = description == null ? null : description.trim();
        VUtils.validateNotBlank(trimmedDescription, "Description");

        if (trimmedDescription.length() > 500) {
            throw new CustomException(
                    "Description cannot exceed 500 characters",
                    HttpStatus.BAD_REQUEST
            );
        }
    }

    private String normalizeRequired(String value, String fieldName) {
        VUtils.validateNotBlank(value, fieldName);
        return value.trim();
    }

    private String normalizeCurrency(String currency) {
        String normalizedCurrency = normalizeRequired(currency, "Currency").toUpperCase(Locale.ROOT);

        if (!normalizedCurrency.matches("[A-Z]{3}")) {
            throw new CustomException(
                    "Currency must be a three-letter code",
                    HttpStatus.BAD_REQUEST
            );
        }

        return normalizedCurrency;
    }

    private BigDecimal validatePrice(BigDecimal price) {
        VUtils.validateNotNull(price, "Price");

        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new CustomException("Price cannot be negative", HttpStatus.BAD_REQUEST);
        }

        return price;
    }

    private boolean validateActive(Boolean active) {
        VUtils.validateNotNull(active, "Active");
        return active;
    }

    private Pageable getPageable(int start, int limit) {
        if (start < 1) {
            throw new CustomException("Start must be at least 1", HttpStatus.BAD_REQUEST);
        }

        if (limit < 1) {
            throw new CustomException("Limit must be at least 1", HttpStatus.BAD_REQUEST);
        }

        return PageRequest.of(start - 1, limit, Sort.by(Sort.Order.desc("id")));
    }

    private CustomException priceAlreadyExists() {
        return new CustomException(
                "Plan price already exists for this plan, billing interval and currency",
                HttpStatus.CONFLICT
        );
    }

    private User getUser(){
        Long authUserId = AuthUtils.getAuthUserId();
        User user = userRepository.findById(authUserId)
                .orElseThrow(() -> new CustomException("User not found", HttpStatus.BAD_REQUEST));

        if (!AppStatus.ACTIVE.getAppStatus().equals(user.getStatus())) {
            throw new CustomException("app.exception.user.invalid",
                    HttpStatus.BAD_REQUEST
            );
        }

        return user;
    }

    private User getAdminUser(){
        User user = getUser();

        if(!user.isAdmin()){
            throw new CustomException(
                    "app.exception.user.invalid", HttpStatus.BAD_REQUEST);
        }
        return user;
    }

    private User getNonAdminUser(){
        User user = getUser();

        if(user.isAdmin()){
            throw new CustomException(
                    "app.exception.user.invalid", HttpStatus.BAD_REQUEST);
        }
        return user;
    }
}
