package com.app.oscar.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String login;

    @Column(name = "senha_hash", nullable = false)
    private String senhaHash;

    @Column(name = "token_votacao")
    private Integer tokenVotacao;

    @Column(name = "sessao_votacao", length = 36)
    private String sessaoVotacao;

    protected Usuario() {
    }

    public Usuario(String login, String senhaHash) {
        this.login = login;
        this.senhaHash = senhaHash;
    }

    public Long getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public Integer getTokenVotacao() {
        return tokenVotacao;
    }

    public void iniciarSessaoVotacao(int token, String sessaoId) {
        if (token < 0 || token > 100) {
            throw new IllegalArgumentException("O token deve estar entre 0 e 100.");
        }
        this.tokenVotacao = token;
        this.sessaoVotacao = sessaoId;
    }

    public boolean temSessaoVotacao(String sessaoId) {
        return sessaoId != null && sessaoId.equals(sessaoVotacao);
    }
}
