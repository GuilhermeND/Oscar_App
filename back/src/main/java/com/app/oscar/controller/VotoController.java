package com.app.oscar.controller;

import java.security.Principal;

import com.app.oscar.dto.VotoRequest;
import com.app.oscar.dto.VotoResponse;
import com.app.oscar.service.CatalogoService;
import com.app.oscar.service.VotacaoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(path = "/api/votos", produces = MediaType.APPLICATION_JSON_VALUE)
public class VotoController {

    private final VotacaoService votacao;
    private final CatalogoService catalogo;

    public VotoController(VotacaoService votacao, CatalogoService catalogo) {
        this.votacao = votacao;
        this.catalogo = catalogo;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public VotoResponse registrar(@RequestBody VotoRequest pedido, Principal principal, HttpSession sessao) {
        if (idInvalido(pedido.filmeId()) || idInvalido(pedido.diretorId()) || pedido.token() == null
                || pedido.token() < 0 || pedido.token() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe os dois indicados e um token de 0 a 100.");
        }
        String sessaoId = (String) sessao.getAttribute(AuthController.SESSAO_VOTACAO);
        votacao.verificarConfirmacao(principal.getName(), sessaoId, pedido);
        catalogo.validar(pedido.filmeId(), pedido.diretorId());
        return votacao.confirmar(principal.getName(), sessaoId, pedido);
    }

    @GetMapping
    public VotoResponse consultar(Principal principal, HttpSession sessao) {
        return votacao.consultar(principal.getName(), (String) sessao.getAttribute(AuthController.SESSAO_VOTACAO));
    }

    private boolean idInvalido(String id) {
        return id == null || id.isBlank() || id.length() > 255;
    }
}
