package com.geb.task_backend.service;

import jakarta.ws.rs.core.Response; // Importante: usare Jakarta, non Javax (per Spring Boot 3)
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * SERVICE: KEYCLOAK INTEGRATION
 * Gestisce la comunicazione "Backend-to-Backend" con il server Keycloak.
 *
 * Questo servizio agisce come un "Admin Proxy":
 * 1. Si logga su Keycloak con le credenziali di Amministratore.
 * 2. Esegue operazioni privilegiate (es. Creare un Utente) che un utente anonimo non potrebbe fare.
 */
@Service
public class KeycloakService {

    // Injection dei parametri dal file application.properties
    @Value("${keycloak.server-url}")
    private String serverUrl;

    @Value("${keycloak.realm}")
    private String realm; // Il realm target (es. 'geb-test') dove vivrà l'utente.

    @Value("${keycloak.admin-username}")
    private String username;

    @Value("${keycloak.admin-password}")
    private String password;

    /**
     * Crea un nuovo utente su Keycloak.
     *
     * @param username Nome utente univoco.
     * @param email Email dell'utente.
     * @param password Password in chiaro (verrà hashata da Keycloak).
     * @throws RuntimeException se la creazione fallisce (es. username già esistente).
     */
    public void registerUser(String username, String email, String password) {

        // -------------------------------------------------------------------------
        // FASE 1: AUTHENTICATION (Admin Login)
        // -------------------------------------------------------------------------
        // Costruiamo il client per parlare con le API di Keycloak.
        // NOTA: Ci logghiamo sempre sul realm "master" perché è lì che vive l'utente "admin".
        // Anche se vogliamo creare l'utente su "geb-test", i permessi li ha l'admin del master.
        Keycloak keycloak = KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm("master")
                .grantType("password")
                .clientId("admin-cli")  // Client CLI nativo di Keycloak (non richiede client_secret)
                .username(this.username)
                .password(this.password)
                .build();

        // -------------------------------------------------------------------------
        // FASE 2: PREPARAZIONE DATI
        // -------------------------------------------------------------------------

        // Configurazione dati anagrafici
        UserRepresentation user = new UserRepresentation();
        user.setEnabled(true); // Importante: se false, l'utente viene creato ma non può loggarsi
        user.setUsername(username);
        user.setEmail(email);
        user.setEmailVerified(true); // Bypassiamo la verifica email per semplicità in questo test

        // Configurazione Password
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(password);
        credential.setTemporary(false); // False = Password definitiva (non deve cambiarla al primo accesso)

        user.setCredentials(Collections.singletonList(credential));

        // -------------------------------------------------------------------------
        // FASE 3: ESECUZIONE RICHIESTA (Con gestione risorse)
        // -------------------------------------------------------------------------

        // KEY CONCEPT: Try-with-resources
        // L'oggetto 'Response' di JAX-RS mantiene aperta una connessione di rete sottostante.
        // Se non lo chiudiamo, dopo ~50 registrazioni l'applicazione si bloccherebbe per "Connection Leak".
        // Il blocco try() assicura che response.close() venga chiamato automaticamente alla fine.
        try (Response response = keycloak.realm(realm).users().create(user)) {

            // Verifichiamo lo status HTTP.
            // 201 = Created (Successo)
            // 409 = Conflict (Utente già esistente)
            if (response.getStatus() != 201) {

                // Tentiamo di leggere il messaggio di errore che Keycloak ci ha mandato nel body JSON
                String errorBody = "";
                if (response.hasEntity()) {
                    errorBody = response.readEntity(String.class);
                }

                // Lanciamo un errore che interrompe il flusso.
                // Questo errore risalirà fino al Controller, che risponderà 400 al client.
                throw new RuntimeException("Errore creazione utente su Keycloak. Status: " + response.getStatus() + " Error: " + errorBody);
            }

            // Se siamo qui, l'utente è stato creato.
            // Grazie alla configurazione "Default Roles" su Keycloak, ha già ricevuto il ruolo "role_user".

        } catch (Exception e) {
            // Rilanciamo l'errore per trasparenza
            throw new RuntimeException("Errore durante la registrazione: " + e.getMessage());
        }
    }
}