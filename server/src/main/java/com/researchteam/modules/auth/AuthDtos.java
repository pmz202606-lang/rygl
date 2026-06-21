package com.researchteam.modules.auth;
import jakarta.validation.constraints.*;
import java.util.Set;
public final class AuthDtos {
 private AuthDtos(){}
 public record LoginRequest(@NotBlank(message="用户名不能为空") String username,@NotBlank(message="密码不能为空") String password){}
 public record RefreshRequest(@NotBlank(message="刷新令牌不能为空") String refreshToken){}
 public record TokenResponse(String accessToken,String refreshToken,long expiresIn,String tokenType){}
 public record MeResponse(String id,String username,String displayName,String memberId,Set<String> roles,Set<String> permissions,Set<String> memberDataScopes){}
}

