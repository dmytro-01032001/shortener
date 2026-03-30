package shortener.controller.dto.get;

import shortener.model.Link;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetUserLinksResponse {
    private Error error;

    private List<Link> userLinks;

    public enum Error {
        ok
    }

    public static GetUserLinksResponse success(List<Link> userLinks) {
        return builder().error(Error.ok).userLinks(userLinks).build();
    }

    public static GetUserLinksResponse failed(Error error) {
        return builder().error(error).userLinks(null).build();
    }
}

