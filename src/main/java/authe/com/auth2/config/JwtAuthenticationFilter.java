// package authe.com.auth2.config;

// import jakarta.servlet.FilterChain; // Imports Servlet
// import jakarta.servlet.ServletException;
// import jakarta.servlet.http.HttpServletRequest;
// import jakarta.servlet.http.HttpServletResponse;
// import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; // Token
// import org.springframework.security.core.context.SecurityContextHolder; // Context
// import org.springframework.security.core.userdetails.UserDetails; // UserDetails
// import org.springframework.security.core.userdetails.UserDetailsService; // Service
// import org.springframework.security.web.authentication.WebAuthenticationDetailsSource; // Details
// import org.springframework.stereotype.Component;
// import org.springframework.web.filter.OncePerRequestFilter; // Filter une fois par request

// import authe.com.auth2.Service.AuthService;
// import authe.com.auth2.Utils.JwtUtils;

// import java.io.IOException; // IO

// @Component
// public class JwtAuthenticationFilter extends OncePerRequestFilter { // Exécuté une fois par request

//     private final JwtUtils jwtUtils; // Utils JWT
//     private final AuthService authService; // Pour blacklist
//     private final UserDetailsService userDetailsService; // Pour load user

//     public JwtAuthenticationFilter(JwtUtils jwtUtils, AuthService authService, UserDetailsService userDetailsService) {
//         this.jwtUtils = jwtUtils;
//         this.authService = authService;
//         this.userDetailsService = userDetailsService;
//     }

//     @Override
//     protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
//             throws ServletException, IOException {
//         String authHeader = request.getHeader("Authorization"); // Lit header
//         String token = null;
//         String username = null;

//         if (authHeader != null && authHeader.startsWith("Bearer ")) { // Si Bearer token
//             token = authHeader.substring(7); // Enlève "Bearer "
//             username = jwtUtils.extractUsername(token); // Extrait username
//         }

//         if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) { // Si pas encore auth
//             UserDetails userDetails = userDetailsService.loadUserByUsername(username); // Charge user
//             if (jwtUtils.isTokenValid(token, userDetails) && !authService.isTokenBlacklisted(token)) { // Valide token
//                                                                                                        // et pas
//                                                                                                        // blacklisted
//                 UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
//                         userDetails, null, userDetails.getAuthorities()); // Crée auth token
//                 authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request)); // Ajoute details
//                                                                                                   // request
//                 SecurityContextHolder.getContext().setAuthentication(authToken); // Set dans context (dispo partout)
//             }
//         }
//         filterChain.doFilter(request, response); // Continue chain filters
//     }
// }































// package authe.com.auth2.config;

// import jakarta.servlet.FilterChain; // Imports Servlet
// import jakarta.servlet.ServletException;
// import jakarta.servlet.http.HttpServletRequest;
// import jakarta.servlet.http.HttpServletResponse;
// import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; // Token
// import org.springframework.security.core.context.SecurityContextHolder; // Context
// import org.springframework.security.core.userdetails.UserDetails; // UserDetails
// import org.springframework.security.core.userdetails.UserDetailsService; // Service
// import org.springframework.security.web.authentication.WebAuthenticationDetailsSource; // Details
// // <-- SUPPRIMÉ : @Component (plus besoin, car créé via @Bean dans SecurityConfig)
// import org.springframework.web.filter.OncePerRequestFilter; // Filter une fois par request

// import authe.com.auth2.Service.AuthService;
// import authe.com.auth2.Utils.JwtUtils;

// import java.io.IOException; // IO

// // <-- SUPPRIMÉ : @Component en haut de la classe
// public class JwtAuthenticationFilter extends OncePerRequestFilter { // Exécuté une fois par request

//     private final JwtUtils jwtUtils; // Utils JWT
//     private final AuthService authService; // Pour blacklist
//     private final UserDetailsService userDetailsService; // Pour load user

//     public JwtAuthenticationFilter(JwtUtils jwtUtils, AuthService authService, UserDetailsService userDetailsService) {
//         this.jwtUtils = jwtUtils;
//         this.authService = authService;
//         this.userDetailsService = userDetailsService;
//     }

//     @Override
//     protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
//             throws ServletException, IOException {
//         String authHeader = request.getHeader("Authorization"); // Lit header
//         String token = null;
//         String username = null;

//         if (authHeader != null && authHeader.startsWith("Bearer ")) { // Si Bearer token
//             token = authHeader.substring(7); // Enlève "Bearer "
//             username = jwtUtils.extractUsername(token); // Extrait username
//         }

//         if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) { // Si pas encore auth
//             UserDetails userDetails = userDetailsService.loadUserByUsername(username); // Charge user
//             if (jwtUtils.isTokenValid(token, userDetails) && !authService.isTokenBlacklisted(token)) { // Valide token et pas blacklisted
//                 UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
//                         userDetails, null, userDetails.getAuthorities()); // Crée auth token
//                 authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request)); // Ajoute details request
//                 SecurityContextHolder.getContext().setAuthentication(authToken); // Set dans context (dispo partout)
//             }
//         }
//         filterChain.doFilter(request, response); // Continue chain filters
//     }
// }























package authe.com.auth2.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import authe.com.auth2.Utils.JwtUtils;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final UserDetailsService userDetailsService;
    // SUPPRIME : private final AuthService authService;

    // MODIFIÉ : Constructeur sans AuthService
    public JwtAuthenticationFilter(JwtUtils jwtUtils, UserDetailsService userDetailsService) {
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            username = jwtUtils.extractUsername(token);
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            
            // MODIFIÉ : Supprime le check de blacklist temporairement
            if (jwtUtils.isTokenValid(token, userDetails)) {
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        filterChain.doFilter(request, response);
    }
}