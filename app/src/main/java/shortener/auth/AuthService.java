package shortener.auth;

import shortener.auth.dto.Status;
import shortener.auth.dto.login.LoginRequest;
import shortener.auth.dto.login.LoginResponse;
import shortener.auth.dto.registration.RegistrationRequest;
import shortener.auth.dto.registration.RegistrationResponse;
import shortener.security.JwtUtil;
import shortener.model.User;
import shortener.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class AuthService {
    private static final int MAX_NAME_LENGTH = 100;

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public RegistrationResponse register(RegistrationRequest request) {
        User existingUser = userService.findByUsername(request.getName());

        if (Objects.nonNull(existingUser)) {
            return RegistrationResponse.failed(Status.userAlreadyExists);
        }

        Optional<Status> validationError = validateFields(
            request,
            RegistrationRequest::getName,
            RegistrationRequest::getPassword
        );

        if (validationError.isPresent()) {
            return RegistrationResponse.failed(validationError.get());
        }

        userService.saveUser(
            User.builder()
            // .userId(request.getEmail())
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .name(request.getName())
            .build()
        );

        return RegistrationResponse.success();
    }

    public LoginResponse login(LoginRequest request) {
        Optional<Status> validationError = validateFields(
            request,
            LoginRequest::getName,
            LoginRequest::getPassword
        );

        if (validationError.isPresent()) {
            return LoginResponse.failed(validationError.get());
        }

        User user = userService.findByUsername(request.getName());
        
        if (Objects.isNull(user)) {
            return LoginResponse.failed(Status.invalidName);
        }
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            return LoginResponse.failed(Status.invalidPassword);
        }
        
        String authToken = jwtUtil.generateToken(request.getName());
        
        return LoginResponse.success(authToken);
    }

    private <T> Optional<Status>  validateFields(
        T request,
        Function<T, String> nameExtractor,
        Function<T, String> passExtractor
    ) {
        String password = passExtractor.apply(request);
        String name = nameExtractor.apply(request);

        if (!PasswordValidator.isValid(password)) {
            return Optional.of(Status.invalidPassword);
        }

        if (Objects.isNull(name) || name.length() > MAX_NAME_LENGTH ) {
            return Optional.of(Status.invalidName);
        }

        return Optional.empty();
    }
}

