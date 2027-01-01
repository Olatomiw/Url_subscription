package devtom.url_shortener.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserChangePasswordRequest {

    @NotBlank(message = "New password cannot be blank")
    @Size(max = 255, message = "New password cannot exceed 255 characters")
    private String newPassword;

    @NotBlank(message = "Confirm new password cannot be blank")
    @Size(max = 255, message = "Confirm new password cannot exceed 255 characters")
    private String confirmNewPassword;
}
