package com.project.os_manager.auth;


import com.project.os_manager.auth.dto.LoginRequest;
import com.project.os_manager.auth.dto.MeResponse;
import com.project.os_manager.auth.dto.TokenResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request){
        return authService.login(request);
    }


    public MeResponse me(@AuthenticationPrincipal Jwt jwt){
        Number uid = jwt.getClaim("uid");
        return new MeResponse(
                uid.longValue(),
                jwt.getClaimAsString("nome"),
                jwt.getSubject(),
                jwt.getClaimAsStringList("roles")
        );
    }
}
