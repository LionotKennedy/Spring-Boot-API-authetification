package authe.com.auth2.Utils;

import org.springframework.stereotype.Component; // Bean

import java.security.SecureRandom; // Random sécurisé

@Component
public class CodeGeneratorUtils {

    private final SecureRandom random = new SecureRandom(); // Générateur crypto

    // Génère un code 6 chiffres
    public String generateVerificationCode() {
        int code = random.nextInt(900000) + 100000; // 100000 à 999999
        return String.valueOf(code); // Convertit en string
    }
}