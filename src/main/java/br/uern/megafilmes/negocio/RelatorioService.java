package br.uern.megafilmes.negocio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.uern.megafilmes.persistencia.modelo.Locacao;
import br.uern.megafilmes.persistencia.repositorio.LocacaoRepository;

@Service
public class RelatorioService {

    public record FilmeMaisLocado(String titulo, long totalLocacoes) { }

    public record Faturamento(LocalDate inicio, LocalDate fim, int quantidadeLocacoes,
                              BigDecimal valorLocacoes, BigDecimal valorMultas, BigDecimal total) { }

    private final LocacaoRepository locacoes;

    public RelatorioService(LocacaoRepository locacoes) {
        this.locacoes = locacoes;
    }

    /** Ranking dos filmes mais alugados em todo o historico. */
    public List<FilmeMaisLocado> maisLocados(int limite) {
        Map<String, Long> contagem = locacoes.findAll().stream()
                .collect(Collectors.groupingBy(l -> l.getFilme().getTitulo(), Collectors.counting()));
        return contagem.entrySet().stream()
                .map(e -> new FilmeMaisLocado(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingLong(FilmeMaisLocado::totalLocacoes).reversed()
                        .thenComparing(FilmeMaisLocado::titulo))
                .limit(limite)
                .toList();
    }

    /** Faturamento (locacoes e multas) das locacoes iniciadas no periodo informado. */
    public Faturamento faturamento(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null || fim.isBefore(inicio)) {
            throw new RegraNegocioException("Periodo invalido: informe inicio e fim, com fim posterior ao inicio");
        }
        List<Locacao> lista = locacoes.findByDataLocacaoBetween(inicio, fim);
        BigDecimal valorLocacoes = lista.stream().map(Locacao::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal valorMultas = lista.stream().map(Locacao::getMulta)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new Faturamento(inicio, fim, lista.size(), valorLocacoes, valorMultas,
                valorLocacoes.add(valorMultas));
    }
}
