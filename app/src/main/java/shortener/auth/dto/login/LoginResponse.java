package shortener.auth.dto.login;

import lombok.Builder;
import lombok.Data;
import shortener.auth.dto.Status;

@Builder
@Data
public class LoginResponse {
    private Status status;
    private String authToken;

    public static LoginResponse success(String authToken) {
        return builder().status(Status.ok).authToken(authToken).build();
    }

    public static LoginResponse failed(Status error) {
        return builder().status(error).build();
    }
}

