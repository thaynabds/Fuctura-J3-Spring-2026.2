package br.com.fuctura.biblioteca.sabado;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Testes da API de livros. Cada teste roda numa transação que é desfeita ao final. */
@SpringBootTest
@Transactional
@WithMockUser(roles = "ADMIN")
class LivroControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void buscaLivroPorId() throws Exception {
        mvc.perform(get("/livro/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Clean Code"))
                .andExpect(jsonPath("$.edicao").value("PRIMEIRA"));
    }

    @Test
    void livroInexistenteRetorna404() throws Exception {
        mvc.perform(get("/livro/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Livro não encontrado!"));
    }

    @Test
    void buscaPorTrechoDoTituloIgnorandoMaiusculas() throws Exception {
        mvc.perform(get("/livro/nome/THE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void listaLivrosDaCategoria() throws Exception {
        mvc.perform(get("/livro").param("categoria", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void categoriaSemLivrosRetorna404() throws Exception {
        mvc.perform(get("/livro").param("categoria", "3"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Nenhum livro encontrado para a categoria com ID: 3"));
    }

    @Test
    void categoriaInexistenteAoListarLivrosRetorna404() throws Exception {
        mvc.perform(get("/livro").param("categoria", "999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Categoria não encontrada!"));
    }

    @Test
    void criaLivroNaCategoria() throws Exception {
        mvc.perform(post("/livro").param("categoria", "3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Dracula\",\"autor\":\"Bram Stoker\","
                                + "\"texto\":\"Lorem ipsum\",\"edicao\":\"PRIMEIRA\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.titulo").value("Dracula"));

        mvc.perform(get("/livro").param("categoria", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void livroSemEdicaoRetorna400() throws Exception {
        mvc.perform(post("/livro").param("categoria", "3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Sem edição\",\"autor\":\"Autor\",\"texto\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("A edição do livro é obrigatória!"));
    }

    @Test
    void edicaoInvalidaRetorna400() throws Exception {
        mvc.perform(post("/livro").param("categoria", "3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"X\",\"autor\":\"Y\",\"texto\":\"z\",\"edicao\":\"QUARTA\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void atualizaLivroComPut() throws Exception {
        mvc.perform(put("/livro/2").param("categoria", "3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Engenharia de software\",\"autor\":\"Louis Gerstner\","
                                + "\"texto\":\"Atualizado\",\"edicao\":\"SEGUNDA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Engenharia de software"))
                .andExpect(jsonPath("$.edicao").value("SEGUNDA"));

        mvc.perform(get("/livro").param("categoria", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void excluiLivroPorIdETituloSemDiferenciarMaiusculas() throws Exception {
        mvc.perform(delete("/livro/titulo/{titulo}", "clean code"))
                .andExpect(status().isNoContent());

        mvc.perform(get("/livro/1"))
                .andExpect(status().isNotFound());

        mvc.perform(delete("/livro/2"))
                .andExpect(status().isNoContent());
    }

    @Test
    void excluirTituloInexistenteRetorna404() throws Exception {
        mvc.perform(delete("/livro/titulo/{titulo}", "nao-existe"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Livro não encontrado! Título: nao-existe"));
    }

    @Test
    void excluirTituloAmbiguoRetorna409() throws Exception {
        // Cria um segundo livro com o mesmo título de um já existente
        mvc.perform(post("/livro").param("categoria", "3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"I, robot\",\"autor\":\"Outro\",\"texto\":\"x\",\"edicao\":\"PRIMEIRA\"}"))
                .andExpect(status().isCreated());

        mvc.perform(delete("/livro/titulo/{titulo}", "i, robot"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Há mais de um livro com o título: i, robot. Exclua pelo ID."));
    }
}
