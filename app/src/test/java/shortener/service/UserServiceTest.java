package shortener.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import shortener.model.User;
import shortener.repository.UserRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId("uuid-123");
        testUser.setName("testUser");
    }

    @Test
    void findByUsername_ShouldReturnUser_WhenExists() {
        // Arrange
        when(userRepository.findByName("testUser")).thenReturn(Optional.of(testUser));

        // Act
        User result = userService.findByUsername("testUser");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("testUser");
        verify(userRepository).findByName("testUser");
    }

    @Test
    void findByUsername_ShouldReturnNull_WhenNotExists() {
        // Arrange
        when(userRepository.findByName("unknown")).thenReturn(Optional.empty());

        // Act
        User result = userService.findByUsername("unknown");

        // Assert
        assertThat(result).isNull();
    }

    @Test
    void findById_ShouldReturnUser_WhenExists() {
        // Arrange
        when(userRepository.findById("uuid-123")).thenReturn(Optional.of(testUser));

        // Act
        User result = userService.findById("uuid-123");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("uuid-123");
    }

    @Test
    void findById_ShouldReturnNull_WhenNotExists() {
        // Arrange
        when(userRepository.findById("non-existent")).thenReturn(Optional.empty());

        // Act
        User result = userService.findById("non-existent");

        // Assert
        assertThat(result).isNull();
    }

    @Test
    void saveUser_ShouldReturnSavedUser() {
        // Arrange
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // Act
        User result = userService.saveUser(new User());

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("uuid-123");
        verify(userRepository).save(any(User.class));
    }
}