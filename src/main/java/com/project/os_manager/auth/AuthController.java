package com.project.os_manager.auth;


import com.project.os_manager.auth.dto.AlteracaoPropriaSenhaRequest;
import com.project.os_manager.auth.dto.LoginRequest;
import com.project.os_manager.auth.dto.MeResponse;
import com.project.os_manager.auth.dto.TokenResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request){
        return authService.login(request);
    }

    @GetMapping("/me")
    public MeResponse me(@AuthenticationPrincipal Jwt jwt){
        Number uid = jwt.getClaim("uid");
        return new MeResponse(
                uid.longValue(),
                jwt.getClaimAsString("nome"),
                jwt.getSubject(),
                jwt.getClaimAsStringList("roles")
        );
    }

    @PatchMapping("/me/senha")
    public ResponseEntity<Void> alterarPropriaSenha(@AuthenticationPrincipal Jwt jwt,
                                                    @Valid @RequestBody AlteracaoPropriaSenhaRequest request){
        authService.alterarPropriaSenha(jwt.getSubject(), request);
        return ResponseEntity.noContent().build();

    }
}
