package com.researchteam.modules.auth;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.researchteam.common.BusinessException;
import com.researchteam.domain.UserEntity;
import com.researchteam.infrastructure.mapper.UserMapper;
import com.researchteam.security.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom; import java.time.*; import java.util.*; import java.util.concurrent.TimeUnit;

@Service
public class AuthService {
 private final UserMapper users; private final PasswordEncoder passwords; private final JwtService jwt; private final StringRedisTemplate redis; private final Duration refreshTtl; private final SecureRandom random=new SecureRandom();
 public AuthService(UserMapper users,PasswordEncoder passwords,JwtService jwt,StringRedisTemplate redis,@Value("${app.security.refresh-ttl}")Duration refreshTtl){this.users=users;this.passwords=passwords;this.jwt=jwt;this.redis=redis;this.refreshTtl=refreshTtl;}
 @Transactional public AuthDtos.TokenResponse login(AuthDtos.LoginRequest req){
  UserEntity u=users.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername,req.username()));
  if(u==null||!"ACTIVE".equals(u.getStatus())) throw invalid();
  if(u.getLockedUntil()!=null&&u.getLockedUntil().isAfter(LocalDateTime.now(ZoneOffset.UTC))) throw new BusinessException("ACCOUNT_LOCKED","账号暂时锁定，请稍后重试",HttpStatus.LOCKED);
  if(!passwords.matches(req.password(),u.getPasswordHash())){users.recordFailure(u.getId(),LocalDateTime.now(ZoneOffset.UTC).plusMinutes(15));throw invalid();}
  users.recordSuccess(u.getId()); return issue(u);
 }
 public AuthDtos.TokenResponse refresh(String token){
  String userId=redis.opsForValue().get("refresh:"+token);
  if(userId==null) throw new BusinessException("INVALID_REFRESH_TOKEN","刷新令牌无效或已过期",HttpStatus.UNAUTHORIZED);
  redis.delete("refresh:"+token); UserEntity u=users.selectById(Long.valueOf(userId));
  if(u==null||!"ACTIVE".equals(u.getStatus())) throw new BusinessException("INVALID_REFRESH_TOKEN","刷新令牌无效或已过期",HttpStatus.UNAUTHORIZED);
  return issue(u);
 }
 public void logout(String token){redis.delete("refresh:"+token);}
 public AuthDtos.MeResponse me(CurrentUser p){UserEntity u=users.selectById(p.userId());return new AuthDtos.MeResponse(Long.toString(p.userId()),p.username(),u.getDisplayName(),u.getMemberId()==null?null:Long.toString(u.getMemberId()),p.roles(),p.permissions(),new HashSet<>(users.findScopes(p.userId(),"MEMBER")));}
 private AuthDtos.TokenResponse issue(UserEntity u){Set<String> roles=new HashSet<>(users.findRoleCodes(u.getId()));Set<String> permissions=new HashSet<>(users.findPermissionCodes(u.getId()));CurrentUser p=new CurrentUser(u.getId(),u.getUsername(),u.getMemberId(),roles,permissions);String access=jwt.create(p);byte[] b=new byte[32];random.nextBytes(b);String refresh=Base64.getUrlEncoder().withoutPadding().encodeToString(b);redis.opsForValue().set("refresh:"+refresh,u.getId().toString(),refreshTtl.toSeconds(),TimeUnit.SECONDS);return new AuthDtos.TokenResponse(access,refresh,jwt.accessTtl().toSeconds(),"Bearer");}
 private BusinessException invalid(){return new BusinessException("INVALID_CREDENTIALS","用户名或密码错误",HttpStatus.UNAUTHORIZED);}
}

