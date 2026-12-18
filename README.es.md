**🌐 Idioma:** [Português](README.md) · [English](README.en.md) · Español

**🌐 Demo en línea:** <https://thaynabdstec.com/biblioteca/>

# Biblioteca Sábado — API REST con Spring Boot

API REST para gestionar **categorías** y **libros** de una biblioteca. Proyecto del módulo J3 Spring del curso Java Full-Stack de Fuctura Tecnologia (Recife-PE, Brasil), basado en el ejemplo dado en clase.

---

## ⚡ Inicio rápido

**Requisitos:** Java 21 (JDK) instalado y acceso a internet en la primera ejecución (para descargar las dependencias). No es necesario instalar Maven.

**Ejecutar** (Linux/macOS):

```bash
./mvnw spring-boot:run
```

**Ejecutar** (Windows):

```bash
mvnw.cmd spring-boot:run
```

**Comprobar que funciona:** con la aplicación en marcha, en otra terminal ejecuta:

```bash
curl -u visitante:Visitante@Demo2026 http://localhost:8080/categoria
```

Deberías ver las 3 categorías de ejemplo en JSON (`Informática`, `Ficção científica` y `Terror`).

> Si aparece `Permission denied` en Linux/macOS, ejecuta `chmod +x mvnw` e inténtalo de nuevo.

---

## 🔑 Acceso de demostración

Abre <http://localhost:8080/painel> e inicia sesión con uno de los usuarios de demostración:

| Perfil | Usuario | Contraseña | Qué puede hacer |
|---|---|---|---|
| Administrador | `admin` | `Admin@Demo2026` | Consultar, crear, editar y eliminar libros y categorías |
| Visitante | `visitante` | `Visitante@Demo2026` | Solo consultar |

Estos usuarios son de demostración, con datos de ejemplo. No reutilices estas contraseñas en ningún otro lugar.

La API JSON (`/categoria` y `/livro`) usa autenticación HTTP Basic, por eso los ejemplos de `curl` usan `-u usuario:contraseña`. Ejemplo para crear una categoría como administrador:

```bash
curl -u admin:Admin@Demo2026 -X POST http://localhost:8080/categoria \
  -H "Content-Type: application/json" \
  -d '{"nome":"Romance","descricao":"Livros de romance"}'
```

---

## 🧪 Pruebas

```bash
./mvnw test
```

Los resultados de las ejecuciones, con fecha, comando y salida, se registran en [TESTES.md](TESTES.md) (en portugués).

---

## 📚 Endpoints

URL base: `http://localhost:8080`

### Categorías

| Método | Ruta | Descripción | Respuesta de éxito |
|---|---|---|---|
| GET | `/categoria` | Lista todas las categorías | 200 |
| GET | `/categoria/{id}` | Busca una categoría por ID | 200 |
| POST | `/categoria` | Crea una categoría | 200 |
| PUT | `/categoria/{id}` | Actualiza una categoría | 200 |
| DELETE | `/categoria/{id}` | Elimina una categoría sin libros | 204 |

Ejemplo de creación:

```bash
curl -X POST http://localhost:8080/categoria \
  -H "Content-Type: application/json" \
  -d '{"nome":"Romance","descricao":"Livros de romance"}'
```

### Libros

| Método | Ruta | Descripción | Respuesta de éxito |
|---|---|---|---|
| GET | `/livro/{id}` | Busca un libro por ID | 200 |
| GET | `/livro/nome/{texto}` | Busca libros cuyo título contiene el texto (sin distinguir mayúsculas) | 200 |
| GET | `/livro?categoria={id}` | Lista los libros de una categoría | 200 |
| POST | `/livro?categoria={id}` | Crea un libro en la categoría indicada | 201 |
| DELETE | `/livro/{id}` | Elimina un libro por ID | 204 |
| DELETE | `/livro/titulo/{titulo}` | Elimina un libro por título (sin distinguir mayúsculas) | 204 |

Ejemplo de creación de libro:

```bash
curl -X POST "http://localhost:8080/livro?categoria=3" \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Dracula","autor":"Bram Stoker","texto":"Lorem ipsum","edicao":"PRIMEIRA"}'
```

Valores aceptados en `edicao`: `PRIMEIRA`, `SEGUNDA`, `TERCEIRA` (primera, segunda y tercera edición).

### Errores

Los errores usan este formato:

```json
{
  "timestamp": "18/12/2026 10:00",
  "status": 404,
  "message": "Livro não encontrado!",
  "path": "/livro/999"
}
```

| Código | Cuándo ocurre |
|---|---|
| 400 | Datos inválidos (nombre o título vacío, edición ausente o inválida) |
| 404 | Categoría, libro o resultado no encontrado |
| 409 | Conflicto: nombre de categoría ya existente, categoría con libros, título ambiguo o violación de integridad |

---

## 🗄️ Base de datos y consola H2

El proyecto usa la base de datos **H2 en memoria** en el perfil `dev` (por defecto). Los datos de ejemplo se cargan desde `src/main/resources/data.sql` en cada ejecución.

Consola de la base de datos: <http://localhost:8080/h2-console>

- JDBC URL: `jdbc:h2:mem:testdb`
- Usuario: `sa`
- Contraseña: (vacía)

La consola solo está habilitada en el perfil `dev`. Antes de publicar en producción, usa otro perfil y no expongas la consola.

---

## 🗂️ Estructura del proyecto

```
src/main/java/br/com/fuctura/biblioteca/sabado/
├── config/        configuración de ModelMapper
├── controller/    endpoints REST (categoría y libro)
├── domain/        entidades JPA (Categoria y Livro)
├── dto/           objetos de transferencia (CategoriaDto y LivroDto)
├── enun/          enumeración Edicao
├── exception/     excepciones y manejador global de errores
├── repository/    interfaces de Spring Data JPA
└── service/       reglas de negocio
src/main/resources/
├── application.properties      configuración general (perfil por defecto: dev)
├── application-dev.properties  configuración del perfil dev (H2 y consola)
└── data.sql                    datos de ejemplo
src/test/java/...               pruebas automatizadas
```

---

## 🔐 Seguridad

Se hizo una revisión de seguridad del código. Los puntos corregidos y lo que quedó fuera están en [TESTES.md](TESTES.md#revisão-de-segurança) (en portugués).

---

## 🙋 Autora

Thayná Batista da Silva — curso Java Full-Stack, módulo J3 Spring, Fuctura Tecnologia (Recife-PE, Brasil).
