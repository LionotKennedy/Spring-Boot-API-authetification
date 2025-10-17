package authe.com.auth2.Repository;


// import com.example.authapi.entity.Role;  // Import entity
import org.springframework.data.jpa.repository.JpaRepository;  // Interface de base JPA
import org.springframework.stereotype.Repository;  // Marque comme repo

import authe.com.auth2.Entity.Role;

import java.util.Optional;  // Pour Optional

@Repository  // Spring scanne et crée impl auto
public interface RoleRepository extends JpaRepository<Role, Long> {  // <Entity, ID Type>

    Optional<Role> findByName(String name);  // Query auto : find by name (retourne Optional)
}