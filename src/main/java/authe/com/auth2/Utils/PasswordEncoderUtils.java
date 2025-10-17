package authe.com.auth2.Utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // BCrypt pour hash
import org.springframework.stereotype.Component; // Bean Spring

@Component // Instance gérée par Spring
public class PasswordEncoderUtils {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(); // Crée l'encoder (salt auto)

    // Encode un mot de passe
    public String encodePassword(String rawPassword) {
        return encoder.encode(rawPassword); // Hash avec BCrypt (sécurisé, one-way)
    }

    // Vérifie si mot de passe match le hash
    public boolean matches(String rawPassword, String encodedPassword) {
        return encoder.matches(rawPassword, encodedPassword); // Compare sans re-hash
    }
}