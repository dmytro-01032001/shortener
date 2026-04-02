package shortener.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import shortener.controller.dto.create.CreateLinkRequest;
import shortener.controller.dto.update.UpdateLinkRequest;
import shortener.model.Link;
import shortener.model.User;
import shortener.repository.LinkRepository;
import shortener.repository.UserRepository;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LinkServiceTest {

    @Mock
    private LinkRepository linkRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private LinkService linkService;

    @Mock
    private UserService userService;

    private User testUser;
    private String username = "testUser";
    private String userId = "uuid-123";

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(userId);
        testUser.setName(username);
        testUser.setPasswordHash("password");
    }

    @Test
    void create_ShouldSaveLink() {
        CreateLinkRequest request = new CreateLinkRequest();
        request.setOriginal("https://google.com");

        when(linkRepository.save(any(Link.class))).thenAnswer(invocation -> {
            Link link = invocation.getArgument(0);
            link.setId(1L);
            return link;
        });

        linkService.create(userId, request);

        verify(linkRepository, times(1)).save(any(Link.class));
        verify(userService, times(1)).findById(testUser.getId());
    }

    @Test
    void getUserLinks_ShouldReturnList() {
        Link link = new Link();
        link.setShortened("abc123");
        link.setOriginal("https://google.com");
        link.setUser(testUser);
        link.setExpiresAt(OffsetDateTime.now().plusDays(1));
        link.setUsage(0);
        linkRepository.saveAndFlush(link);

        when(linkRepository.getUserLinks(testUser.getId())).thenReturn(List.of(link));

        List<Link> result = linkService.getUserLinks(userId, false).getUserLinks();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getShortened()).isEqualTo("abc123");
    }

    @Test
    void update_ShouldModifyExistingLink() {
        long linkId = 1L;
        UpdateLinkRequest request = new UpdateLinkRequest();
        request.setOriginal("https://new-url.com");
        request.setId(linkId);

        Link existingLink = new Link();
        existingLink.setId(linkId);
        existingLink.setUser(testUser);
        existingLink.setOriginal("old.com");
        existingLink.setShortened("short");
        linkRepository.saveAndFlush(existingLink);

        when(linkRepository.findById(linkId)).thenReturn(Optional.of(existingLink));

        linkService.update(userId, linkId, request);

        assertThat(existingLink.getOriginal()).isEqualTo("https://new-url.com");
        verify(linkRepository).save(existingLink);
    }

    @Test
    void delete_ShouldRemoveLink() {
        long linkId = 1L;
        Link existingLink = new Link();
        existingLink.setId(linkId);
        existingLink.setUser(testUser);
        existingLink.setOriginal("old.com");
        existingLink.setShortened("short");
        linkRepository.saveAndFlush(existingLink);

        when(linkRepository.findById(linkId)).thenReturn(Optional.of(existingLink));

        linkService.delete(userId, linkId);

        verify(linkRepository, times(1)).delete(argThat(link -> link.getId().equals(linkId)));
    }

    @Test
    void removeExpiredLinks_ShouldInvokeRepositoryMethod() {
        linkService.removeExpiredLinks();

        verify(linkRepository, times(1)).deleteExpired(any(OffsetDateTime.class));
    }
}