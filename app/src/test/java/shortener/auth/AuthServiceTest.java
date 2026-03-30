package shortener.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;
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
        request.setPassword("pass123");

        when(userService.findByUsername("newUser")).thenReturn(null);
        when(passwordEncoder.encode("pass123")).thenReturn("hashedPass");

        RegistrationResponse response = authService.register(request);

        assertEquals(RegistrationResponse.Error.ok, response.getError());
        verify(userService, times(1)).saveUser(any(User.class));
    }

    @Test
    void register_UserAlreadyExists() {
        RegistrationRequest request = new RegistrationRequest();
        request.setName("existingUser");

        when(userService.findByUsername("existingUser")).thenReturn(new User());

        RegistrationResponse response = authService.register(request);

        assertEquals(RegistrationResponse.Error.userAlreadyExists, response.getError());
        verify(userService, never()).saveUser(any());
    }

    @Test
    void login_Success() {
        LoginRequest request = new LoginRequest();
        request.setName("user");
        request.setPassword("pass");

        User user = User.builder().name("user").passwordHash("hashed").build();

        when(userService.findByUsername("user")).thenReturn(user);
        when(passwordEncoder.matches("pass", "hashed")).thenReturn(true);
        when(jwtUtil.generateToken("user")).thenReturn("mock-token");

        LoginResponse response = authService.login(request);

        assertEquals(LoginResponse.Error.ok, response.getError());
        assertEquals("mock-token", response.getAuthToken());
    }

    @Test
    void login_InvalidPassword() {
        LoginRequest request = new LoginRequest();
        request.setName("user");
        request.setPassword("wrong");

        User user = User.builder().name("user").passwordHash("hashed").build();

        when(userService.findByUsername("user")).thenReturn(user);
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        LoginResponse response = authService.login(request);

        assertEquals(LoginResponse.Error.invalidPassword, response.getError());
        assertNull(response.getAuthToken());
    }
}