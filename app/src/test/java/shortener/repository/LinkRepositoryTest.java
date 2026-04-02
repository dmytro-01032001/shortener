package shortener.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import shortener.model.Link;
import shortener.model.User;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class LinkRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private LinkRepository linkRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    @WithMockUser
    void testSaveAndRetrieve() {
        User user = new User();
        user.setName("test_user1");
        user.setPasswordHash("password");
        user = userRepository.saveAndFlush(user);

        Link link = new Link();
        link.setOriginal("https://quick.com");
        link.setShortened("quick");
        link.setExpiresAt(OffsetDateTime.now().plusDays(30));
        link.setUsage(0);
        link.setUser(user);

        linkRepository.save(link);

        Optional<Link> result = linkRepository.findByShortCode("quick");

        assertThat(result).isPresent();
        assertThat(result.get().getOriginal()).isEqualTo("https://quick.com");
    }

    @Test
    void shouldDeleteOnlyExpiredLinks() {
        User user = new User();
        user.setName("test_user2");
        user.setPasswordHash("password");
        user = userRepository.saveAndFlush(user);

        OffsetDateTime now = OffsetDateTime.now();

        Link expiredLink = new Link();
        expiredLink.setOriginal("https://old.com");
        expiredLink.setShortened("old");
        expiredLink.setExpiresAt(now.minusDays(1));
        expiredLink.setUsage(0);
        expiredLink.setUser(user);

        Link activeLink = new Link();
        activeLink.setOriginal("https://fresh.com");
        activeLink.setShortened("fresh");
        activeLink.setUser(user);
        activeLink.setUsage(0);
        activeLink.setExpiresAt(now.plusDays(1));

        linkRepository.saveAllAndFlush(List.of(expiredLink, activeLink));

        linkRepository.deleteExpired(now);

        Optional<Link> deleted = linkRepository.findByShortCode("old");
        Optional<Link> stayed = linkRepository.findByShortCode("fresh");

        assertThat(deleted).isEmpty();
        assertThat(stayed).isPresent();
    }

    @Test
    void shouldReturnLinksOnlyForSpecificUser() {
        User user1 = new User();
        user1.setName("user_one");
        user1.setPasswordHash("password");
        user1 = userRepository.saveAndFlush(user1);

        Link link1 = new Link();
        link1.setOriginal("https://google.com");
        link1.setShortened("gogl");
        link1.setUser(user1);
        link1.setExpiresAt(OffsetDateTime.now().plusDays(1));
        link1.setUsage(0);
        linkRepository.save(link1);

        User user2 = new User();
        user2.setName("user_two");
        user2.setPasswordHash("password");
        user2 = userRepository.saveAndFlush(user2);

        Link link2 = new Link();
        link2.setOriginal("https://github.com");
        link2.setShortened("gthb");
        link2.setUser(user2);
        link2.setExpiresAt(OffsetDateTime.now().plusDays(1));
        link2.setUsage(0);
        linkRepository.save(link2);

        linkRepository.flush();

        List<Link> userOneLinks = linkRepository.getUserLinks(user1.getId());

        assertThat(userOneLinks).hasSize(1);
        assertThat(userOneLinks.get(0).getShortened()).isEqualTo("gogl");
        assertThat(userOneLinks.get(0).getUser().getName()).isEqualTo("user_one");
        
        assertThat(userOneLinks).extracting(Link::getShortened).doesNotContain("gthb");
    }
}