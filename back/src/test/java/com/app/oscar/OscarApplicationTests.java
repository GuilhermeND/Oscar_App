package com.app.oscar;

import com.app.oscar.service.CatalogoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.json.JsonMapper;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("demo")
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:oscar-tests",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "OSCAR_DEMO_PASSWORD=senha-teste"
})
class OscarApplicationTests {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private CatalogoService catalogo;

    private MockMvc mvc;

    @BeforeEach
    void configurarMvc() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void confirmaVotoUmaVezEPermiteConsultarAposNovoLogin() throws Exception {
        mvc.perform(get("/api/votos")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"demo1\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized());

        var login = login("demo1");
        mvc.perform(get("/api/votos").session(login.sessao())).andExpect(status().isNotFound());
        votar(login.sessao(), (login.token() + 1) % 101).andExpect(status().isBadRequest());
        votar(login.sessao(), login.token()).andExpect(status().isCreated());
        votar(login.sessao(), login.token()).andExpect(status().isConflict());

        var novoLogin = login("demo1");
        mvc.perform(get("/api/votos").session(login.sessao())).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/votos").session(novoLogin.sessao()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.filmeId").value("10"))
                .andExpect(jsonPath("$.diretorId").value("15"));
        mvc.perform(post("/api/auth/logout").session(novoLogin.sessao())).andExpect(status().isNoContent());
    }

    @Test
    void disponibilizaContaComVotoPreCadastrado() throws Exception {
        var login = login("demo5");
        mvc.perform(get("/api/votos").session(login.sessao()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.filmeId").value("1"));
    }

    private org.springframework.test.web.servlet.ResultActions votar(MockHttpSession sessao, int token) throws Exception {
        return mvc.perform(post("/api/votos").session(sessao).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"filmeId":"10","diretorId":"15","token":%d}
                        """.formatted(token)));
    }

    private Login login(String usuario) throws Exception {
        var resultado = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"login":"%s","senha":"senha-teste"}
                                """.formatted(usuario)))
                .andExpect(status().isOk()).andReturn();
        var json = JsonMapper.shared().readTree(resultado.getResponse().getContentAsString());
        return new Login((MockHttpSession) resultado.getRequest().getSession(false), json.required("token").asInt());
    }

    private record Login(MockHttpSession sessao, int token) {
    }
}
