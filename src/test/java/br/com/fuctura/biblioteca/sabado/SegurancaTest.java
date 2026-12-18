package br.com.fuctura.biblioteca.sabado;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Testa login, perfis (admin e visitante), HTTP Basic da API e proteção CSRF do painel. */
@SpringBootTest
@Transactional
class SegurancaTest {

    @Autowired
    private WebApplicationContext context;

    @Value("${app.demo.admin.usuario}")
    private String adminUsuario;

    @Value("${app.demo.admin.senha}")
    private String adminSenha;

    @Value("${app.demo.visitante.usuario}")
    private String visitanteUsuario;

    @Value("${app.demo.visitante.senha}")
    private String visitanteSenha;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    // ---- Acesso sem login ----

    @Test
    void apiSemLoginRetorna401() throws Exception {
        mvc.perform(get("/categoria"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void painelSemLoginVaiParaATelaDeLogin() throws Exception {
        // Navegador pede HTML: vai para o login. Chamadas sem Accept HTML recebem 401 (HTTP Basic).
        mvc.perform(get("/painel").accept(MediaType.TEXT_HTML))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void telaDeLoginEhPublica() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk());
    }

    @Test
    void loginComSenhaCorretaVaiParaOPainel() throws Exception {
        mvc.perform(formLogin("/login").user(adminUsuario).password(adminSenha))
                .andExpect(redirectedUrl("/painel"));
    }

    @Test
    void loginComSenhaErradaVoltaParaOLogin() throws Exception {
        mvc.perform(formLogin("/login").user(adminUsuario).password("errada"))
                .andExpect(redirectedUrl("/login?erro"));
    }

    // ---- API JSON com HTTP Basic ----

    @Test
    void visitanteConsultaAApi() throws Exception {
        mvc.perform(get("/categoria").with(httpBasic(visitanteUsuario, visitanteSenha)))
                .andExpect(status().isOk());
    }

    @Test
    void visitanteNaoCriaCategoriaNaApi() throws Exception {
        mvc.perform(post("/categoria").with(httpBasic(visitanteUsuario, visitanteSenha))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Proibida\",\"descricao\":\"x\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void senhaErradaNaApiRetorna401() throws Exception {
        mvc.perform(get("/categoria").with(httpBasic(adminUsuario, "errada")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminCriaCategoriaNaApi() throws Exception {
        mvc.perform(post("/categoria").with(httpBasic(adminUsuario, adminSenha))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Autorizada\",\"descricao\":\"ok\"}"))
                .andExpect(status().isOk());
    }

    // ---- Painel web ----

    @Test
    void visitanteVeOPainelSemFormulariosDeEscrita() throws Exception {
        mvc.perform(get("/painel").with(user(visitanteUsuario).roles("VISITANTE")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Nova categoria"))));
    }

    @Test
    void adminVeOsFormulariosNoPainel() throws Exception {
        mvc.perform(get("/painel").with(user(adminUsuario).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Nova categoria")));
    }

    @Test
    void visitanteNaoCriaCategoriaPeloPainel() throws Exception {
        mvc.perform(post("/painel/categorias").with(user(visitanteUsuario).roles("VISITANTE")).with(csrf())
                        .param("nome", "Proibida"))
                .andExpect(status().isForbidden());
    }

    @Test
    void visitanteNaoAcessaATelaDeEdicao() throws Exception {
        mvc.perform(get("/painel/categorias/1/editar").with(user(visitanteUsuario).roles("VISITANTE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void postDoPainelSemCsrfEhRecusado() throws Exception {
        mvc.perform(post("/painel/categorias").with(user(adminUsuario).roles("ADMIN"))
                        .param("nome", "Sem token"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCriaCategoriaPeloPainel() throws Exception {
        mvc.perform(post("/painel/categorias").with(user(adminUsuario).roles("ADMIN")).with(csrf())
                        .param("nome", "Pelo painel")
                        .param("descricao", "Criada na tela"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/painel"));
    }
}
