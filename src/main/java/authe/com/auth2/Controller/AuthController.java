package authe.com.auth2.Controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity; // Pour HTTP responses
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.bind.annotation.*; // Annotations REST

import authe.com.auth2.Entity.User;
import authe.com.auth2.Service.AuthService;

@RestController // Controller REST (retourne JSON)
@RequestMapping("/api/auth") // Base URL
@CrossOrigin(origins = "*") // Permet CORS (pour frontend)
public class AuthController {

    @Autowired // Injecte service
    private AuthService authService;
    private final AuthenticationManager authenticationManager = null;

    // Sign Up POST /api/auth/signup
    @PostMapping("/signup")
    public ResponseEntity<User> signup(@RequestBody User user) { // @RequestBody : JSON → User
        User created = authService.signUp(user); // Appelle service
        return ResponseEntity.ok(created); // 200 OK + JSON user (sans pass !)
    }

    // Sign In POST /api/auth/signin
    // @PostMapping("/signin")
    // public ResponseEntity<String> signin(@RequestBody LoginRequest loginRequest)
    // { // DTO simple ci-dessous
    // String token = authService.signIn(loginRequest.getUsername(),
    // loginRequest.getPassword());
    // return ResponseEntity.ok(token); // Retourne token
    // }

    // @PostMapping("/signin")
    // public ResponseEntity<?> signIn(@RequestBody LoginRequest req) {
    // String token = authService.signIn(req.getUsername(), req.getPassword(),
    // authenticationManager);
    // return ResponseEntity.ok(Map.of("token", token));
    // }

    // MODIFIÉ : Supprime AuthenticationManager du paramètre
    
    @PostMapping("/signin")
    public ResponseEntity<?> signIn(@RequestBody LoginRequest loginRequest) { // Assume LoginRequest avec
                                                                              // username/password
        try {
            String token = authService.signIn(loginRequest.getUsername(), loginRequest.getPassword()); // <-- Pas de
                                                                                                       // manager
            return ResponseEntity.ok(Map.of("token", token));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Verify Email POST /api/auth/verify-email
    @PostMapping("/verify-email")
    public ResponseEntity<String> verifyEmail(@RequestBody VerifyRequest request) {
        authService.verifyEmail(request.getEmail(), request.getCode());
        return ResponseEntity.ok("Email verified");
    }

    // Forgot Password POST /api/auth/forgot-password
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestBody Map<String, String> request) {
        authService.forgotPassword(request.get("email"));
        return ResponseEntity.ok("Code sent");
    }

    // Reset Password POST /api/auth/reset-password
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody ResetRequest request) {
        authService.resetPassword(request.getEmail(), request.getCode(), request.getNewPassword());
        return ResponseEntity.ok("Password reset");
    }

    // Logout POST /api/auth/logout (besoin token header)
    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7); // Enlève "Bearer "
        authService.logout(token);
        return ResponseEntity.ok("Logged out");
    }
}

// DTOs simples (Data Transfer Objects) pour requests
class LoginRequest {
    private String username;
    private String password;

    // Getters/setters Lombok ou manuels
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

class VerifyRequest {
    private String email;
    private String code;

    // Getters/setters similaires...
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}

class ResetRequest {
    private String email;
    private String code;
    private String newPassword;

    // Getters/setters...
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}