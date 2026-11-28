package br.uern.megafilmes.negocio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.uern.megafilmes.persistencia.modelo.Cliente;
import br.uern.megafilmes.persistencia.repositorio.ClienteRepository;

@Service
public class ClienteService {

    private final ClienteRepository clientes;

    public ClienteService(ClienteRepository clientes) {
        this.clientes = clientes;
    }

    public List<Cliente> listar(String nome) {
        if (nome != null && !nome.isBlank()) {
            return clientes.findByNomeContainingIgnoreCase(nome.trim());
        }
        return clientes.findAll();
    }

    public Cliente buscar(Long id) {
        return clientes.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Cliente nao encontrado: " + id));
    }

    @Transactional
    public Cliente criar(Cliente novo) {
        novo.setId(null);
        if (clientes.existsByCpf(novo.getCpf())) {
            throw new RegraNegocioException("Ja existe um cliente com este CPF");
        }
        return clientes.save(novo);
    }

    @Transactional
    public Cliente atualizar(Long id, Cliente dados) {
        Cliente atual = buscar(id);
        if (!atual.getCpf().equals(dados.getCpf()) && clientes.existsByCpf(dados.getCpf())) {
            throw new RegraNegocioException("Ja existe um cliente com este CPF");
        }
        atual.setNome(dados.getNome());
        atual.setCpf(dados.getCpf());
        atual.setEmail(dados.getEmail());
        atual.setTelefone(dados.getTelefone());
        return clientes.save(atual);
    }

    @Transactional
    public void remover(Long id) {
        clientes.delete(buscar(id));
        clientes.flush(); // forca a verificacao de integridade dentro do metodo
    }
}
