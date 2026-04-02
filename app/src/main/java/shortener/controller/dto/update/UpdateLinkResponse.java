package shortener.controller.dto.update;

import shortener.controller.dto.Status;
import shortener.model.Link;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateLinkResponse {
    private Status status;

    private Link updatedLink;

    public static UpdateLinkResponse success(Link updatedLink) {
        return builder().status(Status.ok).updatedLink(updatedLink).build();
    }

    public static UpdateLinkResponse failed(Status error) {
        return builder().status(error).updatedLink(null).build();
    }
}

