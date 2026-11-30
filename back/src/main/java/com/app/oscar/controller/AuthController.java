package com.app.oscar.controller;

import java.util.List;
import java.util.UUID;

import com.app.oscar.dto.LoginRequest;
import com.app.oscar.dto.LoginResponse;
import com.app.oscar.service.VotacaoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/auth", produces = MediaType.APPLICATION_JSON_VALUE)
public class AuthController {

    static final String SESSAO_VOTACAO = "sessaoVotacao";

    private final VotacaoService votacao;
    private final HttpSessionSecurityContextRepository contexts;

    public AuthController(VotacaoService votacao, HttpSessionSecurityContextRepository contexts) {
        this.votacao = votacao;
        this.contexts = contexts;
    }

    @PostMapping(path = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public LoginResponse login(@RequestBody LoginRequest pedido, HttpServletRequest request,
                               HttpServletResponse response) {
        String sessaoId = UUID.randomUUID().toString();
        int token = votacao.autenticar(pedido, sessaoId);
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }
        request.getSession().setAttribute(SESSAO_VOTACAO, sessaoId);
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(pedido.login(), null, List.of()));
        SecurityContextHolder.setContext(context);
        contexts.saveContext(context, request, response);
        return new LoginResponse(token);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        var handler = new SecurityContextLogoutHandler();
        handler.setSecurityContextRepository(contexts);
        handler.logout(request, response, SecurityContextHolder.getContext().getAuthentication());
    }
}
