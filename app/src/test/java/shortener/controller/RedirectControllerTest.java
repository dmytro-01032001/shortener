package shortener.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import shortener.model.Link;
import shortener.repository.LinkRepository;
import shortener.service.LinkService;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;
import java.util.Optional;

@WebMvcTest(RedirectController.class)
class RedirectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LinkService linkService;

    @MockitoBean
    private LinkRepository repository;

    @Test
    @WithMockUser
    void shouldRedirectToOriginalUrl() throws Exception {
        String shortCode = "abc123";
        String originalUrl = "https://google.com";
        OffsetDateTime expiresAt = OffsetDateTime.now().plusDays(30);
        Link link = new Link();
        link.setOriginal(originalUrl);
        link.setShortened(shortCode);
        link.setExpiresAt(expiresAt);
        link.setUsage(0);

        when(repository.findByShortCode(shortCode)).thenReturn(Optional.of(link));

        mockMvc.perform(get("/{shortCode}", shortCode))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", originalUrl));
    }

    @Test
    @WithMockUser
    void shouldReturnNotFound_WhenLinkDoesNotExist() throws Exception {
        when(repository.findByShortCode("unknown")).thenReturn(Optional.empty());

        mockMvc.perform(get("/unknown"))
                .andExpect(status().isNotFound());
    }
}