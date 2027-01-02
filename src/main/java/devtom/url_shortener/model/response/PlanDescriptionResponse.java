package devtom.url_shortener.model.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlanDescriptionResponse extends BaseResponse {

    private String description;
    private PlanResponse plan;
}
