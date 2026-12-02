package com.project.os_manager.auth;

import com.project.os_manager.auth.dto.AlteracaoPropriaSenhaRequest;
import com.project.os_manager.auth.dto.LoginRequest;
import com.project.os_manager.auth.dto.TokenResponse;
import com.project.os_manager.exception.RegraNegocioException;
import com.project.os_manager.usuario.Usuario;
import com.project.os_manager.usuario.UsuarioRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
public class AuthService {

    private static final String MENSAGEM_PADRAO = "E-mail ou Senha Inválidos";
    private static final int MAX_BYTES_SENHA = 72;

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private final String hashFicticio;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService){
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.hashFicticio = passwordEncoder.encode("senha-ficticia");
    }

    public TokenResponse login(LoginRequest request){
        if (request.senha().getBytes(StandardCharsets.UTF_8).length > 72){
            throw new BadCredentialsException(MENSAGEM_PADRAO);
        }

        String email = request.email().trim().toLowerCase();
        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);

        String hash = (usuario != null) ? usuario.getSenhaHash() : hashFicticio;
        boolean senhaConfere = passwordEncoder.matches(request.senha(), hash);

        if (usuario == null || !usuario.isAtivo() || !senhaConfere){
            throw new BadCredentialsException(MENSAGEM_PADRAO);
        }

        return jwtService.gerarToken(usuario);
    }

    @Transactional
    public void alterarPropriaSenha(String email, AlteracaoPropriaSenhaRequest request){
        Usuario usuario = usuarioRepository.findByEmail(email)
                .filter(Usuario::isAtivo)
                .orElseThrow(() -> new BadCredentialsException(MENSAGEM_PADRAO));

        if(excedeLimiteDeBytes(request.senhaAtual()) || !passwordEncoder.matches(request.senhaAtual(), usuario.getSenhaHash())){
            throw new RegraNegocioException("Senha Atual Incorreta");
        }
        if (excedeLimiteDeBytes(request.novaSenha())){
            throw new RegraNegocioException(
                    "A Nova Senha deve ter no máximo 72 bytes"
            );
        }
        if (request.novaSenha().equals(request.senhaAtual())){
            throw new RegraNegocioException(
                    "A Nova Senha deve ser diferente da Atual"
            );
        }
        usuario.setSenhaHash(passwordEncoder.encode(request.novaSenha()));
    }

    private boolean excedeLimiteDeBytes(String senha){
        return senha.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES_SENHA;
    }
}
