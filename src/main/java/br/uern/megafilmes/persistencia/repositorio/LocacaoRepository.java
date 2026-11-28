package br.uern.megafilmes.persistencia.repositorio;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.uern.megafilmes.persistencia.modelo.Locacao;
import br.uern.megafilmes.persistencia.modelo.Locacao.Status;

public interface LocacaoRepository extends JpaRepository<Locacao, Long> {

    List<Locacao> findByStatus(Status status);

    List<Locacao> findByClienteId(Long clienteId);

    List<Locacao> findByStatusAndDataPrevistaDevolucaoBefore(Status status, LocalDate data);

    List<Locacao> findByDataLocacaoBetween(LocalDate inicio, LocalDate fim);
}
