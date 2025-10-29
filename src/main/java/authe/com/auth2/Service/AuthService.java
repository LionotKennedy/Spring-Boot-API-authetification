// package authe.com.auth2.Service;


// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.security.authentication.AuthenticationManager; // Pour authenticate
// import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; // Token auth
// import org.springframework.security.core.Authentication; // Result auth
// import org.springframework.security.core.userdetails.UserDetails;
// import org.springframework.stereotype.Service;

// import authe.com.auth2.Entity.User;
// import authe.com.auth2.Repository.UserRepository;
// import authe.com.auth2.Utils.CodeGeneratorUtils;
// import authe.com.auth2.Utils.EmailUtils;
// import authe.com.auth2.Utils.JwtUtils;
// import authe.com.auth2.Utils.PasswordEncoderUtils;

// import java.util.HashMap; // Pour blacklist logout
// import java.util.Map; // Map

// @Service
// public class AuthService {

//     @Autowired
//     private AuthenticationManager authenticationManager; // Géré par SecurityConfig

//     @Autowired
//     private JwtUtils jwtUtils;

//     @Autowired
//     private UserRepository userRepository;

//     @Autowired
//     private PasswordEncoderUtils passwordEncoder;

//     @Autowired
//     private CodeGeneratorUtils codeGenerator;

//     @Autowired
//     private EmailUtils emailUtils;

//     // Sign In : Auth + JWT
//     public String signIn(String username, String password) {
//         // Auth via manager (check user/pass)
//         Authentication authentication = authenticationManager.authenticate(
//                 new UsernamePasswordAuthenticationToken(username, password) // Crée token avec creds
//         );
//         // Si ok, charge user details
//         UserDetails userDetails = (UserDetails) authentication.getPrincipal();
//         // Génère JWT
//         return jwtUtils.generateToken(userDetails); // Token string
//     }

//     // Sign Up : Délégué à UserService + envoi code vérif
//     public User signUp(User user) {
//         User created = userService.createUser(user); // Crée (via UserService)
//         String code = codeGenerator.generateVerificationCode(); // Génère code
//         created.setVerificationCode(code); // Stocke
//         userRepository.save(created); // Update
//         // Envoi email
//         emailUtils.sendVerificationCode(created.getEmail(), code, "Vérifiez votre email");
//         return created;
//     }

//     // Vérif email
//     public void verifyEmail(String email, String code) {
//         User user = userRepository.findByEmail(email)
//                 .orElseThrow(() -> new RuntimeException("User not found"));
//         if (!user.getVerificationCode().equals(code)) { // Check code
//             throw new RuntimeException("Invalid code");
//         }
//         user.setEnabled(true); // Active
//         user.setVerificationCode(null); // Clear code
//         userRepository.save(user);
//     }

//     // Forgot Password : Envoi code
//     public void forgotPassword(String email) {
//         User user = userRepository.findByEmail(email)
//                 .orElseThrow(() -> new RuntimeException("Email not found"));
//         String code = codeGenerator.generateVerificationCode();
//         user.setVerificationCode(code);
//         userRepository.save(user);
//         emailUtils.sendVerificationCode(email, code, "Réinitialisez votre mot de passe");
//     }

//     // Reset Password
//     public void resetPassword(String email, String code, String newPassword) {
//         User user = userRepository.findByEmail(email)
//                 .orElseThrow(() -> new RuntimeException("User not found"));
//         if (!user.getVerificationCode().equals(code)) {
//             throw new RuntimeException("Invalid code");
//         }
//         user.setPassword(passwordEncoder.encodePassword(newPassword));
//         user.setVerificationCode(null);
//         userRepository.save(user);
//     }

//     // Logout : Ajoute token à blacklist (simplifié ; en prod utilise Redis)
//     private Map<String, Long> blacklistedTokens = new HashMap<>(); // In-memory (pas persistant)

//     public void logout(String token) {
//         blacklistedTokens.put(token, System.currentTimeMillis()); // Ajoute avec timestamp
//     }

//     // Check si token blacklisted (appelé dans filter)
//     public boolean isTokenBlacklisted(String token) {
//         if (blacklistedTokens.containsKey(token)) { // Si existe
//             Long timestamp = blacklistedTokens.get(token);
//             if (System.currentTimeMillis() - timestamp < 86400000) { // Si <24h
//                 return true; // Blacklisted
//             }
//             blacklistedTokens.remove(token); // Clean expired
//         }
//         return false;
//     }

//     // Change Profile : Délégué à UserService
//     public User changeProfile(Long userId, User updates) {
//         return userService.updateUser(userId, updates);
//     }
// }

// Sign In : Auth + JWT
// public String signIn(String username, String password) {
//     // Auth via manager (check user/pass)
//     Authentication authentication = authenticationManager.authenticate(
//             new UsernamePasswordAuthenticationToken(username, password) // Crée token avec creds
//     );
//     // Si ok, charge user details
//     UserDetails userDetails = (UserDetails) authentication.getPrincipal();
//     // Génère JWT
//     return jwtUtils.generateToken(userDetails); // Token string
// }










package authe.com.auth2.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager; // Pour authenticate
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; // Token auth
import org.springframework.security.core.Authentication; // Result auth
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import authe.com.auth2.Entity.User; // Import User
import authe.com.auth2.Repository.UserRepository;
// import authe.com.auth2.Service.UserService; // <-- AJOUTÉ : Import pour UserService
import authe.com.auth2.Utils.CodeGeneratorUtils;
import authe.com.auth2.Utils.EmailUtils;
import authe.com.auth2.Utils.JwtUtils;
import authe.com.auth2.Utils.PasswordEncoderUtils;

import java.util.HashMap; // Pour blacklist logout
import java.util.Map; // Map

@Service
public class AuthService {

    // @Autowired
    // private AuthenticationManager authenticationManager; // Géré par SecurityConfig

    @Autowired
    private AuthenticationManager authenticationManager; // <-- AJOUTÉ

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoderUtils passwordEncoder;

    @Autowired
    private CodeGeneratorUtils codeGenerator;

    @Autowired
    private EmailUtils emailUtils;

    // <-- AJOUTÉ : Injection de UserService pour déléguer createUser et updateUser
    @Autowired
    private UserService userService;


//     public String signIn(String username, String password, AuthenticationManager manager) {
//     Authentication auth = manager.authenticate(
//             new UsernamePasswordAuthenticationToken(username, password));
//     UserDetails userDetails = (UserDetails) auth.getPrincipal();
//     return jwtUtils.generateToken(userDetails);
// }

// MODIFIÉ : Supprime le paramètre manager
    // public String signIn(String username, String password) {
    //     Authentication auth = authenticationManager.authenticate(
    //             new UsernamePasswordAuthenticationToken(username, password));
    //     UserDetails userDetails = (UserDetails) auth.getPrincipal();
    //     return jwtUtils.generateToken(userDetails);
    // }



    // Modifie signIn : SUPPRIME le param "manager", utilise le field
    public String signIn(String username, String password) {  // <-- Plus de "AuthenticationManager manager"
        Authentication auth = authenticationManager.authenticate(  // <-- Utilise le field injecté
                new UsernamePasswordAuthenticationToken(username, password));
        UserDetails userDetails = (UserDetails) auth.getPrincipal();
        return jwtUtils.generateToken(userDetails);
    }

    // Sign Up : Délégué à UserService + envoi code vérif
    public User signUp(User user) {
        if (userService == null) { // <-- OPTIONNEL : Check pour debug (enlève en prod)
            throw new RuntimeException("UserService not injected!");
        }
        User created = userService.createUser(user); // Crée (via UserService) - MAINTENANT OK
        String code = codeGenerator.generateVerificationCode(); // Génère code
        created.setVerificationCode(code); // Stocke
        userRepository.save(created); // Update
        // Envoi email
        emailUtils.sendVerificationCode(created.getEmail(), code, "Vérifiez votre email");
        return created;
    }

    // Vérif email
    public void verifyEmail(String email, String code) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (!user.getVerificationCode().equals(code)) { // Check code
            throw new RuntimeException("Invalid code");
        }
        user.setEnabled(true); // Active
        user.setVerificationCode(null); // Clear code
        userRepository.save(user);
    }

    // Forgot Password : Envoi code
    public void forgotPassword(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email not found"));
        String code = codeGenerator.generateVerificationCode();
        user.setVerificationCode(code);
        userRepository.save(user);
        emailUtils.sendVerificationCode(email, code, "Réinitialisez votre mot de passe");
    }

    // Reset Password
    public void resetPassword(String email, String code, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (!user.getVerificationCode().equals(code)) {
            throw new RuntimeException("Invalid code");
        }
        user.setPassword(passwordEncoder.encodePassword(newPassword));
        user.setVerificationCode(null);
        userRepository.save(user);
    }

    // Logout : Ajoute token à blacklist (simplifié ; en prod utilise Redis)
    private Map<String, Long> blacklistedTokens = new HashMap<>(); // In-memory (pas persistant)

    public void logout(String token) {
        blacklistedTokens.put(token, System.currentTimeMillis()); // Ajoute avec timestamp
    }

    // Check si token blacklisted (appelé dans filter)
    public boolean isTokenBlacklisted(String token) {
        if (blacklistedTokens.containsKey(token)) { // Si existe
            Long timestamp = blacklistedTokens.get(token);
            if (System.currentTimeMillis() - timestamp < 86400000) { // Si <24h
                return true; // Blacklisted
            }
            blacklistedTokens.remove(token); // Clean expired
        }
        return false;
    }

    // Change Profile : Délégué à UserService
    public User changeProfile(Long userId, User updates) {
        if (userService == null) { // <-- OPTIONNEL : Check pour debug
            throw new RuntimeException("UserService not injected!");
        }
        return userService.updateUser(userId, updates); // MAINTENANT OK
    }
}