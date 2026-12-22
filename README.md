# Gestionale HR | Full Stack Web Application

## Panoramica

Applicazione web full stack per la gestione del personale aziendale, progettata per centralizzare anagrafiche dei dipendenti, presenze, timbrature, richieste di ferie e autorizzazioni degli utenti.

Il progetto è presentato come parte di un portfolio professionale da **Full Stack Developer** e dimostra l'integrazione tra un frontend Angular, un backend REST sviluppato in Java con Spring Boot e un database relazionale MySQL.

## Funzionalità

| Modulo | Funzionalità |
| --- | --- |
| Autenticazione | Login, registrazione, autenticazione JWT e cambio password |
| Dashboard | Interfaccia di accesso alle funzionalità del gestionale |
| Dipendenti | Consultazione, modifica, gestione dello stato degli account e dei ruoli |
| Presenze | Timbrature, riepilogo di presenti e assenti, calcolo delle ore lavorate per giorno e periodo |
| Ferie | Inserimento e consultazione delle richieste, approvazione o rifiuto, gestione dei giorni residui |
| Profilo | Consultazione dei dati personali e lavorativi, gestione della foto profilo |
| Ruoli e permessi | Modello di autorizzazione con ruoli ADMIN, MANAGER ed EMPLOYEE e API amministrative |

Le funzionalità comprendono sia le interfacce frontend sia le operazioni esposte dal backend; non tutte le API amministrative dispongono necessariamente di una schermata dedicata.

## Stack tecnologico

| Livello | Tecnologie |
| --- | --- |
| Backend | Java 21, Spring Boot 4.1.3, Spring MVC, Spring Data JPA, Hibernate |
| Frontend | Angular 22, TypeScript 6, RxJS, HTML, CSS, Bootstrap 5 |
| Database | MySQL, MySQL Connector/J |
| Sicurezza | Spring Security, JWT (JJWT), BCrypt |
| API | REST, JSON, Swagger UI / OpenAPI |
| Build e test | Maven Wrapper, npm, Angular CLI, Vitest, infrastruttura di test Spring Boot |
| Supporto allo sviluppo | Lombok, Prettier |

Le versioni riportate corrispondono alle dipendenze dichiarate nei file di configurazione del progetto.

## Architettura

L'applicazione adotta un'architettura client-server con separazione delle responsabilità tra presentazione, logica applicativa e persistenza dei dati.

```mermaid
flowchart TD
    A["Frontend Angular"] <-->|"HTTP / REST / JSON / JWT"| B["Spring Security"]
    B --> C["REST Controller"]
    C --> D["Service"]
    D --> E["Repository / Spring Data JPA"]
    E --> F[("MySQL")]
```

### Backend

- **Controller:** esposizione degli endpoint REST.
- **Service:** logica di business e gestione delle operazioni applicative.
- **Repository:** accesso ai dati tramite Spring Data JPA.
- **Model:** entità e relazioni del dominio aziendale.
- **DTO e Mapper:** separazione tra rappresentazione dei dati nelle API e modello persistente.
- **Security:** generazione e validazione dei token JWT, caricamento delle autorizzazioni.
- **Eccezioni:** gestione centralizzata degli errori.

### Frontend

- Componenti organizzati per funzionalità.
- Servizi Angular per la comunicazione con il backend.
- Routing e route guard per l'accesso alle pagine protette.
- Interceptor HTTP per autenticazione e gestione degli errori.
- Componenti condivisi e riutilizzabili: tabelle, form, card, dialog, ricerca e notifiche toast.
- Modelli TypeScript per lo scambio di dati con le API.

## Modello dei dati

Il dominio applicativo comprende le seguenti entità principali:

- `Utente` e `DettagliUtente`: account e informazioni lavorative.
- `Ruolo` e `Permesso`: organizzazione delle autorizzazioni.
- `Timbratura`: registrazione delle presenze.
- `RichiestaFerie`: gestione delle richieste e del relativo stato.

## Sicurezza e autorizzazioni

L'autenticazione utilizza token JWT e sessioni stateless. Le password vengono memorizzate mediante hashing BCrypt. Spring Security applica controlli di accesso a livello di endpoint e, dove configurato, di metodo tramite `@PreAuthorize`.

Il modello prevede tre ruoli iniziali:

| Ruolo | Responsabilità previste |
| --- | --- |
| ADMIN | Amministrazione di utenti, ruoli e permessi |
| MANAGER | Gestione operativa di dipendenti, presenze e ferie |
| EMPLOYEE | Consultazione delle proprie informazioni e operazioni relative a presenze e ferie |

La granularità dei controlli di autorizzazione è ancora da consolidare. Il progetto è destinato a dimostrazioni locali e non è pronto per un utilizzo in produzione.

## Struttura della repository

```text
gestionale-portfolio/
├── backend/
│   ├── src/main/java/inbisStage/gestionale/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── DTO/
│   │   ├── eccezioni/
│   │   ├── Mapper/
│   │   ├── model/
│   │   ├── repository/
│   │   ├── security/
│   │   └── service/
│   ├── src/main/resources/
│   ├── src/test/
│   └── pom.xml
├── frontend/
│   ├── src/app/
│   │   ├── dashboard/
│   │   ├── dipendenti/
│   │   ├── ferie-component/
│   │   ├── presenze/
│   │   ├── profilo/
│   │   ├── interceptors/
│   │   ├── models/
│   │   ├── service/
│   │   └── shared/
│   ├── angular.json
│   └── package.json
└── README.md
```

## Installazione e avvio locale

### Prerequisiti

- JDK 21
- MySQL Server
- Node.js compatibile con Angular 22
- npm (il progetto dichiara npm 11.20.0)

Il Maven Wrapper è incluso nella repository.

### 1. Database

Creare un database MySQL dedicato allo sviluppo:

```sql
CREATE DATABASE IF NOT EXISTS gestionale
CHARACTER SET utf8mb4;
```

Predisporre un utente MySQL con i privilegi necessari sul database. Configurare inoltre le variabili d'ambiente necessarie per la connessione al database e la firma dei token JWT:

| Variabile | Valore |
| --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/gestionale` (default) |
| `DB_USERNAME` | Nome utente MySQL |
| `DB_PASSWORD` | Password MySQL |
| `JWT_SECRET` | Chiave segreta per la firma dei token JWT |

Hibernate è configurato con `ddl-auto=update` per la creazione e l'aggiornamento dello schema durante lo sviluppo.

### 2. Backend

Dalla radice della repository, su Linux/macOS:

```bash
cd backend
export DB_USERNAME="utente_mysql"
export DB_PASSWORD="password_mysql"
export JWT_SECRET="inserisci-una-chiave-segreta-generata-localmente"
./mvnw spring-boot:run
```

Su Windows PowerShell:

```powershell
cd backend
$env:DB_USERNAME = "utente_mysql"
$env:DB_PASSWORD = "password_mysql"
$env:JWT_SECRET = "inserisci-una-chiave-segreta-generata-localmente"
.\mvnw.cmd spring-boot:run
```

Il backend è previsto all'indirizzo `http://localhost:8080`.

### 3. Frontend

In un secondo terminale, dalla radice della repository:

```bash
cd frontend
npm ci
npm start
```

Aprire [http://localhost:4200](http://localhost:4200).

L'indirizzo del backend è configurato in `frontend/src/app/api-config.ts`.

### 4. Dati dimostrativi

La classe `DataInitializer` gestisce l’inizializzazione dei dati applicativi. 
## API REST

Alcuni endpoint rappresentativi:

| Metodo | Endpoint | Descrizione |
| --- | --- | --- |
| POST | `/api/auth/login` | Autenticazione |
| POST | `/api/auth/registrazione` | Registrazione |
| GET | `/api/auth/me` | Informazioni sull'utente autenticato |
| GET | `/api/utenti/list` | Elenco utenti |
| POST | `/api/timbratura/timbra` | Registrazione timbratura |
| GET | `/api/timbratura/riepilogoPresenze` | Riepilogo presenze |
| POST | `/api/ferie/richiestaFerie` | Inserimento richiesta ferie |
| PATCH | `/api/ferie/modificaStato` | Aggiornamento stato richiesta |
| GET | `/api/ruolo/list` | Elenco ruoli |
| GET | `/api/permessi/list` | Elenco permessi |

Documentazione interattiva prevista tramite [Swagger UI](http://localhost:8080/swagger-ui/index.html) e specifica [OpenAPI](http://localhost:8080/v3/api-docs), a backend avviato.

## Build e test

Backend (dalla cartella `backend`):

```bash
./mvnw test
./mvnw clean package
```

Frontend (dalla cartella `frontend`):

```bash
npm test
npm run build
```

Su Windows utilizzare `mvnw.cmd` al posto di `./mvnw`. I test backend possono richiedere la configurazione del database. La copertura e l'esito dei test non sono dichiarati.

## Competenze tecniche dimostrate

- Sviluppo full stack e integrazione frontend-backend.
- Programmazione orientata agli oggetti in Java e TypeScript.
- Progettazione di API REST e modellazione di dati relazionali.
- Separazione della logica applicativa in livelli e utilizzo di DTO.
- Autenticazione JWT, hashing delle password e autorizzazioni basate sui ruoli.
- Gestione di processi aziendali: presenze, ore lavorate e richieste di ferie.
- Sviluppo di componenti UI riutilizzabili e servizi Angular.
- Gestione centralizzata degli errori e configurazione tramite variabili d'ambiente.

## Roadmap

Possibili evoluzioni del progetto:

- [ ] Completare e verificare i controlli di autorizzazione su tutti gli endpoint.
- [ ] Ampliare i test unitari, di integrazione e end-to-end.
- [ ] Introdurre migrazioni del database con Flyway o Liquibase.
- [ ] Containerizzare l'applicazione con Docker e Docker Compose.
- [ ] Configurare una pipeline CI/CD con GitHub Actions.
- [ ] Aggiungere screenshot e una demo pubblica con dati fittizi.

---

Progetto full stack a finalità dimostrativa e curricolare.
