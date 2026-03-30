package shortener.service;

import shortener.model.User;
import shortener.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repository;

    public User findByUsername(String username) {
        Optional<User> user = repository.findByName(username);

        if (user.isEmpty()) {
            return null;
        }

        return user.get();
    }

    public User saveUser(User user) {
        return repository.save(user);
    }

    public User findById(String id) {
        Optional<User> user = repository.findById(id);

        if (user.isEmpty()) {
            return null;
        }

        return user.get();
    }
}

