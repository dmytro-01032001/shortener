package shortener.controller;

import java.io.IOException;
import java.net.URI;
import java.time.OffsetDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import shortener.model.Link;
import shortener.repository.LinkRepository;
import shortener.service.LinkService;

@RestController
@RequiredArgsConstructor
public class RedirectController {
    private final LinkRepository repository;

    @GetMapping("/")
    public void rootRedirect(HttpServletResponse response) throws IOException {
        response.sendRedirect("/index.html");
    }
    
    @GetMapping("/{shortCode:[a-zA-Z0-9]+}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        Link link = repository.findByShortCode(shortCode)
            .filter(l -> l.getExpiresAt().isAfter(OffsetDateTime.now()))
            .orElse(null);

        if (link == null) {
            return ResponseEntity.notFound().build();
        }

        link.setUsage(link.getUsage() + 1);
        repository.save(link);

        return ResponseEntity.status(HttpStatus.FOUND)
            .location(URI.create(link.getOriginal()))
            .build();
    }
}
