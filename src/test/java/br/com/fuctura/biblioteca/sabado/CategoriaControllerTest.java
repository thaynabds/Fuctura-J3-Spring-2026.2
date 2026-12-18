package br.com.fuctura.biblioteca.sabado;

import br.com.fuctura.biblioteca.sabado.domain.Categoria;
import br.com.fuctura.biblioteca.sabado.repository.CategoriaRepository;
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

/** Testes da API de categorias. Cada teste roda numa transação que é desfeita ao final. */
@SpringBootTest
@Transactional
@WithMockUser(roles = "ADMIN")
class CategoriaControllerTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private CategoriaRepository categoriaRepository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void listaTodasAsCategoriasDoSeed() throws Exception {
        mvc.perform(get("/categoria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void buscaCategoriaPorId() throws Exception {
        mvc.perform(get("/categoria/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Informática"));
    }

    @Test
    void categoriaInexistenteRetorna404() throws Exception {
        mvc.perform(get("/categoria/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Categoria não encontrada!"))
                .andExpect(jsonPath("$.path").value("/categoria/999"));
    }

    @Test
    void criaNovaCategoria() throws Exception {
        mvc.perform(post("/categoria")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Romance\",\"descricao\":\"Livros de romance\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Romance"));
    }

    @Test
    void nomeDuplicadoIgnorandoMaiusculasRetorna409() throws Exception {
        mvc.perform(post("/categoria")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"terror\",\"descricao\":\"Outra\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Categoria já cadastrada com este nome: terror"));
    }

    @Test
    void atualizarComMesmoNomeNaPropriaCategoriaNaoConflita() throws Exception {
        mvc.perform(put("/categoria/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Terror\",\"descricao\":\"Livros de terror e suspense\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value("Livros de terror e suspense"));
    }

    @Test
    void nomeVazioRetorna400() throws Exception {
        mvc.perform(post("/categoria")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"  \",\"descricao\":\"Sem nome\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("O nome da categoria é obrigatório!"));
    }

    @Test
    void naoExcluiCategoriaComLivros() throws Exception {
        mvc.perform(delete("/categoria/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Não é possível excluir uma categoria que possui livros associados!"));
    }

    @Test
    void excluiCategoriaSemLivros() throws Exception {
        Categoria vazia = categoriaRepository.save(new Categoria(null, "Temporária", "Sem livros", new java.util.ArrayList<>()));

        mvc.perform(delete("/categoria/" + vazia.getId()))
                .andExpect(status().isNoContent());

        mvc.perform(get("/categoria/" + vazia.getId()))
                .andExpect(status().isNotFound());
    }
}
