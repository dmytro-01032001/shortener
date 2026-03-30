package shortener.controller.dto.create;

import lombok.Data;

@Data
public class CreateLinkRequest {
    private String original;
    private Integer daysToLive;
}

