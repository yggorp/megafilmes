package br.uern.megafilmes.aplicacao;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
public class SessaoController {

    public record UsuarioLogado(String login, boolean admin) { }

    /** Informa ao front-end quem esta logado e se tem perfil de administrador. */
    @GetMapping
    public UsuarioLogado me(Authentication auth) {
        boolean admin = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
        return new UsuarioLogado(auth.getName(), admin);
    }
}
