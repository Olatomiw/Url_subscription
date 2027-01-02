package devtom.url_shortener.model.response;

import devtom.url_shortener.model.enums.PlanCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlanResponse extends BaseResponse {

    private PlanCode code;
    private String name;
    private boolean active;
}
