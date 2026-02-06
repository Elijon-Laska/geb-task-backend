package com.geb.task_backend.controller;

import com.geb.task_backend.dto.UserRegistrationDTO;
import com.geb.task_backend.service.KeycloakService;
import jakarta.validation.Valid; // FONDAMENTALE per attivare i controlli del DTO
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * CONTROLLER: AUTENTICAZIONE & REGISTRAZIONE
 *
 * Questo è l'unico punto di ingresso "Pubblico" dell'applicazione.
 * Le API qui definite NON richiedono un Token JWT nell'header (vedi SecurityConfig).
 */
@Slf4j // Logger
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final KeycloakService keycloakService;

    public AuthController(KeycloakService keycloakService) {
        this.keycloakService = keycloakService;
    }

    /**
     * Endpoint di Registrazione Utente.
     *
     * FLOW:
     * 1. Riceve JSON (username, email, password).
     * 2. Valida il formato (@Valid). Se fallisce, Spring risponde 400 Bad Request in automatico.
     * 3. Chiama il Service per creare l'utente su Keycloak.
     * 4. Se Keycloak dà errore (es. user duplicato), catturiamo l'eccezione e rispondiamo 400.
     *
     * @param request DTO contenente i dati dell'utente.
     * @return 200 OK (Successo) o 400 Bad Request (Errore).
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody @Valid UserRegistrationDTO request) {

        log.info("Ricevuta richiesta di registrazione per username: {}", request.getUsername());

        try {
            // Deleghiamo la logica "sporca" (chiamate HTTP a Keycloak) al Service.
            keycloakService.registerUser(request.getUsername(), request.getEmail(), request.getPassword());

            log.info("Utente {} registrato con successo su Keycloak.", request.getUsername());

            return ResponseEntity.ok(Map.of(
                    "message", "Utente registrato con successo! Ora puoi richiedere il Token via Postman."
            ));

        } catch (RuntimeException e) {
            // EXCEPTION TRANSLATION:
            // Convertiamo un errore interno (Runtime) in una risposta HTTP comprensibile (400 Bad Request).
            // Esempio: "Conflict: User already exists" diventa un JSON {"error": "Conflict..."}
            log.error("Errore durante la registrazione: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}