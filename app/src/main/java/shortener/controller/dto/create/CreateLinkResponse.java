package shortener.controller.dto.create;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import shortener.controller.dto.Status;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateLinkResponse {
    private Status status;

    private long createdLinkId;
    private String shortened;

    public static CreateLinkResponse success(long createdLinkId, String shortened) {
        return builder().status(Status.ok).createdLinkId(createdLinkId).shortened(shortened).build();
    }

    public static CreateLinkResponse failed(Status error) {
        return builder().status(error).createdLinkId(-1L).shortened(null).build();
    }
}
