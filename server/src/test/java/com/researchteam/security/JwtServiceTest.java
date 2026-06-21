package com.researchteam.security;
import org.junit.jupiter.api.Test;import java.time.Duration;import java.util.Set;import static org.assertj.core.api.Assertions.assertThat;
class JwtServiceTest {
 @Test void tokenRoundTripKeepsAuthorities(){JwtService jwt=new JwtService("0123456789abcdef0123456789abcdef",Duration.ofMinutes(15));CurrentUser u=new CurrentUser(42L,"tester",7L,Set.of("MEMBER"),Set.of("dashboard:read"));var claims=jwt.parse(jwt.create(u)).getPayload();assertThat(claims.getSubject()).isEqualTo("42");assertThat(claims.get("permissions",java.util.List.class)).contains("dashboard:read");}
}

