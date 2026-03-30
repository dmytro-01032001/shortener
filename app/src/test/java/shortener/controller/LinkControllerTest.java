package shortener.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import shortener.controller.dto.create.CreateLinkRequest;
import shortener.controller.dto.create.CreateLinkResponse;
import shortener.controller.dto.get.GetUserLinksResponse;
import shortener.controller.dto.update.UpdateLinkRequest;
import shortener.controller.dto.update.UpdateLinkResponse;
import shortener.model.Link;
import shortener.model.User;
import shortener.service.LinkService;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LinkController.class)
class LinkControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LinkService linkService;

    private ObjectMapper objectMapper;

    private User testUser;
    private final String userId = "uuid-123";

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(userId);
        testUser.setName("testUser");
        objectMapper = new ObjectMapper();
    }

    @Test
    void create_ShouldReturn200() throws Exception {
        CreateLinkRequest request = new CreateLinkRequest();
        request.setOriginal("https://google.com");
        CreateLinkResponse response = new CreateLinkResponse();
        response.setShortened("abc");
        response.setCreatedLinkId(1L);

        when(linkService.create(eq(userId), any(CreateLinkRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/links")
                        .with(user(testUser))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shortened").value("abc"));
    }

    @Test
    void getUserLinks_ShouldReturnLinks() throws Exception {
        GetUserLinksResponse response = new GetUserLinksResponse();
        response.setUserLinks(List.of());
        
        when(linkService.getUserLinks(userId)).thenReturn(response);

        mockMvc.perform(get("/api/v1/links")
                        .with(user(testUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userLinks").isArray());
    }

    @Test
    void delete_ShouldReturnOk() throws Exception {
        mockMvc.perform(delete("/api/v1/links")
                        .param("id", "1")
                        .with(user(testUser))
                        .with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    void create_WithoutUser_ShouldReturn401() throws Exception {
        mockMvc.perform(post("/api/v1/links")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void update_ShouldReturnUpdatedLink() throws Exception {
        String originalUrl = "https://new-url.com";

        UpdateLinkRequest request = new UpdateLinkRequest();
        request.setId(1L);
        request.setOriginal(originalUrl);

        String shortCode = "abc123";
        OffsetDateTime expiresAt = OffsetDateTime.now().plusDays(30);
        Link link = new Link();
        link.setOriginal(originalUrl);
        link.setShortened(shortCode);
        link.setExpiresAt(expiresAt);
        link.setUsage(0);

        UpdateLinkResponse response = new UpdateLinkResponse();
        response.setError(UpdateLinkResponse.Error.ok);
        response.setUpdatedLink(link);

        // Налаштовуємо мок сервісу
        // Важливо: використовуємо eq(userId) для першого аргументу та any() для об'єкта запиту
        when(linkService.update(eq(userId), any(UpdateLinkRequest.class))).thenReturn(response);

        // 2. Act & Assert
        mockMvc.perform(patch("/api/v1/links")
                        .with(user(testUser))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.error").value(UpdateLinkResponse.Error.ok.toString()));
                
        // Перевіряємо, чи викликався сервіс з правильними параметрами
        verify(linkService).update(eq(userId), any(UpdateLinkRequest.class));
    }
}