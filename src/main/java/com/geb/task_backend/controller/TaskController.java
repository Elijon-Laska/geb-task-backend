package com.geb.task_backend.controller;

import com.geb.task_backend.model.Task;
import com.geb.task_backend.repository.TaskRepository;
import jakarta.validation.Valid; // NECESSARIO per attivare le annotazioni @NotBlank dell'Entity
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CONTROLLER REST: TASK MANAGEMENT
 *
 * Questa classe funge da "Traffic Controller" per le risorse /api/tasks.
 *
 * CARATTERISTICHE PRINCIPALI:
 * 1. Security First: Ogni metodo è protetto da regole RBAC (Role Based Access Control).
 * 2. Stateless: Non mantiene sessioni, si affida interamente al Token JWT.
 * 3. Audit Trail: Registra automaticamente chi crea il dato estraendo l'identità dal token.
 */
@Slf4j // LOMBOK: Inietta automaticamente un oggetto "log" per il logging professionale.
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskRepository taskRepository;

    public TaskController(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    // --------------------------------------------------------------------------------
    // PUBLIC READ OPERATIONS (Authenticated Users)
    // --------------------------------------------------------------------------------

    /**
     * Recupera la lista di tutti i task.
     *
     * @return List<Task> - JSON Array.
     * @throws 401 Unauthorized se il token manca o è scaduto (Gestito da Spring Security).
     */
    @GetMapping
    public List<Task> getAllTasks() {
        log.info("Richiesta lista completa task");
        return taskRepository.findAll();
    }

    /**
     * Cerca un task per ID.
     *
     * @param id ID del task (Long).
     * @return 200 OK (Task) oppure 404 Not Found.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id) {
        return taskRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // --------------------------------------------------------------------------------
    // WRITE OPERATIONS (User & Admin)
    // --------------------------------------------------------------------------------

    /**
     * Crea un nuovo task.
     *
     * SECURITY: Accessibile a ROLE_USER e ROLE_ADMIN.
     * VALIDATION: L'annotazione @Valid attiva i controlli definiti nell'Entity (@NotBlank, ecc).
     * AUDIT: Il parametro @AuthenticationPrincipal inietta il token decodificato per estrarre lo username.
     *
     * @param task Oggetto JSON deserializzato.
     * @param principal Il Token JWT dell'utente loggato.
     * @return 200 OK con il task salvato (incluso ID generato e data creazione).
     */
    @PostMapping
    @PreAuthorize("hasAnyAuthority('role_user', 'role_admin')")
    public Task createTask(@RequestBody @Valid Task task, @AuthenticationPrincipal Jwt principal) {
        // 1. Estrazione Identity (O(1) - Nessuna chiamata al DB)
        String username = principal.getClaimAsString("preferred_username");

        log.info("Creazione nuovo task da parte dell'utente: {}", username);

        // 2. Arricchimento dati (Audit)
        task.setCreatedBy(username);

        // 3. Persistenza
        // Se il DB fallisce, Spring lancia DataAccessException -> 500 Internal Server Error (Corretto).
        return taskRepository.save(task);
    }

    /**
     * Modifica un task esistente.
     *
     * @param id ID del task da url.
     * @param taskDetails Nuovi dati (Body).
     * @return 200 OK (Aggiornato) o 404 (Non trovato).
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('role_user', 'role_admin')")
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @RequestBody @Valid Task taskDetails) {
        return taskRepository.findById(id)
                .map(existingTask -> {
                    // Aggiornamento selettivo
                    existingTask.setTitle(taskDetails.getTitle());
                    existingTask.setDescription(taskDetails.getDescription());
                    existingTask.setExpireDate(taskDetails.getExpireDate());
                    existingTask.setCompleted(taskDetails.isCompleted());

                    log.info("Task {} aggiornato", id);
                    return ResponseEntity.ok(taskRepository.save(existingTask));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // --------------------------------------------------------------------------------
    // ADMIN OPERATIONS
    // --------------------------------------------------------------------------------

    /**
     * Cancellazione Task (Hard Delete).
     *
     * SECURITY: Solo ROLE_ADMIN può chiamare questo endpoint.
     * Se un ROLE_USER ci prova, Spring Security blocca tutto PRIMA di entrare nel metodo
     * e restituisce 403 Forbidden.
     *
     * @param id ID del task.
     * @return 204 No Content (Successo) o 404 Not Found.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('role_admin')")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        if (taskRepository.existsById(id)) {
            taskRepository.deleteById(id);
            log.warn("Task {} eliminato definitivamente da un Admin", id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}