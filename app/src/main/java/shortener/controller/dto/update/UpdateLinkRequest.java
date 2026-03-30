package shortener.controller.dto.update;

import lombok.Data;

@Data
public class UpdateLinkRequest {
    private long id;
    private String original;
    private Integer daysToLive;
}

