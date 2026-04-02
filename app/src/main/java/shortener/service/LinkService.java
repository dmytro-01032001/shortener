package shortener.service;

import shortener.model.User;
import shortener.controller.dto.Status;
import shortener.controller.dto.create.CreateLinkRequest;
import shortener.controller.dto.create.CreateLinkResponse;
import shortener.controller.dto.delete.DeleteLinkResponse;
import shortener.controller.dto.get.GetUserLinksResponse;
import shortener.controller.dto.update.UpdateLinkRequest;
import shortener.controller.dto.update.UpdateLinkResponse;
import shortener.model.Link;
import shortener.repository.LinkRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.OffsetDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinkService {
    private static final int DEFAULT_DAYS_TO_LIVE = 30;
    private final UserService userService;
    private final LinkRepository repository;

    public CreateLinkResponse create(String userId, CreateLinkRequest request) {
        Optional<Status> validationError = validateFields(
            request,
            CreateLinkRequest::getOriginal,
            CreateLinkRequest::getDaysToLive
        );

        if (validationError.isPresent()) {
            return CreateLinkResponse.failed(validationError.get());
        }

        User user = userService.findById(userId);

        String shortUrl = generateShortCode();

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

    private boolean daysToLiveNotValid(Integer dtl) {
        return dtl < 1;
    }

    public GetUserLinksResponse getUserLinks(String userId, boolean all) {
        List<Link> userLinks = all ? repository.getAllUserLinks(userId) : repository.getUserLinks(userId);

        return GetUserLinksResponse.success(userLinks);
    }

    public UpdateLinkResponse update(String userId, Long id, UpdateLinkRequest request) {
        Optional<Link> optionalLink = repository.findById(id);

        if (optionalLink.isEmpty()) {
            return UpdateLinkResponse.failed(Status.invalidLinkId);
        }

        Link link = optionalLink.get();

        boolean isNotUserLink = isNotUserLink(userId, link);

        if (isNotUserLink) {
            return UpdateLinkResponse.failed(Status.insufficientPrivileges);
        }

        Optional<Status> validationError = validateFields(
            request,
            UpdateLinkRequest::getOriginal,
            UpdateLinkRequest::getDaysToLive
        );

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

    private String generateShortCode() {
        String shortCode;
        while (true) {
            shortCode = UUID.randomUUID().toString().substring(0, 7);
            Optional<Link> link = repository.findByShortCode(shortCode);
            if (link.isEmpty()) {
                return shortCode;
            }
        }
    }

    private <T> Optional<Status>  validateFields(
        T request,
        Function<T, String> originalUrlExtractor,
        Function<T, Integer> daysToLiveExtractor
    ) {
        Integer dtl = daysToLiveExtractor.apply(request);

        try {
            URI uri = new URI(originalUrlExtractor.apply(request));
            if (uri.getScheme() == null || uri.getHost() == null) {
                return Optional.of(Status.invalidOriginalLink);
            }
        } catch (URISyntaxException e) {
            return Optional.of(Status.invalidOriginalLink);
        }
        if (dtl != null && daysToLiveNotValid(dtl)) {
            return Optional.of(Status.invalidDaysToExpire);
        }

        return Optional.empty();
    }

    private boolean isNotUserLink(String userId, Link link) {
        return !link.getUser().getId().equals(userId);
    }

    @Scheduled(fixedRate = 3600000)
    public void removeExpiredLinks() {
        OffsetDateTime now = OffsetDateTime.now();
        repository.deleteExpired(now);
        log.info("Cleaning is done for time: " + now);
    }
}

