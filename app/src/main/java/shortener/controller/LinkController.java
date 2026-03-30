package shortener.controller;

import shortener.controller.dto.create.CreateLinkRequest;
import shortener.controller.dto.create.CreateLinkResponse;
import shortener.controller.dto.delete.DeleteLinkResponse;
import shortener.controller.dto.get.GetUserLinksResponse;
import shortener.controller.dto.update.UpdateLinkRequest;
import shortener.controller.dto.update.UpdateLinkResponse;
import shortener.model.User;
import shortener.service.LinkService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/links")
public class LinkController {
    private final LinkService linkService;

    @PostMapping
    public CreateLinkResponse create(@AuthenticationPrincipal User user, @RequestBody CreateLinkRequest request) {
        String userId = user.getId();
        return linkService.create(userId, request);
    }

    @GetMapping
    public GetUserLinksResponse getUserLinks(@AuthenticationPrincipal User user) {
        return linkService.getUserLinks(user.getId());
    }

    @PatchMapping
    public UpdateLinkResponse update(@AuthenticationPrincipal User user, @RequestBody UpdateLinkRequest request) {
        return linkService.update(user.getId(), request);
    }

    @DeleteMapping
    public DeleteLinkResponse delete(@AuthenticationPrincipal User user, @RequestParam(name = "id") long id) {
        return linkService.delete(user.getId(), id);
    }
}

