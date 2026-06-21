package com.researchteam.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.*; import jakarta.servlet.http.*;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException; import java.util.*;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
 private final JwtService jwt; public JwtAuthenticationFilter(JwtService jwt){this.jwt=jwt;}
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain) throws ServletException,IOException {
  String h=req.getHeader(HttpHeaders.AUTHORIZATION);
  if(h!=null&&h.startsWith("Bearer ")) try {
   Claims c=jwt.parse(h.substring(7)).getPayload();
   Set<String> roles=new HashSet<>(c.get("roles",List.class)); Set<String> perms=new HashSet<>(c.get("permissions",List.class));
   List<SimpleGrantedAuthority> authorities=new ArrayList<>(); roles.forEach(v->authorities.add(new SimpleGrantedAuthority("ROLE_"+v))); perms.forEach(v->authorities.add(new SimpleGrantedAuthority(v)));
   Long memberId=c.get("memberId",Long.class); CurrentUser u=new CurrentUser(Long.parseLong(c.getSubject()),c.get("username",String.class),memberId,roles,perms);
   SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(u,null,authorities));
  } catch(JwtException|IllegalArgumentException ignored){ SecurityContextHolder.clearContext(); }
  chain.doFilter(req,res);
 }
}
