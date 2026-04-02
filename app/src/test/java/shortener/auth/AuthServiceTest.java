package shortener.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import shortener.auth.dto.Status;
import shortener.auth.dto.login.LoginRequest;
import shortener.auth.dto.login.LoginResponse;
import shortener.auth.dto.registration.RegistrationRequest;
import shortener.auth.dto.registration.RegistrationResponse;
import shortener.model.User;
import shortener.security.JwtUtil;
import shortener.service.UserService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void register_Success() {
        RegistrationRequest request = new RegistrationRequest();
        request.setName("newUser");
        request.setPassword("pAss5678");

        when(userService.findByUsername("newUser")).thenReturn(null);
        when(passwordEncoder.encode("pAss5678")).thenReturn("hashedPass");

        RegistrationResponse response = authService.register(request);

        assertEquals(Status.ok, response.getStatus());
        verify(userService, times(1)).saveUser(any(User.class));
    }

    @Test
    void register_UserAlreadyExists() {
        RegistrationRequest request = new RegistrationRequest();
        request.setName("existingUser");

        when(userService.findByUsername("existingUser")).thenReturn(new User());

        RegistrationResponse response = authService.register(request);

        assertEquals(Status.userAlreadyExists, response.getStatus());
        verify(userService, never()).saveUser(any());
    }

    @Test
    void login_Success() {
        LoginRequest request = new LoginRequest();
        request.setName("user");
        request.setPassword("pAss5678");

        User user = User.builder().name("user").passwordHash("hashed").build();

        when(userService.findByUsername("user")).thenReturn(user);
        when(passwordEncoder.matches("pAss5678", "hashed")).thenReturn(true);
        when(jwtUtil.generateToken("user")).thenReturn("mock-token");

        LoginResponse response = authService.login(request);

        assertEquals(Status.ok, response.getStatus());
        assertEquals("mock-token", response.getAuthToken());
    }

    @Test
    void login_InvalidPassword() {
        LoginRequest request = new LoginRequest();
        request.setName("user");
        request.setPassword("wrOng678");

        User user = User.builder().name("user").passwordHash("hashed").build();

        when(userService.findByUsername("user")).thenReturn(user);
        when(passwordEncoder.matches("wrOng678", "hashed")).thenReturn(false);

        LoginResponse response = authService.login(request);

        assertEquals(Status.invalidPassword, response.getStatus());
        assertNull(response.getAuthToken());
    }

    @Test
    void register_InvalidPassword() {
        RegistrationRequest request = new RegistrationRequest();
        request.setName("newUser2");
        request.setPassword("short");

        when(userService.findByUsername("newUser")).thenReturn(null);

        RegistrationResponse response = authService.register(request);

        assertEquals(Status.invalidPassword, response.getStatus());
        verify(userService, never()).saveUser(any());
    }
}