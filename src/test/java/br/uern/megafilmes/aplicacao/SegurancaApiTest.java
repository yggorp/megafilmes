package br.uern.megafilmes.aplicacao;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testeseguranca;MODE=MySQL;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class SegurancaApiTest {

    @Autowired MockMvc mvc;

    @Test
    void apiSemLoginRetorna401() throws Exception {
        mvc.perform(get("/api/filmes")).andExpect(status().isUnauthorized());
    }

    @Test
    void atendentePodeListarFilmes() throws Exception {
        mvc.perform(get("/api/filmes").with(user("atendente").roles("ATENDENTE")))
                .andExpect(status().isOk());
    }

    @Test
    void atendenteNaoAcessaRelatorios() throws Exception {
        mvc.perform(get("/api/relatorios/mais-locados").with(user("atendente").roles("ATENDENTE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminAcessaRelatorios() throws Exception {
        mvc.perform(get("/api/relatorios/mais-locados").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void atendenteNaoCadastraFilme() throws Exception {
        String json = "{\"titulo\":\"X\",\"genero\":\"Y\",\"anoLancamento\":2000,\"valorDiaria\":5,\"copiasTotal\":1}";
        mvc.perform(post("/api/filmes").with(user("atendente").roles("ATENDENTE"))
                .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isForbidden());
    }

    @Test
    void cadastroDeFilmeInvalidoRetornaMensagemDeValidacao() throws Exception {
        String json = "{\"titulo\":\"\",\"genero\":\"Y\",\"anoLancamento\":2000,\"valorDiaria\":5,\"copiasTotal\":1}";
        mvc.perform(post("/api/filmes").with(user("admin").roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }
}
