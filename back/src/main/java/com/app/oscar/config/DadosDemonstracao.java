package com.app.oscar.config;

import com.app.oscar.entity.Usuario;
import com.app.oscar.entity.Voto;
import com.app.oscar.repository.UsuarioRepository;
import com.app.oscar.repository.VotoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("demo")
public class DadosDemonstracao implements ApplicationRunner {

    private final UsuarioRepository usuarios;
    private final VotoRepository votos;
    private final PasswordEncoder senhas;
    private final String senha;
    private final String filmeId;
    private final String diretorId;

    public DadosDemonstracao(UsuarioRepository usuarios, VotoRepository votos, PasswordEncoder senhas,
                             @Value("${OSCAR_DEMO_PASSWORD}") String senha,
                             @Value("${OSCAR_DEMO_FILME_ID:1}") String filmeId,
                             @Value("${OSCAR_DEMO_DIRETOR_ID:1}") String diretorId) {
        this.usuarios = usuarios;
        this.votos = votos;
        this.senhas = senhas;
        this.senha = senha;
        this.filmeId = filmeId;
        this.diretorId = diretorId;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (String login : new String[]{"demo1", "demo2", "demo3", "demo4"}) {
            cadastrar(login);
        }
        var usuario = cadastrar("demo5");
        if (!votos.existsByUsuario_Id(usuario.getId())) {
            votos.save(new Voto(usuario, filmeId, diretorId));
        }
    }

    private Usuario cadastrar(String login) {
        return usuarios.findByLogin(login)
                .orElseGet(() -> usuarios.save(new Usuario(login, senhas.encode(senha))));
    }
}
