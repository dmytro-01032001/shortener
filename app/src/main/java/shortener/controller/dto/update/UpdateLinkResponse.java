package shortener.controller.dto.update;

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
private Error error;

private Link updatedLink;

public enum Error {
    ok,
    insufficientPrivileges,
    invalidLinkId,
    invalidOriginalLink,
}

public static UpdateLinkResponse success(Link updatedLink) {
    return builder().error(Error.ok).updatedLink(updatedLink).build();
}

public static UpdateLinkResponse failed(Error error) {
    return builder().error(error).updatedLink(null).build();
}
}

