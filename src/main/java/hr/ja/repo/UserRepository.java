package hr.ja.repo;

import java.util.Optional;
import java.util.UUID;

import hr.ja.model.User;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends CrudRepository<User, UUID> {

    Optional<User> findByUsername(String username);
}
