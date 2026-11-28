package br.uern.megafilmes.negocio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.uern.megafilmes.persistencia.modelo.Filme;
import br.uern.megafilmes.persistencia.repositorio.FilmeRepository;

@Service
public class FilmeService {

    private final FilmeRepository filmes;

    public FilmeService(FilmeRepository filmes) {
        this.filmes = filmes;
    }

    public List<Filme> listar(String titulo, String genero) {
        if (titulo != null && !titulo.isBlank()) {
            return filmes.findByTituloContainingIgnoreCase(titulo.trim());
        }
        if (genero != null && !genero.isBlank()) {
            return filmes.findByGeneroIgnoreCase(genero.trim());
        }
        return filmes.findAll();
    }

    public Filme buscar(Long id) {
        return filmes.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Filme nao encontrado: " + id));
    }

    @Transactional
    public Filme criar(Filme novo) {
        novo.setId(null);
        novo.setCopiasDisponiveis(novo.getCopiasTotal());
        return filmes.save(novo);
    }

    @Transactional
    public Filme atualizar(Long id, Filme dados) {
        Filme atual = buscar(id);
        int emUso = atual.getCopiasTotal() - atual.getCopiasDisponiveis();
        if (dados.getCopiasTotal() < emUso) {
            throw new RegraNegocioException(
                    "O total de copias nao pode ser menor que as " + emUso + " copias atualmente alugadas");
        }
        atual.setTitulo(dados.getTitulo());
        atual.setGenero(dados.getGenero());
        atual.setAnoLancamento(dados.getAnoLancamento());
        atual.setValorDiaria(dados.getValorDiaria());
        atual.setCopiasTotal(dados.getCopiasTotal());
        atual.setCopiasDisponiveis(dados.getCopiasTotal() - emUso);
        return filmes.save(atual);
    }

    @Transactional
    public void remover(Long id) {
        filmes.delete(buscar(id));
        filmes.flush(); // forca a verificacao de integridade dentro do metodo
    }
}
