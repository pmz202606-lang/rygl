package com.researchteam.security;

import com.researchteam.config.SecurityConfig;import com.researchteam.modules.system.*;
import com.researchteam.infrastructure.mapper.*;
import org.junit.jupiter.api.Test;import org.springframework.beans.factory.annotation.Autowired;import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;import org.springframework.context.annotation.Import;import org.springframework.boot.test.mock.mockito.MockBean;import org.springframework.http.MediaType;import org.springframework.test.web.servlet.MockMvc;
import java.time.Duration;import java.util.*;
import static org.mockito.Mockito.when;import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import({SecurityConfig.class,JwtAuthenticationFilter.class})
class SecurityAuthorizationTest {
 @Autowired MockMvc mvc; @MockBean SystemService service; @MockBean JwtService jwt;
 @MockBean UserMapper userMapper; @MockBean RoleMapper roleMapper; @MockBean PermissionMapper permissionMapper; @MockBean DataScopeMapper dataScopeMapper;
 @MockBean MemberMapper memberMapper; @MockBean OrganizationMapper organizationMapper;
 @Test void anonymousCannotListUsers() throws Exception{mvc.perform(get("/api/v1/users")).andExpect(status().isUnauthorized());}
 @Test void memberCannotListUsers() throws Exception{when(jwt.parse("member-token")).thenReturn(tokenFor(Set.of("MEMBER"),Set.of()));mvc.perform(get("/api/v1/users").header("Authorization","Bearer member-token").contentType(MediaType.APPLICATION_JSON)).andExpect(status().isForbidden());}
 @Test void authorizedAdminCanListUsers() throws Exception{when(jwt.parse("admin-token")).thenReturn(tokenFor(Set.of("SUPER_ADMIN"),Set.of("system:user:read")));when(service.users()).thenReturn(List.of());mvc.perform(get("/api/v1/users").header("Authorization","Bearer admin-token")).andExpect(status().isOk());}
 private io.jsonwebtoken.Jws<io.jsonwebtoken.Claims> tokenFor(Set<String> roles,Set<String> permissions){JwtService real=new JwtService("0123456789abcdef0123456789abcdef",Duration.ofMinutes(5));return real.parse(real.create(new CurrentUser(1,"test",null,roles,permissions)));}
}
