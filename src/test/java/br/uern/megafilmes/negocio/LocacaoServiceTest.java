package br.uern.megafilmes.negocio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import br.uern.megafilmes.persistencia.modelo.Cliente;
import br.uern.megafilmes.persistencia.modelo.Filme;
import br.uern.megafilmes.persistencia.modelo.Locacao;
import br.uern.megafilmes.persistencia.modelo.Locacao.Status;
import br.uern.megafilmes.persistencia.repositorio.ClienteRepository;
import br.uern.megafilmes.persistencia.repositorio.FilmeRepository;
import br.uern.megafilmes.persistencia.repositorio.LocacaoRepository;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testelocacao;MODE=MySQL;DB_CLOSE_DELAY=-1")
class LocacaoServiceTest {

    @Autowired LocacaoService service;
    @Autowired FilmeRepository filmes;
    @Autowired ClienteRepository clientes;
    @Autowired LocacaoRepository locacoes;

    private Filme novoFilme(int copias) {
        Filme f = new Filme();
        f.setTitulo("Filme " + UUID.randomUUID());
        f.setGenero("Teste");
        f.setAnoLancamento(2020);
        f.setValorDiaria(new BigDecimal("10.00"));
        f.setCopiasTotal(copias);
        f.setCopiasDisponiveis(copias);
        return filmes.save(f);
    }

    private Cliente novoCliente() {
        Cliente c = new Cliente();
        c.setNome("Cliente de teste");
        String digitos = String.valueOf(Math.abs(UUID.randomUUID().getMostSignificantBits()));
        c.setCpf((digitos + "00000000000").substring(0, 11));
        return clientes.save(c);
    }

    @Test
    void locarCalculaValorEReduzEstoque() {
        Filme filme = novoFilme(2);
        Cliente cliente = novoCliente();

        Locacao l = service.locar(cliente.getId(), filme.getId(), 3);

        assertEquals(0, new BigDecimal("30.00").compareTo(l.getValorTotal()));
        assertEquals(Status.ABERTA, l.getStatus());
        assertEquals(LocalDate.now().plusDays(3), l.getDataPrevistaDevolucao());
        assertEquals(1, filmes.findById(filme.getId()).orElseThrow().getCopiasDisponiveis());
    }

    @Test
    void locarSemCopiasDisponiveisFalha() {
        Filme filme = novoFilme(1);
        Cliente cliente = novoCliente();
        service.locar(cliente.getId(), filme.getId(), 1);

        assertThrows(RegraNegocioException.class,
                () -> service.locar(cliente.getId(), filme.getId(), 1));
    }

    @Test
    void locarComPrazoInvalidoFalha() {
        Filme filme = novoFilme(1);
        Cliente cliente = novoCliente();

        assertThrows(RegraNegocioException.class, () -> service.locar(cliente.getId(), filme.getId(), 0));
        assertThrows(RegraNegocioException.class, () -> service.locar(cliente.getId(), filme.getId(), 31));
    }

    @Test
    void devolucaoNoPrazoNaoGeraMultaERestauraEstoque() {
        Filme filme = novoFilme(1);
        Cliente cliente = novoCliente();
        Locacao l = service.locar(cliente.getId(), filme.getId(), 2);

        Locacao devolvida = service.devolver(l.getId());

        assertEquals(Status.DEVOLVIDA, devolvida.getStatus());
        assertEquals(0, BigDecimal.ZERO.compareTo(devolvida.getMulta()));
        assertEquals(1, filmes.findById(filme.getId()).orElseThrow().getCopiasDisponiveis());
    }

    @Test
    void devolucaoEmAtrasoCobraMetadeDaDiariaPorDia() {
        Filme filme = novoFilme(1);
        filme.setCopiasDisponiveis(0);
        filmes.save(filme);
        Cliente cliente = novoCliente();

        // locacao feita ha 5 dias, com devolucao prevista ha 2 dias (2 dias de atraso)
        Locacao l = new Locacao();
        l.setCliente(cliente);
        l.setFilme(filme);
        l.setDataLocacao(LocalDate.now().minusDays(5));
        l.setDataPrevistaDevolucao(LocalDate.now().minusDays(2));
        l.setValorTotal(new BigDecimal("30.00"));
        l = locacoes.save(l);

        Locacao devolvida = service.devolver(l.getId());

        // 2 dias x (10,00 x 50%) = 10,00
        assertEquals(0, new BigDecimal("10.00").compareTo(devolvida.getMulta()));
    }

    @Test
    void devolverDuasVezesFalha() {
        Filme filme = novoFilme(1);
        Cliente cliente = novoCliente();
        Locacao l = service.locar(cliente.getId(), filme.getId(), 1);
        service.devolver(l.getId());

        assertThrows(RegraNegocioException.class, () -> service.devolver(l.getId()));
    }
}
