package authe.com.auth2.Utils;

import io.jsonwebtoken.Claims; // Import pour les claims JWT
import io.jsonwebtoken.Jwts; // Import principal JWT
import io.jsonwebtoken.SignatureAlgorithm; // Algo de signature
import io.jsonwebtoken.security.Keys; // Pour générer clés
import org.springframework.beans.factory.annotation.Value; // Pour injecter @Value de properties
import org.springframework.security.core.userdetails.UserDetails; // Pour UserDetails
import org.springframework.stereotype.Component; // Marque comme bean Spring

import javax.crypto.SecretKey; // Clé secrète
import java.util.Date; // Pour dates
import java.util.HashMap; // Map pour claims custom
import java.util.Map; // Interface Map
import java.util.function.Function; // Fonction générique

@Component // Spring gère l'instance (singleton)
public class JwtUtils {

    @Value("${jwt.secret}") // Injecte la valeur de jwt.secret depuis properties
    private String secret; // Stocke la clé secrète

    @Value("${jwt.expiration}") // Injecte jwt.expiration
    private Long expiration; // Durée du token en ms

    // Méthode pour extraire l'username du token
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject); // Subject = username
    }

    // Méthode générique pour extraire un claim
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token); // Extrait tous les claims
        return claimsResolver.apply(claims); // Applique la fonction fournie
    }

    // Extrait tous les claims (décrypte le token)
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder() // Builder pour parser
                .setSigningKey(getSignKey()) // Définit la clé de signature
                .build() // Construit le parser
                .parseClaimsJws(token) // Parse le token JWT
                .getBody(); // Retourne le body (claims)
    }

    // Génère un token pour un user
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>(); // Claims custom (ex: rôles)
        return createToken(claims, userDetails.getUsername()); // Crée avec username
    }

    // Génère token avec claims custom (ex: pour refresh)
    public String generateToken(UserDetails userDetails, Map<String, Object> extraClaims) {
        return createToken(extraClaims, userDetails.getUsername()); // Ajoute extraClaims
    }

    // Crée le token JWT
    private String createToken(Map<String, Object> extraClaims, String subject) {
        return Jwts.builder() // Builder pour créer JWT
                .setClaims(extraClaims) // Ajoute claims custom
                .setSubject(subject) // Subject = username
                .setIssuedAt(new Date(System.currentTimeMillis())) // Date d'émission
                .setExpiration(new Date(System.currentTimeMillis() + expiration)) // Expiration
                .signWith(getSignKey(), SignatureAlgorithm.HS256) // Signe avec HS256 (HMAC)
                .compact(); // Compacte en string
    }

    // Vérifie si token valide pour un user
    public Boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token); // Extrait username
        return (username.equals(userDetails.getUsername()) // Match username
                && !isTokenExpired(token)); // Pas expiré
    }

    // Check si token expiré
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date()); // Si expiration < now
    }

    // Extrait date expiration
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration); // Claim 'exp'
    }

    // Retourne la clé de signature (depuis secret)
    private SecretKey getSignKey() {
        byte[] keyBytes = secret.getBytes(); // Convertit secret en bytes
        return Keys.hmacShaKeyFor(keyBytes); // Crée clé HMAC-SHA
    }
}