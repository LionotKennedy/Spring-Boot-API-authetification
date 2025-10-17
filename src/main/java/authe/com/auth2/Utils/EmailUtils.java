package authe.com.auth2.Utils;

import org.springframework.beans.factory.annotation.Autowired; // Pour injecter beans
import org.springframework.mail.SimpleMailMessage; // Message simple
import org.springframework.mail.javamail.JavaMailSender; // Sender
import org.springframework.stereotype.Component; // Bean

@Component
public class EmailUtils {

    @Autowired // Injecte le JavaMailSender (configuré dans properties)
    private JavaMailSender mailSender; // Instance pour envoyer

    // Envoie un email simple avec code
    public void sendVerificationCode(String toEmail, String code, String subject) {
        SimpleMailMessage message = new SimpleMailMessage(); // Crée message
        message.setTo(toEmail); // Destinataire
        message.setSubject(subject); // Sujet
        message.setText("Votre code de vérification : " + code); // Corps
        mailSender.send(message); // Envoie !
    }
}