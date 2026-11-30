package com.project.os_manager.auth;

import com.project.os_manager.auth.dto.TokenResponse;
import com.project.os_manager.config.JwtConfig;
import com.project.os_manager.usuario.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class JwtService {

    private final JwtEncoder encoder;
    private  final Clock clock;
    private final Duration expiracao;


    public JwtService(JwtEncoder encoder, Clock clock,
                      @Value("${os-manager.jwt.expiracao-minutos:60}") long expiracaoEmMinutos){
        this.encoder = encoder;
        this.clock = clock;
        this.expiracao = Duration.ofMinutes(expiracaoEmMinutos);
    }

    public TokenResponse gerarToken(Usuario usuario){
        Instant agora = Instant.now(clock);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(JwtConfig.EMISSOR)
                .subject(usuario.getEmail())
                .issuedAt(agora)
                .expiresAt(agora.plus(expiracao))
                .claim("uid", usuario.getId())
                .claim("nome", usuario.getNome())
                .claim("roles", List.of(usuario.getPerfil().name()))
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        return new TokenResponse(token, "Bearer", expiracao.toSeconds());
    }
}
