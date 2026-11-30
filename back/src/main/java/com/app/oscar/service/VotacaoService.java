package com.app.oscar.service;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Objects;
import java.util.Optional;

import com.app.oscar.dto.LoginRequest;
import com.app.oscar.dto.VotoRequest;
import com.app.oscar.dto.VotoResponse;
import com.app.oscar.entity.Usuario;
import com.app.oscar.entity.Voto;
import com.app.oscar.repository.UsuarioRepository;
import com.app.oscar.repository.VotoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class VotacaoService {

    private final UsuarioRepository usuarios;
    private final VotoRepository votos;
    private final PasswordEncoder senhas;
    private final SecureRandom random = new SecureRandom();
    private final String hashInexistente;

    public VotacaoService(UsuarioRepository usuarios, VotoRepository votos, PasswordEncoder senhas) {
        this.usuarios = usuarios;
        this.votos = votos;
        this.senhas = senhas;
        this.hashInexistente = senhas.encode("usuário inexistente");
    }

    @Transactional
    public int autenticar(LoginRequest pedido, String sessaoId) {
        if (vazio(pedido.login()) || pedido.login().length() > 255 || vazio(pedido.senha())
                || pedido.senha().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe um login e uma senha válidos.");
        }

        var usuario = usuarios.buscarPorLoginParaAtualizar(pedido.login());
        String hash = usuario.map(Usuario::getSenhaHash).orElse(hashInexistente);
        if (!senhas.matches(pedido.senha(), hash) || usuario.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login ou senha inválidos.");
        }

        var conta = usuario.get();
        int token = random.nextInt(101);
        if (Objects.equals(conta.getTokenVotacao(), token)) {
            token = (token + 1 + random.nextInt(100)) % 101;
        }
        conta.iniciarSessaoVotacao(token, sessaoId);
        return token;
    }

    @Transactional
    public VotoResponse confirmar(String login, String sessaoId, VotoRequest pedido) {
        var usuario = validarConfirmacao(usuarios.buscarPorLoginParaAtualizar(login), sessaoId, pedido);
        var voto = votos.save(new Voto(usuario, pedido.filmeId(), pedido.diretorId()));
        return new VotoResponse(voto.getFilmeId(), voto.getDiretorId());
    }

    @Transactional(readOnly = true)
    public void verificarConfirmacao(String login, String sessaoId, VotoRequest pedido) {
        validarConfirmacao(usuarios.findByLogin(login), sessaoId, pedido);
    }

    private Usuario validarConfirmacao(Optional<Usuario> conta, String sessaoId, VotoRequest pedido) {
        var usuario = conta
                .filter(usuarioAtual -> usuarioAtual.temSessaoVotacao(sessaoId))
                .orElseThrow(VotacaoService::sessaoInvalida);
        if (!Objects.equals(usuario.getTokenVotacao(), pedido.token())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token de votação inválido.");
        }
        if (votos.existsByUsuario_Id(usuario.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O usuário já confirmou seu voto.");
        }
        return usuario;
    }

    @Transactional(readOnly = true)
    public VotoResponse consultar(String login, String sessaoId) {
        var usuario = usuarios.findByLogin(login)
                .filter(conta -> conta.temSessaoVotacao(sessaoId))
                .orElseThrow(VotacaoService::sessaoInvalida);
        return votos.findByUsuario_Id(usuario.getId())
                .map(voto -> new VotoResponse(voto.getFilmeId(), voto.getDiretorId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Voto ainda não confirmado."));
    }

    private static ResponseStatusException sessaoInvalida() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sessão inválida ou expirada.");
    }

    private static boolean vazio(String valor) {
        return valor == null || valor.isBlank();
    }
}
