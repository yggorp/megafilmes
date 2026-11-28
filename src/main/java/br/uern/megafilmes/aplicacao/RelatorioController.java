package br.uern.megafilmes.aplicacao;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.uern.megafilmes.negocio.RelatorioService;
import br.uern.megafilmes.negocio.RelatorioService.Faturamento;
import br.uern.megafilmes.negocio.RelatorioService.FilmeMaisLocado;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {

    private final RelatorioService service;

    public RelatorioController(RelatorioService service) {
        this.service = service;
    }

    @GetMapping("/mais-locados")
    public List<FilmeMaisLocado> maisLocados(@RequestParam(defaultValue = "5") int limite) {
        return service.maisLocados(limite);
    }

    @GetMapping("/faturamento")
    public Faturamento faturamento(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return service.faturamento(inicio, fim);
    }
}
