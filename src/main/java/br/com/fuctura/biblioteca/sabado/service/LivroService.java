package br.com.fuctura.biblioteca.sabado.service;

import br.com.fuctura.biblioteca.sabado.domain.Categoria;
import br.com.fuctura.biblioteca.sabado.domain.Livro;
import br.com.fuctura.biblioteca.sabado.exception.ConflitoException;
import br.com.fuctura.biblioteca.sabado.exception.ObjectNotFoundException;
import br.com.fuctura.biblioteca.sabado.repository.LivroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LivroService {

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private CategoriaService categoriaService;

    public Livro findById(Integer id) {
        return livroRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Livro não encontrado!"));
    }

    public List<Livro> findByTitulo(String titulo) {
        return livroRepository.findByTituloContainingIgnoreCase(titulo);
    }

    public List<Livro> buscarPorCategoriaId(Integer categoriaId) {
        categoriaService.findById(categoriaId); // Verifica se a categoria existe
        List<Livro> list = livroRepository.findAllByCategoriaId(categoriaId);
        if (list.isEmpty()) {
            throw new ObjectNotFoundException("Nenhum livro encontrado para a categoria com ID: " + categoriaId);
        }
        return list;
    }

    public List<Livro> listarTodos() {
        return livroRepository.findAll();
    }

    // Sem erro quando a categoria não tem livros (usada pelo painel)
    public List<Livro> listarPorCategoria(Integer categoriaId) {
        return livroRepository.findAllByCategoriaId(categoriaId);
    }

    @Transactional
    public Livro atualizar(Integer id, Livro dados, Integer categoriaId) {
        Livro atual = findById(id);
        validarDados(dados);
        Categoria categoria = categoriaService.findById(categoriaId);
        atual.setTitulo(dados.getTitulo());
        atual.setAutor(dados.getAutor());
        atual.setTexto(dados.getTexto());
        atual.setEdicao(dados.getEdicao());
        atual.setCategoria(categoria);
        return livroRepository.save(atual);
    }

    @Transactional
    public Livro save(Livro livro, Integer categoriaId) {
        validarDados(livro);
        Categoria categoria = categoriaService.findById(categoriaId);
        livro.setCategoria(categoria);
        livro.setId(null); // Garante que o ID seja nulo para criar um novo registro
        return livroRepository.save(livro);
    }

    @Transactional
    public void delete(Integer id) {
        Livro livro = findById(id);
        livroRepository.delete(livro);
    }

    // Busca sem diferenciar maiúsculas/minúsculas e só remove quando há exatamente um livro
    @Transactional
    public void deleteByTitulo(String titulo) {
        List<Livro> livros = livroRepository.findByTituloIgnoreCase(titulo);
        if (livros.isEmpty()) {
            throw new ObjectNotFoundException("Livro não encontrado! Título: " + titulo);
        }
        if (livros.size() > 1) {
            throw new ConflitoException("Há mais de um livro com o título: " + titulo + ". Exclua pelo ID.");
        }
        livroRepository.delete(livros.get(0));
    }

    private void validarDados(Livro livro) {
        if (livro.getTitulo() == null || livro.getTitulo().isBlank()) {
            throw new IllegalArgumentException("O título do livro é obrigatório!");
        }
        if (livro.getEdicao() == null) {
            throw new IllegalArgumentException("A edição do livro é obrigatória!");
        }
    }
}
