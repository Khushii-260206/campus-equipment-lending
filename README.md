# Campus Equipment Lending

A REST API for a directory of campus lending desks and the equipment each desk manages. Each listing is one physical unit that belongs to one desk.

Built with Java 21, Spring Boot 4 (Web MVC, Data JPA, Validation), PostgreSQL and Maven. Tests use JUnit, MockMvc and in-memory H2.

## Run

1. Install JDK 21 or newer and PostgreSQL.
2. Create the database:

   ```sh
   psql -d postgres -c "create database campus_equipment_lending"
   ```

3. If your PostgreSQL user needs a password, copy `.env.example` to `.env` and fill it in.
4. Start the API on `http://localhost:8080`:

   ```sh
   ./mvnw spring-boot:run
   ```

On Windows use `mvnw.cmd`. Run the tests with `./mvnw test`; they need no database.

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/profiles` | Create a desk |
| GET | `/api/profiles` | List desks |
| GET | `/api/profiles/{id}` | Get one desk |
| PUT | `/api/profiles/{id}` | Replace a desk |
| PATCH | `/api/profiles/{id}` | Update some fields |
| GET | `/api/profiles/search?tag=media` | Find desks by tag |
| POST | `/api/listings` | Create a listing |
| GET | `/api/listings` | List listings |
| GET | `/api/listings/{id}` | Get one listing |
| PUT | `/api/listings/{id}` | Replace a listing |
| PATCH | `/api/listings/{id}` | Update some fields |
| GET | `/api/listings/search?tag=camera` | Find listings by tag |
| GET | `/api/listings/by-owner/{ownerId}` | Listings of one desk |

Creating returns 201 and other successful calls return 200. Invalid input returns 400, a missing record or owner 404, and an email already in use 409.

Sample calls are in [requests.http](requests.http).

## Behaviour

- Tags are trimmed, lowercased and de-duplicated. Search matches a whole tag in any case.
- Emails are stored in lowercase, and a database constraint keeps them unique.
- In PATCH, a missing or `null` field is left unchanged.
