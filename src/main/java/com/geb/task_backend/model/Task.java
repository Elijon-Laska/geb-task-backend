package com.geb.task_backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * ENTITY CLASS: Task
 * Rappresenta la tabella 'tasks' nel database PostgreSQL.
 *
 * Ogni istanza di questa classe corrisponde a una riga nella tabella.
 * Hibernate (JPA) si occupa di tradurre automaticamente le proprietà in colonne SQL.
 */
@Data // LOMBOK: Genera automaticamente Getter, Setter, toString, equals e hashCode.
@Entity // JPA: Indica che questa classe deve essere mappata su una tabella del DB.
@AllArgsConstructor // LOMBOK: Genera un costruttore con tutti i parametri (utile per i test).
@NoArgsConstructor // LOMBOK: Genera costruttore vuoto. OBBLIGATORIO per Hibernate (lo usa per creare l'oggetto leggendo dal DB).
@Table(name = "tasks") // JPA: Specifichiamo il nome della tabella (plurale è best practice).
public class Task {

    // --- CHIAVE PRIMARIA ---
    @Id // Indica che questo campo è la Primary Key (PK).
    // GenerationType.SEQUENCE è molto performante su PostgreSQL.
    // Delega al DB la creazione dell'ID univoco.
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    // --- CAMPI DATI ---

    // @NotBlank: Validazione Java (blocca null e stringhe vuote "" o " ").
    // @Column: Configurazione DB (nullable=false crea un vincolo NOT NULL sulla colonna).
    @NotBlank(message = "Il titolo è obbligatorio")
    @Column(nullable = false, length = 50)
    private String title;

    @Column(length = 500)
    private String description;

    // Audit: Chi ha creato il task? (Salvato automaticamente dal Controller via Token JWT)
    @Column(name = "created_by", length = 50)
    private String createdBy;

    // --- GESTIONE DATE ---

    // updatable = false: Una volta settata (alla creazione), Hibernate ignorerà qualsiasi tentativo di cambiarla.
    // Fondamentale per l'integrità storica dei dati.
    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDate createdDate;

    @Column(name = "expire_date")
    private LocalDate expireDate;

    // --- STATO ---

    // Impostiamo un default Java a 'false' per sicurezza.
    // nullable = false obbliga il DB ad avere sempre un valore (true/false), mai NULL.
    @Column(nullable = false)
    private boolean completed = false;

    // --- COSTRUTTORI CUSTOM ---

    /**
     * Costruttore manuale "di comodo".
     * Utile quando creiamo un task nel codice (es. nel Controller o nei Test)
     * e vogliamo passare solo i dati essenziali, lasciando ID e Data Creazione a null (gestiti dopo).
     */
    public Task(String title, String description, LocalDate expireDate) {
        this.title = title;
        this.description = description;
        this.expireDate = expireDate;
    }

    // --- LIFECYCLE HOOKS ---

    /**
     * @PrePersist viene eseguito automaticamente da Hibernate un istante PRIMA
     * di eseguire la INSERT nel database.
     * È il posto perfetto per settare timestamp e valori di default.
     */
    @PrePersist
    protected void onCreate() {
        // Garantisce che la data di creazione sia quella del server al momento del salvataggio.
        this.createdDate = LocalDate.now();

        // Nota: completed è boolean primitivo, quindi è false di default,
        // ma esplicitarlo qui non fa male per chiarezza logica.
        if (!this.completed) {
            this.completed = false;
        }
    }
}