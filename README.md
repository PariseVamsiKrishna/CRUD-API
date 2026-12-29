# Task API (W2 · A1 — CRUD API with Spring Boot)

A minimal REST API built with **Java Spring Boot** (`4.2.1`) that manages a to-do list in memory (Create, Read, Update, Delete), with interactive **Swagger UI** documentation at `/docs`.

Data lives only in memory and is pre-seeded with 3 example tasks on startup. Restarting the server resets all tasks — no database is used for this assignment.

## Run It

**Prerequisites:** Java 17 or newer (tested on Java 25). Maven does not need to be installed globally; the Maven Wrapper is included.

```bash
git clone https://github.com/PariseVamsiKrishna/CRUD-API.git
cd CRUD-API
```

Start the server with one command:

- **macOS / Linux:** `./mvnw spring-boot:run`
- **Windows (PowerShell):** `.\mvnw.cmd spring-boot:run`

Once started:

- API base URL: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/docs`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Run the automated test suite with `./mvnw test` (or `.\mvnw.cmd test`).

## Endpoints

| Method | Path | Description | Request Body | Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/` | Describe the API (`name`, `version`, `endpoints`) | — | `200` |
| `GET` | `/health` | Check server health (`{ "status": "ok" }`) | — | `200` |
| `GET` | `/tasks` | List all tasks | — | `200` |
| `GET` | `/tasks/{id}` | Get a single task by ID | — | `200`, `400` (non-numeric ID), `404` |
| `POST` | `/tasks` | Create a new task (`done` defaults to `false`) | `{ "title": "Buy milk" }` | `201`, `400` (missing/empty title or bad JSON) |
| `PUT` | `/tasks/{id}` | Update a task's `title` and/or `done` status | `{ "title": "...", "done": true }` | `200`, `400` (empty/invalid body), `404` |
| `DELETE` | `/tasks/{id}` | Delete a task by ID (empty response body) | — | `204`, `400` (non-numeric ID), `404` |

Each task object has `{ "id": number, "title": string, "done": boolean }`. Error responses return `{ "error": "..." }` JSON.

## Example `curl -i` Output

```bash
curl -i -X POST http://localhost:8080/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Buy milk"}'
```

```http
HTTP/1.1 201 
Content-Type: application/json
Transfer-Encoding: chunked
Date: Tue, 29 Dec 2026 03:17:37 GMT

{"id":4,"title":"Buy milk","done":false}
```

## Swagger UI

Open `http://localhost:8080/docs` (redirects to `/swagger-ui/index.html`) to inspect and test every endpoint with **Try it out**.

![Swagger UI](docs/swagger-ui.png)

## Stages

- **Stage 0:** hello server
- **Stage 1:** root and health endpoints
- **Stage 2:** read endpoints with 404
- **Stage 3:** create with validation
- **Stage 4:** full CRUD (plus MockMvc tests)
- **Stage 5:** Swagger UI at `/docs`
- **Stage 6:** publish and docs
