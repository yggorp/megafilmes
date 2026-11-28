package br.uern.megafilmes.negocio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.uern.megafilmes.persistencia.modelo.Cliente;
import br.uern.megafilmes.persistencia.modelo.Filme;
import br.uern.megafilmes.persistencia.modelo.Locacao;
import br.uern.megafilmes.persistencia.modelo.Locacao.Status;
import br.uern.megafilmes.persistencia.repositorio.FilmeRepository;
import br.uern.megafilmes.persistencia.repositorio.LocacaoRepository;

/**
 * Regras das transacoes da locadora: locar e devolver filmes.
 */
@Service
public class LocacaoService {

    /** Percentual da diaria cobrado por dia de atraso. */
    static final BigDecimal PERCENTUAL_MULTA_DIARIA = new BigDecimal("0.50");

    private final LocacaoRepository locacoes;
    private final FilmeRepository filmes;
    private final ClienteService clientes;
    private final FilmeService filmeService;
    private final Clock clock;

    public LocacaoService(LocacaoRepository locacoes, FilmeRepository filmes,
                          ClienteService clientes, FilmeService filmeService, Clock clock) {
        this.locacoes = locacoes;
        this.filmes = filmes;
        this.clientes = clientes;
        this.filmeService = filmeService;
        this.clock = clock;
    }

    @Transactional
    public Locacao locar(Long clienteId, Long filmeId, int dias) {
        if (dias < 1 || dias > 30) {
            throw new RegraNegocioException("A locacao deve ter entre 1 e 30 dias");
        }
        Cliente cliente = clientes.buscar(clienteId);
        Filme filme = filmeService.buscar(filmeId);

        if (filme.getCopiasDisponiveis() == null || filme.getCopiasDisponiveis() < 1) {
            throw new RegraNegocioException("Nao ha copias disponiveis de \"" + filme.getTitulo() + "\"");
        }

        LocalDate hoje = LocalDate.now(clock);
        Locacao locacao = new Locacao();
        locacao.setCliente(cliente);
        locacao.setFilme(filme);
        locacao.setDataLocacao(hoje);
        locacao.setDataPrevistaDevolucao(hoje.plusDays(dias));
        locacao.setValorTotal(filme.getValorDiaria().multiply(BigDecimal.valueOf(dias))
                .setScale(2, RoundingMode.HALF_UP));
        locacao.setMulta(BigDecimal.ZERO);
        locacao.setStatus(Status.ABERTA);

        filme.setCopiasDisponiveis(filme.getCopiasDisponiveis() - 1);
        filmes.save(filme);
        return locacoes.save(locacao);
    }

    @Transactional
    public Locacao devolver(Long locacaoId) {
        Locacao locacao = buscar(locacaoId);
        if (locacao.getStatus() == Status.DEVOLVIDA) {
            throw new RegraNegocioException("Esta locacao ja foi devolvida");
        }

        LocalDate hoje = LocalDate.now(clock);
        long diasAtraso = ChronoUnit.DAYS.between(locacao.getDataPrevistaDevolucao(), hoje);
        if (diasAtraso > 0) {
            BigDecimal multa = locacao.getFilme().getValorDiaria()
                    .multiply(PERCENTUAL_MULTA_DIARIA)
                    .multiply(BigDecimal.valueOf(diasAtraso))
                    .setScale(2, RoundingMode.HALF_UP);
            locacao.setMulta(multa);
        } else {
            locacao.setMulta(BigDecimal.ZERO);
        }

        locacao.setDataDevolucao(hoje);
        locacao.setStatus(Status.DEVOLVIDA);

        Filme filme = locacao.getFilme();
        filme.setCopiasDisponiveis(filme.getCopiasDisponiveis() + 1);
        filmes.save(filme);
        return locacoes.save(locacao);
    }

    public Locacao buscar(Long id) {
        return locacoes.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Locacao nao encontrada: " + id));
    }

    public List<Locacao> listar(Status status, Long clienteId) {
        if (clienteId != null) {
            return locacoes.findByClienteId(clienteId);
        }
        if (status != null) {
            return locacoes.findByStatus(status);
        }
        return locacoes.findAll();
    }

    /** Consulta: locacoes abertas cuja data prevista de devolucao ja passou. */
    public List<Locacao> atrasadas() {
        return locacoes.findByStatusAndDataPrevistaDevolucaoBefore(Status.ABERTA, LocalDate.now(clock));
    }
}
