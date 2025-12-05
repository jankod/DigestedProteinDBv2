package hr.ja.services;

import hr.ja.model.Role;
import hr.ja.model.User;
import hr.ja.model.UserRole;
import hr.ja.repo.UserRepository;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<User> get(UUID id) {
        return repository.findById(id);
    }

    public User save(User entity) {
        return repository.save(entity);
    }

    public void delete(UUID id) {
        repository.deleteById(id);
    }


    public int count() {
        return (int) repository.count();
    }

    public void ensureDefaultUsersExist() {
        if (repository.count() > 0) {
            return;
        }

        log.info("Creating default users... admin and user");
        createUser("admin", "Admin", "admin", Role.ADMIN);
        createUser("user", "User", "user", Role.USER);
    }

    private void createUser(String username, String name, String password, Role role) {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername(username);
        user.setName(name);
        user.setHashedPassword(passwordEncoder.encode(password));
        Set<UserRole> roles = new HashSet<>();
        roles.add(new UserRole(role));
        user.setRoles(roles);
        repository.save(user);
    }
}
