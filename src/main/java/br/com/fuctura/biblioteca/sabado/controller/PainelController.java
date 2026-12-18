package br.com.fuctura.biblioteca.sabado.controller;

import br.com.fuctura.biblioteca.sabado.domain.Categoria;
import br.com.fuctura.biblioteca.sabado.domain.Livro;
import br.com.fuctura.biblioteca.sabado.enun.Edicao;
import br.com.fuctura.biblioteca.sabado.exception.ConflitoException;
import br.com.fuctura.biblioteca.sabado.exception.ObjectNotFoundException;
import br.com.fuctura.biblioteca.sabado.service.CategoriaService;
import br.com.fuctura.biblioteca.sabado.service.LivroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

/** Painel web (telas em HTML). A API JSON fica em CategoriaController e LivroController. */
@Controller
public class PainelController {

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private LivroService livroService;

    @Value("${app.demo.exibir-credenciais:false}")
    private boolean exibirCredenciais;

    @Value("${app.demo.admin.usuario}")
    private String adminUsuario;

    @Value("${app.demo.admin.senha}")
    private String adminSenha;

    @Value("${app.demo.visitante.usuario}")
    private String visitanteUsuario;

    @Value("${app.demo.visitante.senha}")
    private String visitanteSenha;

    @GetMapping("/")
    public String inicio() {
        return "redirect:/painel";
    }

    @GetMapping("/login")
    public String login(@RequestParam(value = "erro", required = false) String erro,
                        @RequestParam(value = "saiu", required = false) String saiu,
                        Model model) {
        if (erro != null) {
            model.addAttribute("mensagem", "Usuário ou senha inválidos.");
        } else if (saiu != null) {
            model.addAttribute("mensagem", "Você saiu do sistema.");
        }
        if (exibirCredenciais) {
            model.addAttribute("exibirCredenciais", true);
            model.addAttribute("adminUsuario", adminUsuario);
            model.addAttribute("adminSenha", adminSenha);
            model.addAttribute("visitanteUsuario", visitanteUsuario);
            model.addAttribute("visitanteSenha", visitanteSenha);
        }
        return "login";
    }

    @GetMapping("/painel")
    public String painel(@RequestParam(value = "categoria", required = false) Integer categoriaId,
                         @RequestParam(value = "busca", required = false) String busca,
                         Authentication auth, Model model) {
        List<Livro> livros;
        if (busca != null && !busca.isBlank()) {
            livros = livroService.findByTitulo(busca.trim());
        } else if (categoriaId != null) {
            livros = livroService.listarPorCategoria(categoriaId);
        } else {
            livros = livroService.listarTodos();
        }
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("livros", livros);
        model.addAttribute("categoriaFiltro", categoriaId);
        model.addAttribute("busca", busca);
        model.addAttribute("usuario", auth.getName());
        model.addAttribute("admin", isAdmin(auth));
        model.addAttribute("edicoes", Edicao.values());
        return "painel";
    }

    @PostMapping("/painel/categorias")
    public String criarCategoria(@RequestParam("nome") String nome,
                                 @RequestParam(value = "descricao", required = false) String descricao,
                                 RedirectAttributes ra) {
        try {
            categoriaService.save(new Categoria(null, nome, descricao, new ArrayList<>()));
            ra.addFlashAttribute("sucesso", "Categoria criada.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("erro", mensagemDeErro(e));
        }
        return "redirect:/painel";
    }

    @GetMapping("/painel/categorias/{id}/editar")
    public String editarCategoria(@PathVariable Integer id, Model model) {
        model.addAttribute("categoria", categoriaService.findById(id));
        return "editar-categoria";
    }

    @PostMapping("/painel/categorias/{id}")
    public String atualizarCategoria(@PathVariable Integer id,
                                     @RequestParam("nome") String nome,
                                     @RequestParam(value = "descricao", required = false) String descricao,
                                     RedirectAttributes ra) {
        try {
            categoriaService.update(new Categoria(id, nome, descricao, new ArrayList<>()));
            ra.addFlashAttribute("sucesso", "Categoria atualizada.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("erro", mensagemDeErro(e));
        }
        return "redirect:/painel";
    }

    @PostMapping("/painel/categorias/{id}/excluir")
    public String excluirCategoria(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            categoriaService.delete(id);
            ra.addFlashAttribute("sucesso", "Categoria excluída.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("erro", mensagemDeErro(e));
        }
        return "redirect:/painel";
    }

    @PostMapping("/painel/livros")
    public String criarLivro(@RequestParam("titulo") String titulo,
                             @RequestParam(value = "autor", required = false) String autor,
                             @RequestParam(value = "texto", required = false) String texto,
                             @RequestParam("edicao") String edicao,
                             @RequestParam("categoriaId") Integer categoriaId,
                             RedirectAttributes ra) {
        try {
            Livro livro = new Livro(null, titulo, autor, texto, converterEdicao(edicao), null);
            livroService.save(livro, categoriaId);
            ra.addFlashAttribute("sucesso", "Livro criado.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("erro", mensagemDeErro(e));
        }
        return "redirect:/painel";
    }

    @GetMapping("/painel/livros/{id}/editar")
    public String editarLivro(@PathVariable Integer id, Model model) {
        model.addAttribute("livro", livroService.findById(id));
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("edicoes", Edicao.values());
        return "editar-livro";
    }

    @PostMapping("/painel/livros/{id}")
    public String atualizarLivro(@PathVariable Integer id,
                                 @RequestParam("titulo") String titulo,
                                 @RequestParam(value = "autor", required = false) String autor,
                                 @RequestParam(value = "texto", required = false) String texto,
                                 @RequestParam("edicao") String edicao,
                                 @RequestParam("categoriaId") Integer categoriaId,
                                 RedirectAttributes ra) {
        try {
            Livro dados = new Livro(id, titulo, autor, texto, converterEdicao(edicao), null);
            livroService.atualizar(id, dados, categoriaId);
            ra.addFlashAttribute("sucesso", "Livro atualizado.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("erro", mensagemDeErro(e));
        }
        return "redirect:/painel";
    }

    @PostMapping("/painel/livros/{id}/excluir")
    public String excluirLivro(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            livroService.delete(id);
            ra.addFlashAttribute("sucesso", "Livro excluído.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("erro", mensagemDeErro(e));
        }
        return "redirect:/painel";
    }

    private static boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private static Edicao converterEdicao(String valor) {
        try {
            return Edicao.valueOf(valor);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Edição inválida: " + valor);
        }
    }

    // Mensagens que podem ir para a tela; erros de banco viram texto genérico
    private static String mensagemDeErro(RuntimeException e) {
        if (e instanceof DataIntegrityViolationException) {
            return "Operação não permitida pela integridade dos dados.";
        }
        if (e instanceof ObjectNotFoundException || e instanceof ConflitoException
                || e instanceof IllegalArgumentException) {
            return e.getMessage();
        }
        return "Não foi possível concluir a operação.";
    }
}
