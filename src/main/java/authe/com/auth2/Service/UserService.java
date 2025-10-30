// package authe.com.auth2.Service;

// import org.springframework.beans.factory.annotation.Autowired;  // Autowired
// import org.springframework.security.core.userdetails.UserDetails;  // UserDetails
// import org.springframework.security.core.userdetails.UserDetailsService;  // Service pour load user
// import org.springframework.security.core.userdetails.UsernameNotFoundException;  // Exception
// import org.springframework.stereotype.Service;  // Service layer

// import authe.com.auth2.Entity.User;
// import authe.com.auth2.Repository.UserRepository;
// import authe.com.auth2.Utils.PasswordEncoderUtils;

// import java.util.List;  // Liste

// @Service  // Marque comme service Spring
// public class UserService implements UserDetailsService {  // Implémente pour Security (loadUserByUsername)

//     @Autowired  // Injecte repo
//     private UserRepository userRepository;

//     @Autowired  // Injecte encoder
//     private PasswordEncoderUtils passwordEncoder;

//     // Load user par username (appelé par Security)
//     @Override
//     public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
//         User user = userRepository.findByUsername(username)  // Trouve user
//                 .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));  // Throw si pas trouvé
//         return user;  // Retourne user (qui implémente UserDetails)
//     }

//     // Crée un user (sign up)
//     public User createUser(User user) {
//         if (userRepository.existsByUsername(user.getUsername())) {  // Check si username existe
//             throw new RuntimeException("Username already exists");  // Erreur
//         }
//         if (userRepository.existsByEmail(user.getEmail())) {  // Check email
//             throw new RuntimeException("Email already exists");
//         }
//         user.setPassword(passwordEncoder.encodePassword(user.getPassword()));  // Hash password
//         user.setEnabled(false);  // Désactivé jusqu'à vérif
//         user.setRole(getDefaultRole());  // Rôle par défaut (on définit plus bas)
//         return userRepository.save(user);  // Sauvegarde en BDD
//     }

//     // Rôle par défaut (USER) - simplifié, utilise RoleService en prod
//     private User getDefaultRole() {  // À implémenter avec RoleRepo
//         // TODO: Inject RoleRepo et findByName("USER")
//         return null;  // Placeholder ; ajoute RoleRepo pour vrai
//     }

//     // Liste tous users (pour admin)
//     public List<User> getAllUsers() {
//         return userRepository.findAll();  // Query auto
//     }

//     // Trouve par ID
//     public User getUserById(Long id) {
//         return userRepository.findById(id)  // Optional
//                 .orElseThrow(() -> new RuntimeException("User not found"));  // Throw si null
//     }

//     // Met à jour profil
//     public User updateUser(Long id, User updatedUser) {
//         User existing = getUserById(id);  // Trouve existant
//         existing.setFirstName(updatedUser.getFirstName());  // Update champs
//         existing.setLastName(updatedUser.getLastName());
//         existing.setEmail(updatedUser.getEmail());  // Vérifie unique si change
//         if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
//             existing.setPassword(passwordEncoder.encodePassword(updatedUser.getPassword()));
//         }
//         return userRepository.save(existing);  // Sauvegarde
//     }

//     // Supprime user
//     public void deleteUser(Long id) {
//         userRepository.deleteById(id);  // Delete auto
//     }
// }

package authe.com.auth2.Service;

import org.springframework.beans.factory.annotation.Autowired; // Autowired
import org.springframework.security.core.userdetails.UserDetails; // UserDetails
import org.springframework.security.core.userdetails.UserDetailsService; // Service pour load user
import org.springframework.security.core.userdetails.UsernameNotFoundException; // Exception
import org.springframework.stereotype.Service; // Service layer

import authe.com.auth2.Entity.Role; // <-- AJOUTÉ : Import pour Role
import authe.com.auth2.Entity.User;
import authe.com.auth2.Repository.RoleRepository; // <-- AJOUTÉ : Import pour RoleRepo
import authe.com.auth2.Repository.UserRepository;
import authe.com.auth2.Utils.PasswordEncoderUtils;
import jakarta.annotation.PostConstruct;

import java.util.List; // Liste

@Service // Marque comme service Spring
public class UserService implements UserDetailsService { // Implémente pour Security (loadUserByUsername)

    @Autowired // Injecte repo
    private UserRepository userRepository;

    @Autowired // Injecte encoder
    private PasswordEncoderUtils passwordEncoder;

    // <-- AJOUTÉ : Injecte RoleRepository pour fetch rôles
    @Autowired
    private RoleRepository roleRepository;

    // Load user par username (appelé par Security)
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username) // Trouve user
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username)); // Throw si pas trouvé
        return user; // Retourne user (qui implémente UserDetails)
    }

    // Crée un user (sign up)
    public User createUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) { // Check si username existe
            throw new RuntimeException("Username already exists"); // Erreur
        }
        if (userRepository.existsByEmail(user.getEmail())) { // Check email
            throw new RuntimeException("Email already exists");
        }
        user.setPassword(passwordEncoder.encodePassword(user.getPassword())); // Hash password
        // MODIFIÉ : Active automatiquement pour le développement
        // user.setEnabled(true);
        user.setEnabled(false); // Désactivé jusqu'à vérif
        user.setRole(getDefaultRole()); // Rôle par défaut (MAINTENANT CORRECT : retourne Role)
        return userRepository.save(user); // Sauvegarde en BDD
    }

    // Rôle par défaut (USER) - CORRIGÉ : Retourne Role, fetch via repo
    // private Role getDefaultRole() {
    // return roleRepository.findByName("USERS") // Cherche rôle "USER"
    // .orElseThrow(() -> new RuntimeException("Default role 'USER' not found.
    // Insert it in DB.")); // Throw si pas trouvé
    // // En prod : Si pas trouvé, tu peux le créer auto : Role defaultRole = new
    // Role(); defaultRole.setName("USER"); return roleRepository.save(defaultRole);
    // }
    private Role getDefaultRole() {
        return roleRepository.findByName("USER")
                .orElseGet(() -> {
                    // Crée le rôle s'il n'existe pas
                    Role defaultRole = new Role();
                    defaultRole.setName("USER");
                    return roleRepository.save(defaultRole);
                });
    }

    // Liste tous users (pour admin)
    public List<User> getAllUsers() {
        return userRepository.findAll(); // Query auto
    }

    // Trouve par ID
    public User getUserById(Long id) {
        return userRepository.findById(id) // Optional
                .orElseThrow(() -> new RuntimeException("User not found")); // Throw si null
    }

    // Met à jour profil
    // public User updateUser(Long id, User updatedUser) {
    // User existing = getUserById(id); // Trouve existant
    // existing.setFirstName(updatedUser.getFirstName()); // Update champs
    // existing.setLastName(updatedUser.getLastName());
    // existing.setEmail(updatedUser.getEmail()); // Vérifie unique si change (TODO:
    // Ajoute check existsByEmail si
    // // email change)
    // if (updatedUser.getPassword() != null &&
    // !updatedUser.getPassword().isEmpty()) {
    // existing.setPassword(passwordEncoder.encodePassword(updatedUser.getPassword()));
    // }
    // // Note : Ne change pas le rôle ici (admin only si besoin)
    // return userRepository.save(existing); // Sauvegarde
    // }

    public User updateUser(Long id, User updatedUser) {
        User existing = getUserById(id);

        // Mettre à jour seulement les champs non-nulls
        if (updatedUser.getFirstName() != null) {
            existing.setFirstName(updatedUser.getFirstName());
        }
        if (updatedUser.getLastName() != null) {
            existing.setLastName(updatedUser.getLastName());
        }
        if (updatedUser.getEmail() != null && !updatedUser.getEmail().equals(existing.getEmail())) {
            // Vérifier si le nouvel email n'existe pas déjà
            if (userRepository.existsByEmail(updatedUser.getEmail())) {
                throw new RuntimeException("Email already exists");
            }
            existing.setEmail(updatedUser.getEmail());
        }
        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
            existing.setPassword(passwordEncoder.encodePassword(updatedUser.getPassword()));
        }

        return userRepository.save(existing);
    }

    // Supprime user
    public void deleteUser(Long id) {
        userRepository.deleteById(id); // Delete auto
    }

    // Activer/désactiver un compte utilisateur
    public User toggleUserStatus(Long userId, boolean enabled) {
        User user = getUserById(userId);
        user.setEnabled(enabled);
        return userRepository.save(user);
    }

    // Modifier le rôle d'un utilisateur
    public User updateUserRole(Long userId, String roleName) {
        User user = getUserById(userId);
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Role not found: " + roleName));
        user.setRole(role);
        return userRepository.save(user);
    }

    // Ajoutez cette méthode dans UserService.java
    @PostConstruct
    public void initRoles() {
        // Créer le rôle ADMIN s'il n'existe pas
        if (!roleRepository.findByName("ADMIN").isPresent()) {
            Role adminRole = new Role();
            adminRole.setName("ADMIN");
            roleRepository.save(adminRole);
        }

        // S'assurer que le rôle USER existe
        getDefaultRole();
    }

    // Rechercher un utilisateur par email
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
    }

    // Vérifier si un utilisateur existe par ID
    public boolean userExists(Long userId) {
        return userRepository.existsById(userId);
    }
}