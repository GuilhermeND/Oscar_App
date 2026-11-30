package com.app.oscar.service;

import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CatalogoService {

    private final RestClient client;
    private final String filmesUrl;
    private final String diretoresUrl;

    public CatalogoService(@Value("${oscar.catalogo.filmes}") String filmesUrl,
                          @Value("${oscar.catalogo.diretores}") String diretoresUrl) {
        var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
        var factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(4));
        this.client = RestClient.builder().requestFactory(factory).build();
        this.filmesUrl = filmesUrl;
        this.diretoresUrl = diretoresUrl;
    }

    public void validar(String filmeId, String diretorId) {
        validarIndicado(filmesUrl, filmeId, "Filme inválido.");
        validarIndicado(diretoresUrl, diretorId, "Diretor inválido.");
    }

    private void validarIndicado(String url, String id, String mensagem) {
        try {
            // Os arquivos da Academia podem ser servidos com um Content-Type genérico.
            String json = client.get().uri(url).retrieve().body(String.class);
            var indicados = tools.jackson.databind.json.JsonMapper.shared().readTree(json);
            if (!indicados.isArray()) {
                throw catalogoIndisponivel();
            }

            for (var indicado : indicados) {
                if (id.equals(indicado.path("id").asText())) {
                    return;
                }
            }
        } catch (RestClientException | tools.jackson.core.JacksonException | IllegalArgumentException ex) {
            throw catalogoIndisponivel();
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, mensagem);
    }

    private ResponseStatusException catalogoIndisponivel() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Catálogo de indicados indisponível.");
    }
}
