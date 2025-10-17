package authe.com.auth2.config;

import org.springframework.boot.SpringApplication; // Starter
import org.springframework.boot.autoconfigure.SpringBootApplication; // Auto-config

@SpringBootApplication // Scan packages, auto-config (BDD, etc.)
public class AuthApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthApiApplication.class, args); // Lance app
    }
}
