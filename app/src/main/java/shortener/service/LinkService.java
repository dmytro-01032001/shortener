package shortener.service;

import shortener.model.User;
import shortener.controller.dto.create.CreateLinkRequest;
import shortener.controller.dto.create.CreateLinkResponse;
import shortener.controller.dto.delete.DeleteLinkResponse;
import shortener.controller.dto.get.GetUserLinksResponse;
import shortener.controller.dto.update.UpdateLinkRequest;
import shortener.controller.dto.update.UpdateLinkResponse;
import shortener.model.Link;
import shortener.repository.LinkRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.OffsetDateTime;


@Service
@RequiredArgsConstructor
public class LinkService {
    private static final int DEFAULT_DAYS_TO_LIVE = 30;
    private final UserService userService;
    private final LinkRepository repository;

    public CreateLinkResponse create(String userId, CreateLinkRequest request) {
        Optional<CreateLinkResponse.Error> validationError = validateCreateFields(request);

        if (validationError.isPresent()) {
            return CreateLinkResponse.failed(validationError.get());
        }

        User user = userService.findById(userId);

        String shortUrl = UUID.randomUUID().toString().substring(0, 7);

        Integer daysToLive = request.getDaysToLive() != null 
                         ? request.getDaysToLive() 
                         : DEFAULT_DAYS_TO_LIVE;
        OffsetDateTime expiresAt = OffsetDateTime.now().plusDays(daysToLive);

        Link createdLink = repository.save(Link.builder()
            .user(user)
            .original(request.getOriginal())
            .shortened(shortUrl)
            .usage(0)
            .expiresAt(expiresAt)
            .build());

        return CreateLinkResponse.success(createdLink.getId(), createdLink.getShortened());
    }

    public GetUserLinksResponse getUserLinks(String userId) {
        List<Link> userLinks = repository.getUserLinks(userId);

        return GetUserLinksResponse.success(userLinks);
    }

    public UpdateLinkResponse update(String userId, UpdateLinkRequest request) {
        Optional<Link> optionalLink = repository.findById(request.getId());

        if (optionalLink.isEmpty()) {
            return UpdateLinkResponse.failed(UpdateLinkResponse.Error.invalidLinkId);
        }

        Link link = optionalLink.get();

        boolean isNotUserLink = isNotUserLink(userId, link);

        if (isNotUserLink) {
            return UpdateLinkResponse.failed(UpdateLinkResponse.Error.insufficientPrivileges);
        }

        Optional<UpdateLinkResponse.Error> validationError = validateUpdateFields(request);

        if (validationError.isPresent()) {
            return UpdateLinkResponse.failed(validationError.get());
        }

        link.setOriginal(request.getOriginal());
        if (request.getDaysToLive() != null ) {
            link.setExpiresAt(OffsetDateTime.now().plusDays(request.getDaysToLive()));
        }

        repository.save(link);

        return UpdateLinkResponse.success(link);
    }

    public DeleteLinkResponse delete(String userId, long id) {
        Optional<Link> optionalLink = repository.findById(id);

        if (optionalLink.isEmpty()) {
            return DeleteLinkResponse.failed(DeleteLinkResponse.Error.invalidLinkId);
        }

        Link link = optionalLink.get();

        boolean isNotUserLink = isNotUserLink(userId, link);

        if (isNotUserLink) {
            return DeleteLinkResponse.failed(DeleteLinkResponse.Error.insufficientPrivileges);
        }

        repository.delete(link);

        return DeleteLinkResponse.success();
    }

    private Optional<CreateLinkResponse.Error> validateCreateFields(CreateLinkRequest request) {
        try {
            URI uri = new URI(request.getOriginal());
            if (uri.getScheme() != null && uri.getHost() != null) {
                return Optional.empty();
            }
        } catch (URISyntaxException e) {
            return Optional.of(CreateLinkResponse.Error.invalidOriginalLink);
        }
        return Optional.of(CreateLinkResponse.Error.invalidOriginalLink);
    }

    private Optional<UpdateLinkResponse.Error> validateUpdateFields(UpdateLinkRequest request) {
        try {
            URI uri = new URI(request.getOriginal());
            if (uri.getScheme() != null && uri.getHost() != null) {
                return Optional.empty();
            }
        } catch (URISyntaxException e) {
            return Optional.of(UpdateLinkResponse.Error.invalidOriginalLink);
        }
        return Optional.of(UpdateLinkResponse.Error.invalidOriginalLink);
    }

    private boolean isNotUserLink(String userId, Link link) {
        return !link.getUser().getId().equals(userId);
    }

    @Scheduled(fixedRate = 3600000)
    public void removeExpiredLinks() {
        OffsetDateTime now = OffsetDateTime.now();
        repository.deleteExpired(now);
        System.out.println("Cleaning is done fr time: " + now);
    }
}

