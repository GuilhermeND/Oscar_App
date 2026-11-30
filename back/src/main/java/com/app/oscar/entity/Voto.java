package com.app.oscar.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "votos")
public class Voto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true, updatable = false)
    private Usuario usuario;

    @Column(name = "filme_id", nullable = false, updatable = false)
    private String filmeId;

    @Column(name = "diretor_id", nullable = false, updatable = false)
    private String diretorId;

    protected Voto() {
    }

    public Voto(Usuario usuario, String filmeId, String diretorId) {
        this.usuario = usuario;
        this.filmeId = filmeId;
        this.diretorId = diretorId;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getFilmeId() {
        return filmeId;
    }

    public String getDiretorId() {
        return diretorId;
    }
}
