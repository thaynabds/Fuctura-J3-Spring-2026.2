**🌐 Language:** [Português](README.md) · English · [Español](README.es.md)

**🌐 Live demo:** <https://thaynabdstec.com/biblioteca/>

# Biblioteca Sábado — REST API with Spring Boot

REST API to manage **categories** and **books** of a library. Project from the J3 Spring module of the Java Full-Stack course at Fuctura Tecnologia (Recife-PE, Brazil), based on the example given in class.

---

## ⚡ Quick start

**Requirements:** Java 21 (JDK) installed and internet access on the first run (to download dependencies). Maven does not need to be installed.

**Run** (Linux/macOS):

```bash
./mvnw spring-boot:run
```

**Run** (Windows):

```bash
mvnw.cmd spring-boot:run
```

**Check that it works:** with the application running, in another terminal run:

```bash
curl -u visitante:Visitante@Demo2026 http://localhost:8080/categoria
```

You should see the 3 sample categories in JSON (`Informática`, `Ficção científica` and `Terror`).

> If you get `Permission denied` on Linux/macOS, run `chmod +x mvnw` and try again.

---

## 🔑 Demo access

Open <http://localhost:8080/painel> and sign in with one of the demo users:

| Profile | User | Password | What they can do |
|---|---|---|---|
| Administrator | `admin` | `Admin@Demo2026` | Read, create, edit and delete books and categories |
| Visitor | `visitante` | `Visitante@Demo2026` | Read only |

These are demo users with sample data. Do not reuse these passwords anywhere else.

The JSON API (`/categoria` and `/livro`) uses HTTP Basic authentication, so the `curl` examples use `-u user:password`. Example of creating a category as administrator:

```bash
curl -u admin:Admin@Demo2026 -X POST http://localhost:8080/categoria \
  -H "Content-Type: application/json" \
  -d '{"nome":"Romance","descricao":"Livros de romance"}'
```

---

## 🧪 Tests

```bash
./mvnw test
```

Test runs, with date, command and output, are recorded in [TESTES.md](TESTES.md) (Portuguese).

---

## 📚 Endpoints

Base URL: `http://localhost:8080`

### Categories

| Method | Path | Description | Success response |
|---|---|---|---|
| GET | `/categoria` | List all categories | 200 |
| GET | `/categoria/{id}` | Get a category by ID | 200 |
| POST | `/categoria` | Create a category | 200 |
| PUT | `/categoria/{id}` | Update a category | 200 |
| DELETE | `/categoria/{id}` | Delete a category without books | 204 |

Create example:

```bash
curl -X POST http://localhost:8080/categoria \
  -H "Content-Type: application/json" \
  -d '{"nome":"Romance","descricao":"Livros de romance"}'
```

### Books

| Method | Path | Description | Success response |
|---|---|---|---|
| GET | `/livro/{id}` | Get a book by ID | 200 |
| GET | `/livro/nome/{text}` | Find books whose title contains the text (case-insensitive) | 200 |
| GET | `/livro?categoria={id}` | List the books of a category | 200 |
| POST | `/livro?categoria={id}` | Create a book in the given category | 201 |
| DELETE | `/livro/{id}` | Delete a book by ID | 204 |
| DELETE | `/livro/titulo/{titulo}` | Delete a book by title (case-insensitive) | 204 |

Create book example:

```bash
curl -X POST "http://localhost:8080/livro?categoria=3" \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Dracula","autor":"Bram Stoker","texto":"Lorem ipsum","edicao":"PRIMEIRA"}'
```

Accepted `edicao` values: `PRIMEIRA`, `SEGUNDA`, `TERCEIRA` (first, second, third edition).

### Errors

Errors use this format:

```json
{
  "timestamp": "18/12/2026 10:00",
  "status": 404,
  "message": "Livro não encontrado!",
  "path": "/livro/999"
}
```

| Code | When it happens |
|---|---|
| 400 | Invalid data (empty name or title, missing or invalid edition) |
| 404 | Category, book or result not found |
| 409 | Conflict: category name already exists, category has books, ambiguous title or data integrity violation |

---

## 🗄️ Database and H2 console

The project uses the **H2 in-memory database** in the `dev` profile (default). Sample data is loaded from `src/main/resources/data.sql` on every run.

Database console: <http://localhost:8080/h2-console>

- JDBC URL: `jdbc:h2:mem:testdb`
- User: `sa`
- Password: (empty)

The console is enabled only in the `dev` profile. Before deploying to production, use another profile and do not expose the console.

---

## 🗂️ Project structure

```
src/main/java/br/com/fuctura/biblioteca/sabado/
├── config/        ModelMapper configuration
├── controller/    REST endpoints (category and book)
├── domain/        JPA entities (Categoria and Livro)
├── dto/           transfer objects (CategoriaDto and LivroDto)
├── enun/          Edicao enumeration
├── exception/     exceptions and global error handler
├── repository/    Spring Data JPA interfaces
└── service/       business rules
src/main/resources/
├── application.properties      general configuration (default profile: dev)
├── application-dev.properties  dev profile configuration (H2 and console)
└── data.sql                    sample data
src/test/java/...               automated tests
```

---

## 🔐 Security

A security review of the code was done. The fixed points and what was left out are listed in [TESTES.md](TESTES.md#revisão-de-segurança) (Portuguese).

---

## 🙋 Author

Thayná Batista da Silva — Java Full-Stack course, J3 Spring module, Fuctura Tecnologia (Recife-PE, Brazil).
