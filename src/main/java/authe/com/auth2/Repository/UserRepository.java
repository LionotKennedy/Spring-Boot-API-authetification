package authe.com.auth2.Repository;


// import com.example.authapi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import authe.com.auth2.Entity.User;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);  // Find by username
    Optional<User> findByEmail(String email);  // Find by email
    boolean existsByUsername(String username);  // Check existence
    boolean existsByEmail(String email);  // Check existence
}