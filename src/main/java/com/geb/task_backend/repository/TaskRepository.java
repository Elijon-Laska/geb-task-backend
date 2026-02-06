package com.geb.task_backend.repository;

import com.geb.task_backend.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * REPOSITORY LAYER
 * Interfaccia per l'accesso ai dati (DAO Pattern).
 *
 * NOTA: Questa interfaccia appare vuota, ma eredita da JpaRepository una suite completa
 * di metodi per interagire con il database senza scrivere una sola riga di SQL.
 *
 * Metodi ereditati automaticamente:
 * - save(Task t): Crea o Aggiorna (INSERT/UPDATE)
 * - findById(Long id): Cerca per chiave primaria (SELECT ... WHERE id=?)
 * - findAll(): Recupera tutto (SELECT * FROM tasks)
 * - deleteById(Long id): Elimina (DELETE FROM tasks WHERE...)
 *
 * Spring crea l'implementazione concreta di questa interfaccia a Runtime (Magic Proxy).
 */
@Repository // Abilita la traduzione automatica delle eccezioni SQL (es. vincoli violati) in eccezioni Spring.
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Qui potremo definire query custom in futuro, semplicemente dichiarando la firma del metodo.
    // Esempio: List<Task> findByCompletedTrue(); -> Spring genererà la query SQL da solo.

}