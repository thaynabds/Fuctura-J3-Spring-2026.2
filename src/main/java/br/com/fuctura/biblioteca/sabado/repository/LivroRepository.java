package br.com.fuctura.biblioteca.sabado.repository;

import br.com.fuctura.biblioteca.sabado.domain.Livro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LivroRepository extends JpaRepository<Livro, Integer> {

    List<Livro> findByTituloContainingIgnoreCase(String titulo);

    List<Livro> findByTituloIgnoreCase(String titulo);

    List<Livro> findAllByCategoriaId(Integer id);
}
