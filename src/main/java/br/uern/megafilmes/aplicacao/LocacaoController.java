package br.uern.megafilmes.aplicacao;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.uern.megafilmes.negocio.LocacaoService;
import br.uern.megafilmes.persistencia.modelo.Locacao;
import br.uern.megafilmes.persistencia.modelo.Locacao.Status;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/locacoes")
public class LocacaoController {

    public record LocacaoRequest(
            @NotNull(message = "Informe o cliente") Long clienteId,
            @NotNull(message = "Informe o filme") Long filmeId,
            @Min(value = 1, message = "Minimo de 1 dia") @Max(value = 30, message = "Maximo de 30 dias") int dias) { }

    private final LocacaoService service;

    public LocacaoController(LocacaoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Locacao> listar(@RequestParam(required = false) Status status,
                                @RequestParam(required = false) Long clienteId) {
        return service.listar(status, clienteId);
    }

    @GetMapping("/atrasadas")
    public List<Locacao> atrasadas() {
        return service.atrasadas();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Locacao locar(@Valid @RequestBody LocacaoRequest req) {
        return service.locar(req.clienteId(), req.filmeId(), req.dias());
    }

    @PostMapping("/{id}/devolucao")
    public Locacao devolver(@PathVariable Long id) {
        return service.devolver(id);
    }
}
