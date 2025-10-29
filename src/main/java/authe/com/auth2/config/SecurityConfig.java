// package authe.com.auth2.config;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.context.annotation.Bean; // Pour @Bean
// import org.springframework.context.annotation.Configuration; // Config class
// import org.springframework.security.authentication.AuthenticationManager; // Manager
// import org.springframework.security.authentication.AuthenticationProvider; // Provider
// import org.springframework.security.authentication.dao.DaoAuthenticationProvider; // DAO provider
// import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration; // Config
// import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity; // Pour @PreAuthorize
// import org.springframework.security.config.annotation.web.builders.HttpSecurity; // Http config
// import org.springframework.security.config.http.SessionCreationPolicy; // Stateless
// import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // Encoder
// import org.springframework.security.web.SecurityFilterChain; // Filter chain
// import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter; // Filter JWT

// import authe.com.auth2.Service.AuthService;
// import authe.com.auth2.Service.UserService;
// import authe.com.auth2.Utils.JwtUtils;

// @Configuration // Classe de config Spring
// @EnableMethodSecurity // Active @PreAuthorize
// public class SecurityConfig {

//     @Autowired
//     private UserService userService; // Pour loadUserByUsername

//     @Autowired
//     private JwtUtils jwtUtils; // Pour validation

//     @Autowired
//     private AuthService authService; // Pour blacklist (ajoute JwtAuthenticationFilter ci-dessous)

//     // Bean pour encoder (utilisé par provider)
//     @Bean
//     public BCryptPasswordEncoder passwordEncoder() {
//         return new BCryptPasswordEncoder(); // Même que dans Utils
//     }

//     // Provider : Utilise UserService pour auth
//     @Bean
//     public AuthenticationProvider authenticationProvider() {
//         DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
//         authProvider.setUserDetailsService(userService); // Set service
//         authProvider.setPasswordEncoder(passwordEncoder()); // Set encoder
//         return authProvider;
//     }

//     // Manager : Gère l'auth
//     @Bean
//     public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
//         return config.getAuthenticationManager(); // Retourne manager
//     }

//     // Filter Chain : Config HTTP Security
//     @Bean
//     public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//         http.csrf(csrf -> csrf.disable()) // Désactive CSRF (API REST)
//                 .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // Pas de
//                                                                                                               // session
//                                                                                                               // (JWT)
//                 .authorizeHttpRequests(auth -> auth
//                         .requestMatchers("/api/auth/**").permitAll() // Public : auth endpoints
//                         .anyRequest().authenticated() // Tout le reste : auth requise
//                 )
//                 .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class); // Ajoute JWT
//                                                                                                          // filter avant
//                                                                                                          // basic auth
//         return http.build(); // Build chain
//     }

//     // JWT Filter (custom)
//     @Bean
//     public JwtAuthenticationFilter jwtAuthenticationFilter() {
//         return new JwtAuthenticationFilter(jwtUtils, authService); // Crée filter
//     }
// }
















// package authe.com.auth2.config;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.context.annotation.Bean; // Pour @Bean
// import org.springframework.context.annotation.Configuration; // Config class
// import org.springframework.security.authentication.AuthenticationManager; // Manager
// import org.springframework.security.authentication.AuthenticationProvider; // Provider
// import org.springframework.security.authentication.dao.DaoAuthenticationProvider; // DAO provider
// import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration; // Config
// import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity; // Pour @PreAuthorize
// import org.springframework.security.config.annotation.web.builders.HttpSecurity; // Http config
// import org.springframework.security.config.http.SessionCreationPolicy; // Stateless
// import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // Encoder
// import org.springframework.security.web.SecurityFilterChain; // Filter chain
// import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter; // Filter JWT

// import authe.com.auth2.Service.AuthService;
// import authe.com.auth2.Service.UserService;
// import authe.com.auth2.Utils.JwtUtils;

// @Configuration // Classe de config Spring
// @EnableMethodSecurity // Active @PreAuthorize
// public class SecurityConfig {

//     @Autowired
//     private UserService userService; // Pour loadUserByUsername

//     @Autowired
//     private JwtUtils jwtUtils; // Pour validation

//     @Autowired
//     private AuthService authService; // Pour blacklist (ajoute JwtAuthenticationFilter ci-dessous)

//     // Bean pour encoder (utilisé par provider)
//     @Bean
//     public BCryptPasswordEncoder passwordEncoder() {
//         return new BCryptPasswordEncoder(); // Même que dans Utils
//     }

//     // Provider : Utilise UserService pour auth
//     @Bean
//     public AuthenticationProvider authenticationProvider() {
//         DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
//         authProvider.setUserDetailsService(userService); // Set service
//         authProvider.setPasswordEncoder(passwordEncoder()); // Set encoder
//         return authProvider;
//     }

//     // Manager : Gère l'auth
//     @Bean
//     public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
//         return config.getAuthenticationManager(); // Retourne manager
//     }

//     // Filter Chain : Config HTTP Security
//     @Bean
//     public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//         http.csrf(csrf -> csrf.disable()) // Désactive CSRF (API REST)
//                 .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // Pas de session (JWT)
//                 .authorizeHttpRequests(auth -> auth
//                         .requestMatchers("/api/auth/**").permitAll() // Public : auth endpoints
//                         .anyRequest().authenticated() // Tout le reste : auth requise
//                 )
//                 .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class); // Ajoute JWT filter avant basic auth
//         return http.build(); // Build chain
//     }

//     // JWT Filter (custom) - CORRIGÉ : Passe maintenant 3 params (ajout de userService)
//     @Bean
//     public JwtAuthenticationFilter jwtAuthenticationFilter() {
//         return new JwtAuthenticationFilter(jwtUtils, authService, userService); // <-- FIX : Ajoute userService (implémente UserDetailsService)
//     }
// }






















package authe.com.auth2.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import authe.com.auth2.Service.UserService;
import authe.com.auth2.Utils.JwtUtils;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    // SUPPRIME : @Autowired private AuthService authService;

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    // MODIFIÉ : Crée le filter sans AuthService
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(jwtUtils, userService); // <-- SUPPRIME authService
    }
}