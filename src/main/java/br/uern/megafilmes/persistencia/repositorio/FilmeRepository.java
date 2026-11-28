package br.uern.megafilmes.persistencia.repositorio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.uern.megafilmes.persistencia.modelo.Filme;

public interface FilmeRepository extends JpaRepository<Filme, Long> {

    List<Filme> findByTituloContainingIgnoreCase(String titulo);

    List<Filme> findByGeneroIgnoreCase(String genero);
}
