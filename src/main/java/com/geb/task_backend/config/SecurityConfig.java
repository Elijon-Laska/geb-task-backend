package com.geb.task_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * CONFIGURAZIONE DI SICUREZZA (Il Firewall dell'Applicazione)
 *
 * Questa classe definisce CHI può accedere e COME.
 * Utilizza il pattern "Security Filter Chain": ogni richiesta HTTP deve attraversare
 * una serie di controlli prima di arrivare al Controller.
 */
@Configuration
@EnableWebSecurity // Attiva la sicurezza web standard di Spring.
@EnableMethodSecurity // CRUCIALE: Ci permette di usare @PreAuthorize("hasRole(...)") direttamente nei Controller.
public class SecurityConfig {

    /**
     * Definisce la catena di filtri di sicurezza.
     * È qui che configuriamo le regole HTTP, CORS, CSRF e OAuth2.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 1. CORS (Cross-Origin Resource Sharing)
                // Essenziale se il Frontend gira su una porta diversa (es. 4200 o 3000).
                // Senza questo, il browser blocca le chiamate AJAX.
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // 2. CSRF (Cross-Site Request Forgery)
                // Disabilitato (disable) perché stiamo costruendo un'API REST Stateless che usa Token JWT.
                // Il CSRF serve solo se si usano sessioni basate sui Cookie (applicazioni MVC classiche).
                .csrf(csrf -> csrf.disable())

                // 3. STATELESS SESSION
                // Diciamo a Spring Security di NON creare mai una HttpSession.
                // Ogni richiesta deve contenere il Token. Il server non ha "memoria" dell'utente.
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 4. REGOLE DI ACCESSO URL (Whitelist)
                .authorizeHttpRequests(auth -> auth
                        // Documentazione Swagger: Accesso libero per permettere ai dev di leggere le API.
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                        // Registrazione Utenti: Deve essere pubblica, altrimenti nessuno può iscriversi.
                        .requestMatchers("/api/auth/**").permitAll()

                        // Tutto il resto: RICHIEDE AUTENTICAZIONE.
                        // "Se non sei nella lista sopra, devi avere un Token valido".
                        .anyRequest().authenticated()
                )

                // 5. OAUTH2 RESOURCE SERVER
                // Configura l'app per validare i token JWT emessi da Keycloak.
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                );

        return http.build();
    }

    /**
     * Configurazione CORS Permissiva (Per Sviluppo).
     * Permette a qualsiasi origine (*) di chiamare le nostre API.
     * In produzione, sostituire "*" con il dominio specifico del frontend (es. "https://myapp.com").
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("*")); // Permetti tutto (per ora)
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * BRIDGE KEYCLOAK -> SPRING SECURITY
     * I token di Keycloak hanno i ruoli nascosti in un JSON annidato (realm_access.roles).
     * Spring Security si aspetta i ruoli piatti (ROLE_ADMIN).
     * * Questo metodo installa il nostro "KeycloakRoleConverter" (che vedremo dopo)
     * per fare questa traduzione automatica.
     */
    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRoleConverter());
        return converter;
    }
}