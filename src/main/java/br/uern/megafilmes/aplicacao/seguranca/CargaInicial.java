package br.uern.megafilmes.aplicacao.seguranca;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.uern.megafilmes.persistencia.modelo.Cliente;
import br.uern.megafilmes.persistencia.modelo.Filme;
import br.uern.megafilmes.persistencia.modelo.Usuario;
import br.uern.megafilmes.persistencia.modelo.Usuario.Perfil;
import br.uern.megafilmes.persistencia.repositorio.ClienteRepository;
import br.uern.megafilmes.persistencia.repositorio.FilmeRepository;
import br.uern.megafilmes.persistencia.repositorio.UsuarioRepository;

/** Popula usuarios e dados de exemplo na primeira execucao (banco vazio). */
@Configuration
public class CargaInicial {

    @Bean
    CommandLineRunner popularBanco(UsuarioRepository usuarios, FilmeRepository filmes,
                                   ClienteRepository clientes, PasswordEncoder encoder) {
        return args -> {
            if (usuarios.count() == 0) {
                usuarios.save(new Usuario("admin", encoder.encode("admin123"), Perfil.ADMIN));
                usuarios.save(new Usuario("atendente", encoder.encode("atend123"), Perfil.ATENDENTE));
            }
            if (filmes.count() == 0) {
                filmes.save(filme("Matrix", "Ficcao", 1999, "6.00", 3));
                filmes.save(filme("O Poderoso Chefao", "Drama", 1972, "5.00", 2));
                filmes.save(filme("Interestelar", "Ficcao", 2014, "7.50", 4));
                filmes.save(filme("Cidade de Deus", "Drama", 2002, "5.50", 2));
                filmes.save(filme("Toy Story", "Animacao", 1995, "4.50", 3));
                filmes.save(filme("Mad Max: Estrada da Furia", "Acao", 2015, "7.00", 2));
            }
            if (clientes.count() == 0) {
                Cliente c = new Cliente();
                c.setNome("Maria da Silva");
                c.setCpf("12345678901");
                c.setEmail("maria@exemplo.com");
                c.setTelefone("84999990000");
                clientes.save(c);
            }
        };
    }

    private Filme filme(String titulo, String genero, int ano, String diaria, int copias) {
        Filme f = new Filme();
        f.setTitulo(titulo);
        f.setGenero(genero);
        f.setAnoLancamento(ano);
        f.setValorDiaria(new BigDecimal(diaria));
        f.setCopiasTotal(copias);
        f.setCopiasDisponiveis(copias);
        return f;
    }
}
