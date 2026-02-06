package com.geb.task_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO (Data Transfer Object) - Modello per i dati in ingresso.
 *
 * CONCEPT: Perché non usiamo direttamente l'Entity o passiamo parametri sfusi?
 * 1. Disaccoppiamento: Il Frontend non deve conoscere la struttura interna del nostro DB o di Keycloak.
 * 2. Validazione: Possiamo applicare regole rigide sui dati PRIMA che tocchino la logica di business.
 * 3. Sicurezza: Evitiamo l'Over-posting (es. impediamo che qualcuno ci invii un campo "isAdmin=true" nel JSON).
 */
@Data // LOMBOK: Genera automaticamente Getter, Setter, toString, equals, hashCode.
public class UserRegistrationDTO {

    // @NotBlank: Assicura che non sia null e non sia una stringa vuota o solo spazi.
    @NotBlank(message = "Lo username è obbligatorio")
    private String username;

    // @Email: Verifica che la stringa abbia il formato "x@y.z" usando una Regex standard.
    @NotBlank(message = "L'email è obbligatoria")
    @Email(message = "Formato email non valido")
    private String email;

    // @Size: Impone una lunghezza minima per sicurezza.
    @NotBlank(message = "La password è obbligatoria")
    @Size(min = 3, message = "La password deve avere almeno 3 caratteri")
    private String password;
}