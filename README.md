# 🛡️ Task Manager Backend (Secured by Keycloak)

Backend RESTful per la gestione di Task, sviluppato con **Spring Boot 4** e **Java 21**.
Il progetto implementa un'architettura **Enterprise-grade** che delega l'autenticazione a un Identity Provider esterno (**Keycloak**) e gestisce autorizzazioni granulari tramite **RBAC** (Role-Based Access Control).

---

## 🚀 Tech Stack

* **Core:** Java 21 (LTS), Spring Boot 4.0.2
* **Security:** Spring Security 6 (OAuth2 Resource Server), JWT (JSON Web Tokens)
* **Identity Provider:** Keycloak 23 (Containerizzato)
* **Database:** PostgreSQL 15 (Containerizzato)
* **Documentation:** OpenAPI 3 (Swagger UI)
* **Utils:** Lombok, Jakarta Validation, Docker Compose

---

## 🧠 Key Features & Architecture

### 1. Sicurezza Avanzata (OAuth2 / OIDC)
L'applicazione non gestisce password o sessioni (`Stateless`).
* Agisce come **Resource Server**: valida i token JWT emessi da Keycloak.
* **RBAC (Role Based Access Control):**
    * `ROLE_USER`: Può creare, leggere e modificare i propri task.
    * `ROLE_ADMIN`: Ha privilegi di cancellazione (Hard Delete).

### 2. Integrazione Programmatica con Keycloak
A differenza dei setup standard, questo backend espone un endpoint di **Registrazione Pubblica** (`/api/auth/register`).
* Il backend utilizza il **Keycloak Admin Client** per impersonare un amministratore.
* Crea l'utente sul realm `geb-test` tramite API, senza richiedere accesso alla console di Keycloak.

### 3. Automatic Audit Trail
Ogni operazione di scrittura sfrutta il token JWT per tracciare l'autore.
* Il campo `createdBy` sulle entità viene popolato automaticamente estraendo il claim `preferred_username` dal token.
* Nessun passaggio manuale di parametri utente nei Service.

### 4. Validazione & Error Handling
* Uso estensivo di **DTO** (Data Transfer Objects) con **Jakarta Validation** (`@NotBlank`, `@Email`) per fail-fast.
* Mapping automatico delle eccezioni (es. Keycloak Conflict -> 400 Bad Request).

---

## 🛠️ Prerequisiti

* **Java 21 SDK** installato.
* **Docker Desktop** (o Docker Engine + Compose) attivo.
* **Maven** (o usare il wrapper `mvnw` incluso).

---

## ⚡ Quick Start

### 1. Avviare l'infrastruttura
Il progetto include un `docker-compose.yml` che orchestra 3 servizi:
* **geb-postgres**: DB per i dati dei Task (Porta 5432).
* **geb-keycloak**: Server IAM (Porta 8081).
* **geb-keycloak-db**: DB interno per Keycloak (isolato).

Dalla root del progetto:

docker-compose up -d

### 2. Configurazione Keycloak (Una Tantum)
Attendere che Keycloak sia attivo su http://localhost:8081 (User: admin / Pass: admin). Configura il Realm (o importa un JSON se disponibile):

Crea Realm: geb-test

Crea Client: task-backend * Capability config: Client authentication = OFF (Public), Authorization = OFF, Standard Flow = ON, Direct Access Grants = ON.

Crea Ruoli Realm: role_user, role_admin.

IMPORTANTE: Vai su Realm Settings > Default Roles (o Roles > Default roles) e aggiungi role_user ai ruoli di default. Questo assicura che i nuovi utenti possano operare subito.

### 3. Avviare il Backend
Bash
mvn spring-boot:run
Il server partirà sulla porta 8080.

## 📖 API Documentation (Swagger)
Una volta avviato il backend, la documentazione interattiva è disponibile su:

👉 http://localhost:8080/swagger-ui.html

Come testare da Swagger:

Ottieni un Token JWT (vedi sezione sotto).

Clicca sul pulsante Authorize (Lucchetto) in alto a destra.

Incolla il token (formato: Bearer <tuo_token_qui> o solo il token, a seconda della config).

Ora puoi chiamare le API protette.

## 🧪 Testing Manuale (Flow Completo)
Poiché Swagger non gestisce il login OAuth2 (per semplicità), usa Postman per il flusso:

### Passo 1: Registrazione Utente (Pubblica)
POST http://localhost:8080/api/auth/register

JSON
{
  "username": "mario",
  "email": "mario@test.com",
  "password": "123"
}
### Passo 2: Login (Richiesta Token a Keycloak)
POST http://localhost:8081/realms/geb-test/protocol/openid-connect/token

Headers: Content-Type: application/x-www-form-urlencoded

Body:

* client_id: task-backend

* username: mario

* password: 123

* grant_type: password

Copia l'access_token dalla risposta.

### Passo 3: Creazione Task (Protetta)
POST http://localhost:8080/api/tasks

Auth: Bearer Token (incolla il token)

Body:

JSON
{
  "title": "Finire il progetto",
  "description": "Scrivere il README e fare commit",
  "expireDate": "2026-12-31"
}
Risultato atteso: 200 OK e campo createdBy: "mario" nel JSON.

🔒 Sicurezza & Configurazioni
Le credenziali sensibili sono attualmente nel file application.properties e docker-compose.yml per facilitare il testing locale.

In Produzione:

Sostituire keycloak.admin-password e password DB con Environment Variables.

Configurare il CORS per accettare richieste solo dal dominio del Frontend specifico.

Impostare spring.jpa.hibernate.ddl-auto=validate.

---

## 👨‍💻 Author

Developed with ☕ and code by **Elijon Laska**.

[![Portfolio](https://img.shields.io/badge/Portfolio-elijonlaska.com-blue?style=for-the-badge&logo=safari)](https://elijonlaska.com)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Elijon_Laska-0077B5?style=for-the-badge&logo=linkedin)](https://www.linkedin.com/in/elijon-laska)
[![GitHub](https://img.shields.io/badge/GitHub-Elijon_Laska-100000?style=for-the-badge&logo=github)](https://github.com/Elijon-Laska)
[![Email](https://img.shields.io/badge/Email-Contattami-D14836?style=for-the-badge&logo=gmail&logoColor=white)](mailto:laskaelijon95@gmail.com)

📞 **Mobile:** [+39 388 750 5204](tel:+393887505204)

---
*Progetto realizzato per la GEB Software Task.*

