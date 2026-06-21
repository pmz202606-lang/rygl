package com.researchteam.config;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper; import com.researchteam.domain.UserEntity; import com.researchteam.infrastructure.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Value; import org.springframework.boot.ApplicationArguments; import org.springframework.boot.ApplicationRunner; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Component; import org.springframework.transaction.annotation.Transactional;
@Component public class AdminBootstrap implements ApplicationRunner {
 private final UserMapper users;private final PasswordEncoder encoder;private final String username;private final String password;
 public AdminBootstrap(UserMapper u,PasswordEncoder e,@Value("${app.bootstrap.admin-username}")String n,@Value("${app.bootstrap.admin-password}")String p){users=u;encoder=e;username=n;password=p;}
 @Override @Transactional public void run(ApplicationArguments args){if(users.selectCount(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername,username))>0)return;if(password==null||password.isBlank())throw new IllegalStateException("首次启动必须通过 ADMIN_INITIAL_PASSWORD 提供管理员密码");if(password.length()<12)throw new IllegalStateException("ADMIN_INITIAL_PASSWORD 至少 12 位");UserEntity u=new UserEntity();u.setUsername(username);u.setPasswordHash(encoder.encode(password));u.setDisplayName("系统管理员");u.setStatus("ACTIVE");u.setFailedAttempts(0);u.setDeleted(0);u.setVersion(0);users.insert(u);users.addRole(u.getId(),1001L,u.getId());}
}

