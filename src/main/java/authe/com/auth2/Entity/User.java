package authe.com.auth2.Entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.security.core.GrantedAuthority; // Pour rôles Security
import org.springframework.security.core.authority.SimpleGrantedAuthority; // Authority simple
import org.springframework.security.core.userdetails.UserDetails; // Interface UserDetails pour Security

import java.util.Collection; // Pour liste
import java.util.List; // Liste
// import java.util.stream.Collectors; // Stream pour map

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails { // Implémente UserDetails pour Spring Security

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username; // Username unique

    @Column(nullable = false)
    private String password; // Hashé

    @Column(nullable = false, unique = true)
    private String email; // Email unique

    private String firstName; // Prénom optionnel
    private String lastName; // Nom optionnel

    private boolean isEnabled = false; // Compte activé (après vérif email)

    private String verificationCode; // Code temp pour vérif/reset

    @ManyToOne(fetch = FetchType.EAGER) // Relation many-to-one avec Role, charge eager
    @JoinColumn(name = "role_id", nullable = false) // Colonne foreign key
    private Role role; // Un rôle par user (simplifié ; pour multi-rôles, utilise Set<Role>)

    // Implémente UserDetails : retourne les authorities (rôles)
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.getName())); // Ex: "ROLE_USER"
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // Compte non expiré
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // Non verrouillé
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Credentials non expirés
    }

    @Override
    public boolean isEnabled() { // Retourne si activé
        return this.isEnabled;
    }
}