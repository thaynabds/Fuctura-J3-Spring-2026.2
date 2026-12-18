# Testes e revisão de segurança

Registro dos testes automatizados e da revisão de segurança do projeto. Para voltar ao README: [README.md](README.md) · [English](README.en.md) · [Español](README.es.md).

## Como executar

```bash
./mvnw test
```

Requisito: Java 21. No Windows, use `mvnw.cmd test`.

## Status atual

| Item | Situação |
|---|---|
| Código escrito e revisado por leitura | Sim |
| Testes escritos | Sim (38 testes, listados abaixo) |
| Testes executados com sucesso | Sim — última execução: 38 de 38 (ver "Registro de execuções") |

> Esta versão ainda não teve os testes executados. O resultado só deve ser registrado depois que `./mvnw test` rodar de verdade; a seção de registro abaixo está em branco de propósito.

## Testes automatizados

### `SegurancaTest` (15 testes)
- Sem login: API retorna 401; painel redireciona para `/login`; tela de login é pública.
- Login por formulário: senha correta vai para `/painel`; senha errada volta para `/login?erro`.
- API com HTTP Basic: visitante consulta e não cria (403); senha errada (401); admin cria.
- Painel: visitante não vê formulários de escrita e não cria nem acessa edição (403); admin vê os formulários; POST sem token CSRF é recusado (403); admin cria categoria pelo painel.

### `SabadoApplicationTests`
- `contextLoads` — o contexto Spring sobe sem erro.

### `CategoriaControllerTest` (9 testes)
- `listaTodasAsCategoriasDoSeed` — GET `/categoria` retorna as 3 categorias do `data.sql`.
- `buscaCategoriaPorId` — GET `/categoria/1` retorna "Informática".
- `categoriaInexistenteRetorna404` — GET `/categoria/999` retorna 404 com mensagem e caminho.
- `criaNovaCategoria` — POST cria uma categoria com ID gerado.
- `nomeDuplicadoIgnorandoMaiusculasRetorna409` — "terror" é recusado porque "Terror" já existe.
- `atualizarComMesmoNomeNaPropriaCategoriaNaoConflita` — PUT com o mesmo nome da própria categoria não gera conflito.
- `nomeVazioRetorna400` — nome só com espaços é recusado.
- `naoExcluiCategoriaComLivros` — DELETE de categoria com livros retorna 409.
- `excluiCategoriaSemLivros` — DELETE de categoria vazia retorna 204 e a categoria some.

### `LivroControllerTest` (12 testes)
- `buscaLivroPorId` — GET `/livro/1` retorna "Clean Code", edição PRIMEIRA.
- `livroInexistenteRetorna404` — GET `/livro/999` retorna 404.
- `buscaPorTrechoDoTituloIgnorandoMaiusculas` — GET `/livro/nome/THE` retorna 2 livros.
- `listaLivrosDaCategoria` — GET `/livro?categoria=1` retorna 2 livros.
- `categoriaSemLivrosRetorna404` — categoria 3 não tem livros, retorna 404.
- `categoriaInexistenteAoListarLivrosRetorna404` — categoria 999 retorna 404.
- `criaLivroNaCategoria` — POST cria livro com status 201 e ele aparece na categoria.
- `livroSemEdicaoRetorna400` — edição obrigatória.
- `edicaoInvalidaRetorna400` — edição fora do enum ("QUARTA") é recusada.
- `excluiLivroPorIdETituloSemDiferenciarMaiusculas` — exclusão por título em maiúsculas/minúsculas e por ID.
- `excluirTituloInexistenteRetorna404` — título que não existe retorna 404.
- `excluirTituloAmbiguoRetorna409` — dois livros com o mesmo título: exclusão por título é recusada.

## Revisão de segurança

Revisão feita lendo o código do exemplo do professor (versão de 14/12) e a versão final deste projeto.

### Corrigido

| # | Problema encontrado | Correção |
|---|---|---|
| 1 | `CategoriaService` comparava IDs `Integer` com `!=` (comparação de referência). Valores acima de 127 podiam gerar conflito falso ao atualizar. | Troca por `Objects.equals` (`verificarNomeDisponivel`). |
| 2 | `deleteByTitulo` buscava sem diferenciar maiúsculas, mas apagava com comparação exata; a exclusão podia não acontecer e a API dizer que sim. Havia também risco de erro 500 com títulos repetidos. | Busca e exclusão usam o mesmo critério; se houver mais de um livro com o título, retorna 409 e pede exclusão por ID. |
| 3 | O console H2 (`/h2-console`) estava habilitado no arquivo de configuração geral, valendo para qualquer perfil. | Console habilitado só em `application-dev.properties`. |
| 4 | O handler de `DataIntegrityViolationException` devolvia a mensagem original do banco, que pode expor detalhes internos. | Mensagem genérica: "Operação não permitida pela integridade dos dados.". |
| 5 | Nome de categoria vazio, título vazio ou edição ausente eram aceitos e gravados. | Validação no serviço, retorno 400. |
| 6 | `IllegalArgumentException` era tratada como 404, e nome duplicado também saía como 404. | Duplicidade e conflitos viram 409; dados inválidos viram 400. |
| 7 | Alterações de escrita sem transação explícita. | `@Transactional` nos métodos que gravam ou apagam. |
| 8 | Import não usado (`javax.xml.catalog.Catalog`) e texto com erros ("infórmatica", "Cleancode", "não encontrada" em livro). | Removidos e corrigidos. Autor "Robertin Martin" corrigido para "Robert C. Martin". |
| 9 | `application.properties` tinha uma linha quebrada (`sql#logging...`) e configuração duplicada. | Arquivo limpo. |

### Deixado de fora (e por quê)

| Item | Motivo |
|---|---|
| Autenticação e autorização (qualquer cliente cria ou apaga dados) | Não faz parte do escopo do módulo J3. Exige Spring Security. |
| Validação com anotações (`@NotBlank`, `@Size`) | Exige a dependência `spring-boot-starter-validation`, que não foi adicionada nesta versão. Hoje a validação é feita no serviço. |
| Limite de tamanho de campos | Depende de validação com anotações (acima). |
| Senha vazia no H2 | Aceitável só no banco em memória de desenvolvimento. Não usar em produção. |
| `LivroDto` expõe o objeto `Categoria` na resposta | Acoplamento de API, não é falha de segurança. Pode virar `CategoriaDto` em uma próxima versão. |
| Varredura de vulnerabilidades nas dependências (CVE) | Não foi executada nesta versão. |
| HTTPS, CORS e cabeçalhos de segurança | Configuração de implantação, feita depois, no servidor. |

## Registro de execuções

Preencher a cada execução de `./mvnw test`. Não apagar as execuções antigas.

| Data | Ambiente (SO, Java, Maven) | Comando | Testes executados | Falhas | Resultado |
|---|---|---|---|---|---|
| 18/12/2026 | Linux 7.0, Java 21.0.13, Maven Wrapper do projeto | `./mvnw test` | 38 (1 + 9 + 13 + 15) | 0 | BUILD SUCCESS |

Saída completa (colar o trecho final do log, com a linha `Tests run:` e `BUILD SUCCESS` ou `BUILD FAILURE`):

```text
Tests run: 9, Failures: 0 — CategoriaControllerTest
Tests run: 1, Failures: 0 — SabadoApplicationTests
Tests run: 15, Failures: 0 — SegurancaTest
Tests run: 13, Failures: 0 — LivroControllerTest
Tests run: 38, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Verificação no ar (demonstração pública)

Conferido em 18/12/2026, depois da publicação em `https://thaynabdstec.com/biblioteca/`:

| Verificação | Resultado esperado | Resultado |
|---|---|---|
| Tela de login | 200 | 200 |
| API sem login | 401 | 401 |
| API com usuário visitante (consulta) | 200 | 200 |
| Login por formulário (admin) | redireciona para o painel | redireciona para `/biblioteca/painel` |
| Painel com admin | mostra formulários de criação | mostra "Novo livro" e "Nova categoria" |
| Console H2 | indisponível em produção | 404 (mesmo para admin) |
| Cookie de sessão | HttpOnly, Secure e SameSite=Lax | HttpOnly, Secure e SameSite=Lax |
| Outras rotas do servidor (`/vetclinic/`, portfólio, currículo) | 200 | 200 |

Durante a verificação foi criada e apagada uma categoria de teste na demonstração (HTTP 204 na exclusão).
