package authe.com.auth2.Controller;

// import com.example.authapi.entity.User;
// import com.example.authapi.service.AuthService;
// import com.example.authapi.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // Pour @PreAuthorize
import org.springframework.web.bind.annotation.*;

import authe.com.auth2.Entity.User;
import authe.com.auth2.Service.AuthService;
import authe.com.auth2.Service.UserService;

import java.util.List;
// import java.util.Map;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthService authService;

    // Get profil current (besoin auth)
    @GetMapping("/profile")
    @PreAuthorize("hasRole('USER')") // Seul user connecté
    public ResponseEntity<User> getProfile() {
        // Pour simplicité, assume ID from token (ajoute extract de JwtUtils)
        return null; // Placeholder
    }

    // Update profil
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')") // User ou admin
    public ResponseEntity<User> updateProfile(@PathVariable Long id, @RequestBody User user) {
        User updated = authService.changeProfile(id, user); // Via service
        return ResponseEntity.ok(updated);
    }

    // Liste users (admin only)
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')") // Seul admin
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    // Delete (admin)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("Deleted");
    }

    // Activer/désactiver un compte utilisateur (Admin seulement)
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> toggleUserStatus(@PathVariable Long id, @RequestBody Map<String, Boolean> request) {
        Boolean enabled = request.get("enabled");
        if (enabled == null) {
            throw new RuntimeException("Le champ 'enabled' est requis");
        }
        User updated = userService.toggleUserStatus(id, enabled);
        return ResponseEntity.ok(updated);
    }

    // Modifier le rôle d'un utilisateur (Admin seulement)
    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> updateUserRole(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String role = request.get("role");
        if (role == null) {
            throw new RuntimeException("Le champ 'role' est requis");
        }
        User updated = userService.updateUserRole(id, role);
        return ResponseEntity.ok(updated);
    }

    // Récupérer un utilisateur par email (Admin seulement)
    @GetMapping("/email/{email}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> getUserByEmail(@PathVariable String email) {
        User user = userService.getUserByEmail(email);
        return ResponseEntity.ok(user);
    }

    // Mettre à jour complètement un utilisateur (Admin seulement)
    @PutMapping("/{id}/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> updateUserAsAdmin(@PathVariable Long id, @RequestBody User userUpdates) {
        User updated = userService.updateUser(id, userUpdates);
        return ResponseEntity.ok(updated);
    }

    // Récupérer un utilisateur par ID (Admin seulement)
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

}