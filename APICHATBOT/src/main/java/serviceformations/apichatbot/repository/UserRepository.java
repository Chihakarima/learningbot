package serviceformations.apichatbot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import serviceformations.apichatbot.entities.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    List<User> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String name, String email);

    boolean existsByEmailIgnoreCase(String email);
}
