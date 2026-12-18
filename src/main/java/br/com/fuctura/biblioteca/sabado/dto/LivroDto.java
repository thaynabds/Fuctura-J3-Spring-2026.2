package br.com.fuctura.biblioteca.sabado.dto;

import br.com.fuctura.biblioteca.sabado.domain.Categoria;
import br.com.fuctura.biblioteca.sabado.enun.Edicao;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Data
public class LivroDto {

    private Integer id;
    private String titulo;
    private String autor;
    private String texto;
    private Edicao edicao;
    private Categoria categoria;
}
