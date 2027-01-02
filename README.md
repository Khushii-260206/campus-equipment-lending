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

Creating returns 201 and other successful calls return 200.

Sample calls, each with its expected status, are in [requests.http](requests.http).

## Validation

Text is trimmed before it is measured.

| Field | Rule |
|---|---|
| `name` | 2 to 100 characters |
| `email` | Valid address, at most 254 characters, unique in any case |
| `description` | 5 to 1000 characters |
| `tags` | Required, 0 to 10 tags of 1 to 40 characters |
| `ownerId` | Positive whole number of an existing desk |
| Path IDs | Positive whole number |
| `tag` in a search | 1 to 40 characters |

## Pagination

Both list routes, both searches and `by-owner` take `page` (default 0) and `size` (default 10, from 1 to 100). Results are sorted by ID and paged by the database.

```json
{"content":[],"page":1,"size":5,"totalElements":1,"totalPages":1,"first":false,"last":true}
```

A page past the end has empty `content`. When nothing matches, `first` and `last` are both true.

## Errors

Every error has the same four fields. `errors` names the fields or parameters at fault and is `{}` when there are none.

```json
{"status":400,"message":"Validation failed","path":"/api/listings/0","errors":{"id":"must be greater than 0","name":"size must be between 2 and 100"}}
```

| Status | When |
|---|---|
| 400 | Invalid field or parameter, broken JSON, explicit null in PATCH |
| 404 | Unknown desk, listing, owner or URL |
| 405, 415 | Wrong method, wrong content type |
| 409 | Email already in use |
| 500 | Unexpected error, reported only as "Internal server error" |

## Behaviour

- Tags are trimmed, lowercased and de-duplicated. Search matches a whole tag in any case.
- Emails are stored in lowercase, and a database constraint keeps them unique.
- In PATCH, a missing field is left unchanged, an explicit `null` is rejected and `"tags": []` clears the tags.
