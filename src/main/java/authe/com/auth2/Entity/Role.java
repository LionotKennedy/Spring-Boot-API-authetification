package authe.com.auth2.Entity;

import jakarta.persistence.*; // Imports JPA
import lombok.Data; // Lombok : getters/setters/toString/equals/hashCode auto
import lombok.NoArgsConstructor; // Constructeur vide
import lombok.AllArgsConstructor; // Constructeur full

@Entity // Marque comme table BDD
@Table(name = "roles") // Nom de table
@Data // Lombok magic
@NoArgsConstructor
@AllArgsConstructor
public class Role {

    @Id // Clé primaire
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-incrément
    private Long id; // ID auto

    @Column(nullable = false, unique = true) // Colonne non-null, unique
    private String name; // Nom du rôle (ex: "USER", "ADMIN")
}