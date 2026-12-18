package br.com.fuctura.biblioteca.sabado.repository;

import br.com.fuctura.biblioteca.sabado.domain.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

    //@Query("SELECT c FROM Categoria c WHERE c.nome = :nome")
    Optional<Categoria> findByNomeIgnoreCase(String nome);

}
