package shortener.auth.dto.registration;

import lombok.Builder;
import lombok.Data;
import shortener.auth.dto.Status;

@Builder
@Data
public class RegistrationResponse {
    Status status;

    public static RegistrationResponse success() {
        return builder().status(Status.ok).build();
    }

    public static RegistrationResponse failed(Status error) {
        return builder().status(error).build();
    }
}

