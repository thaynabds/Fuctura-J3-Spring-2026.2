package br.com.fuctura.biblioteca.sabado.service;

import br.com.fuctura.biblioteca.sabado.domain.Categoria;
import br.com.fuctura.biblioteca.sabado.exception.ConflitoException;
import br.com.fuctura.biblioteca.sabado.exception.ObjectNotFoundException;
import br.com.fuctura.biblioteca.sabado.repository.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class CategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;

    public Categoria findById(Integer id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Categoria não encontrada!"));
    }

    public List<Categoria> findAll() {
        List<Categoria> listCat = categoriaRepository.findAll();
        if (listCat.isEmpty()) {
            throw new ObjectNotFoundException("Nenhuma categoria encontrada!");
        }
        return listCat;
    }

    @Transactional
    public Categoria save(Categoria categoria) {
        validarNome(categoria);
        verificarNomeDisponivel(categoria);
        categoria.setId(null); // Garante que um novo registro seja criado
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Categoria update(Categoria categoria) {
        findById(categoria.getId());
        validarNome(categoria);
        verificarNomeDisponivel(categoria);
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public void delete(Integer id) {
        Categoria cat = findById(id);
        if (!cat.getLivros().isEmpty()) {
            throw new ConflitoException("Não é possível excluir uma categoria que possui livros associados!");
        }
        categoriaRepository.delete(cat);
    }

    private void validarNome(Categoria categoria) {
        if (categoria.getNome() == null || categoria.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome da categoria é obrigatório!");
        }
    }

    // Compara os IDs com Objects.equals (e não com !=), pois Integer é objeto
    private void verificarNomeDisponivel(Categoria categoria) {
        categoriaRepository.findByNomeIgnoreCase(categoria.getNome())
                .filter(existente -> !Objects.equals(existente.getId(), categoria.getId()))
                .ifPresent(existente -> {
                    throw new ConflitoException("Categoria já cadastrada com este nome: " + categoria.getNome());
                });
    }
}
