package com.researchteam.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;

@Service
public class JwtService {
 private final SecretKey key; private final Duration accessTtl;
 public JwtService(@Value("${app.security.jwt-secret}") String secret,@Value("${app.security.access-ttl}") Duration ttl){
  if(secret==null||secret.getBytes(StandardCharsets.UTF_8).length<32) throw new IllegalStateException("JWT_SECRET 至少需要 32 字节");
  key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); accessTtl=ttl;
 }
 public String create(CurrentUser user){ Instant now=Instant.now(); return Jwts.builder().subject(Long.toString(user.userId())).claim("username",user.username()).claim("memberId",user.memberId()).claim("roles",user.roles()).claim("permissions",user.permissions()).issuedAt(Date.from(now)).expiration(Date.from(now.plus(accessTtl))).id(UUID.randomUUID().toString()).signWith(key).compact(); }
 public Jws<Claims> parse(String token){ return Jwts.parser().verifyWith(key).build().parseSignedClaims(token); }
 public Duration accessTtl(){return accessTtl;}
}

