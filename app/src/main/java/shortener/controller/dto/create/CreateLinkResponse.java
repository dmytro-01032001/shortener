package shortener.controller.dto.create;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateLinkResponse {
    private Error error;

    private long createdLinkId;
    private String shortened;

    public enum Error {
        ok,
        invalidOriginalLink,
    }

    public static CreateLinkResponse success(long createdLinkId, String shortened) {
        return builder().error(Error.ok).createdLinkId(createdLinkId).shortened(shortened).build();
    }

    public static CreateLinkResponse failed(Error error) {
        return builder().error(error).createdLinkId(-1L).shortened(null).build();
    }
}
