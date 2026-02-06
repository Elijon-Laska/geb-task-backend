package com.geb.task_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * PUNTO DI INGRESSO (Entry Point) dell'applicazione.
 * * Questa è la classe che contiene il metodo main(), esattamente come in ogni programma Java standard.
 * È responsabile di avviare l'intero ecosistema Spring Boot.
 */
@SpringBootApplication
// L'annotazione @SpringBootApplication è una "meta-annotazione" che ne raggruppa tre fondamentali:
// 1. @Configuration: Indica che questa classe può definire bean o configurazioni.
// 2. @EnableAutoConfiguration: Dice a Spring di configurarsi in base alle dipendenze nel pom.xml
//    (es. "Ho visto che hai il driver Postgres? Allora configuro il DataSource in automatico").
// 3. @ComponentScan: Dice a Spring di cercare altri componenti (@Controller, @Service, @Repository)
//    nel package corrente (com.geb.task_backend) e in tutti i suoi sotto-package.
public class TaskBackendApplication {

	public static void main(String[] args) {
		// Questa singola riga fa partire tutto:
		// 1. Crea l'ApplicationContext (il "cervello" di Spring).
		// 2. Esegue la scansione delle classi e crea i Bean.
		// 3. Avvia il server web integrato (Tomcat) sulla porta 8080.
		SpringApplication.run(TaskBackendApplication.class, args);
	}

}