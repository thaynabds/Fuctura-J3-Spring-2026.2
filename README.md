**🌐 Idioma:** Português · [English](README.en.md) · [Español](README.es.md)

**🌐 Demo online:** <https://thaynabdstec.com/biblioteca/>

# Biblioteca Sábado — API REST com Spring Boot

API REST para gerenciar **categorias** e **livros** de uma biblioteca. Projeto do módulo J3 Spring do curso Java Full-Stack da Fuctura Tecnologia (Recife-PE), baseado no exemplo dado em aula.

---

## ⚡ Início rápido

**Requisitos:** Java 21 (JDK) instalado e internet na primeira execução (para baixar as dependências). Não é preciso instalar o Maven.

**Executar** (Linux/macOS):

```bash
./mvnw spring-boot:run
```

**Executar** (Windows):

```bash
mvnw.cmd spring-boot:run
```

**Confirmar que funcionou:** com a aplicação rodando, em outro terminal execute:

```bash
curl -u visitante:Visitante@Demo2026 http://localhost:8080/categoria
```

Você deve ver as 3 categorias do exemplo em JSON (`Informática`, `Ficção científica` e `Terror`).

> Se aparecer `Permission denied` no Linux/macOS, rode `chmod +x mvnw` e tente de novo.

---

## 🔑 Acesso de demonstração

Abra <http://localhost:8080/painel> e entre com um dos usuários de demonstração:

| Perfil | Usuário | Senha | O que pode fazer |
|---|---|---|---|
| Administrador | `admin` | `Admin@Demo2026` | Consultar, criar, editar e excluir livros e categorias |
| Visitante | `visitante` | `Visitante@Demo2026` | Só consultar |

Esses usuários são de demonstração, com dados de exemplo. Não use as mesmas senhas em nenhum outro lugar.

A API JSON (`/categoria` e `/livro`) pede autenticação HTTP Basic, por isso os exemplos de `curl` usam `-u usuário:senha`. Exemplo para criar uma categoria como administrador:

```bash
curl -u admin:Admin@Demo2026 -X POST http://localhost:8080/categoria \
  -H "Content-Type: application/json" \
  -d '{"nome":"Romance","descricao":"Livros de romance"}'
```

---

## 🧪 Testes

```bash
./mvnw test
```

Os resultados das execuções, com data, comando e saída, ficam registrados em [TESTES.md](TESTES.md).

---

## 📚 Endpoints

Base: `http://localhost:8080`

### Categorias

| Método | Caminho | Descrição | Resposta de sucesso |
|---|---|---|---|
| GET | `/categoria` | Lista todas as categorias | 200 |
| GET | `/categoria/{id}` | Busca uma categoria pelo ID | 200 |
| POST | `/categoria` | Cria uma categoria | 200 |
| PUT | `/categoria/{id}` | Atualiza uma categoria | 200 |
| DELETE | `/categoria/{id}` | Exclui uma categoria sem livros | 204 |

Exemplo de criação:

```bash
curl -X POST http://localhost:8080/categoria \
  -H "Content-Type: application/json" \
  -d '{"nome":"Romance","descricao":"Livros de romance"}'
```

### Livros

| Método | Caminho | Descrição | Resposta de sucesso |
|---|---|---|---|
| GET | `/livro/{id}` | Busca um livro pelo ID | 200 |
| GET | `/livro/nome/{trecho}` | Busca livros cujo título contém o trecho (sem diferenciar maiúsculas) | 200 |
| GET | `/livro?categoria={id}` | Lista os livros de uma categoria | 200 |
| POST | `/livro?categoria={id}` | Cria um livro na categoria informada | 201 |
| DELETE | `/livro/{id}` | Exclui um livro pelo ID | 204 |
| DELETE | `/livro/titulo/{titulo}` | Exclui um livro pelo título (sem diferenciar maiúsculas) | 204 |

Exemplo de criação de livro:

```bash
curl -X POST "http://localhost:8080/livro?categoria=3" \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Dracula","autor":"Bram Stoker","texto":"Lorem ipsum","edicao":"PRIMEIRA"}'
```

Valores aceitos em `edicao`: `PRIMEIRA`, `SEGUNDA`, `TERCEIRA`.

### Erros

Quando algo dá errado, a resposta tem este formato:

```json
{
  "timestamp": "18/12/2026 10:00",
  "status": 404,
  "message": "Livro não encontrado!",
  "path": "/livro/999"
}
```

| Código | Quando acontece |
|---|---|
| 400 | Dados inválidos (nome vazio, título vazio, edição ausente ou inválida) |
| 404 | Categoria, livro ou resultado não encontrado |
| 409 | Conflito: nome de categoria já existente, categoria com livros, título ambíguo ou violação de integridade |

---

## 🗄️ Banco de dados e console H2

O projeto usa o banco **H2 em memória** no perfil `dev` (padrão). Os dados de exemplo são carregados de `src/main/resources/data.sql` a cada execução.

Console do banco: <http://localhost:8080/h2-console>

- JDBC URL: `jdbc:h2:mem:testdb`
- Usuário: `sa`
- Senha: (vazia)

O console só fica habilitado no perfil `dev`. Antes de publicar em produção, use outro perfil e não exponha o console.

---

## 🗂️ Estrutura do projeto

```
src/main/java/br/com/fuctura/biblioteca/sabado/
├── config/        configuração do ModelMapper
├── controller/    endpoints REST (categoria e livro)
├── domain/        entidades JPA (Categoria e Livro)
├── dto/           objetos de transferência (CategoriaDto e LivroDto)
├── enun/          enumeração Edicao
├── exception/     exceções e tratador global de erros
├── repository/    interfaces Spring Data JPA
└── service/       regras de negócio
src/main/resources/
├── application.properties      configuração geral (perfil padrão: dev)
├── application-dev.properties configuração do perfil dev (H2 e console)
└── data.sql                   dados de exemplo
src/test/java/...              testes automatizados
```

---

## 🔐 Segurança

Foi feita uma revisão de segurança do código. Os pontos corrigidos e o que ficou de fora estão em [TESTES.md](TESTES.md#revisão-de-segurança).

---

## 🙋 Autora

Thayná Batista da Silva — curso Java Full-Stack, módulo J3 Spring, Fuctura Tecnologia (Recife-PE).
