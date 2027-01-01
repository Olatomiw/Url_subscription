package devtom.url_shortener.model.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PrivilegeResponse extends BaseResponse{

    private String name;
    private String description;

}
