package com.researchteam.modules.auth;
import com.researchteam.common.ApiResponse; import com.researchteam.security.CurrentUser;
import jakarta.validation.Valid; import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/auth")
public class AuthController {
 private final AuthService auth; public AuthController(AuthService auth){this.auth=auth;}
 @PostMapping("/login") ApiResponse<AuthDtos.TokenResponse> login(@Valid @RequestBody AuthDtos.LoginRequest r){return ApiResponse.ok(auth.login(r));}
 @PostMapping("/refresh") ApiResponse<AuthDtos.TokenResponse> refresh(@Valid @RequestBody AuthDtos.RefreshRequest r){return ApiResponse.ok(auth.refresh(r.refreshToken()));}
 @PostMapping("/logout") ApiResponse<Void> logout(@Valid @RequestBody AuthDtos.RefreshRequest r){auth.logout(r.refreshToken());return ApiResponse.ok(null);}
 @GetMapping("/me") ApiResponse<AuthDtos.MeResponse> me(@AuthenticationPrincipal CurrentUser u){return ApiResponse.ok(auth.me(u));}
}

