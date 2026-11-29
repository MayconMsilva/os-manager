package com.project.os_manager.config;


import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
public class JwtConfig {


    public static final String EMISSOR = "os-manager";

    @Bean
    public JwtEncoder jwtEncoder(@Value("${os-manager.jwt.secret}") String secret){
        return new NimbusJwtEncoder(new ImmutableSecret<>(criarChave(secret)));
    }

    @Bean
    public JwtDecoder jwtDecoder(@Value("${os-manager.jwt.secret}") String secret){
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(criarChave(secret))
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(EMISSOR));
        return decoder;
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter(){
        JwtGrantedAuthoritiesConverter autoridades = new JwtGrantedAuthoritiesConverter();
        autoridades.setAuthoritiesClaimName("roles");
        autoridades.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(autoridades);
        return conversor;
    }

    private static SecretKey criarChave(String secret){
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32){
            throw new IllegalArgumentException("A Chave JWT (os-manager.jwt.secret) deve ter pelo menos 32 bytes");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }
}
