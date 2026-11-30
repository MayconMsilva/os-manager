package com.project.os_manager.usuario;


import com.project.os_manager.usuario.dto.UsuarioCriacaoRequest;
import com.project.os_manager.usuario.enums.PerfilUsuario;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AdminInicialInitializer implements ApplicationRunner {


    private final UsuarioRepository repository;
    private final UsuarioService service;
    private final String nome;
    private final String email;
    private final String senha;


    public AdminInicialInitializer(UsuarioRepository repository,
                                   UsuarioService service,
                                   @Value("${os-manager.admin.nome}") String nome,
                                   @Value("${os-manager.admin.email}") String email,
                                   @Value("${os-manager.admin.senha}") String senha){
        this.repository = repository;
        this.service = service;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(ApplicationArguments args){
        if (repository.count() > 0){
            return;
        }

        service.criar(new UsuarioCriacaoRequest(nome, email, senha, PerfilUsuario.ADMIN));
        log.info("Administrador Inicial criado: {}", email);
    }
}
