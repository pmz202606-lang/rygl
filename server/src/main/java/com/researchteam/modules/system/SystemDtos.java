package com.researchteam.modules.system;
import jakarta.validation.constraints.*; import java.util.List;
public final class SystemDtos {
 private SystemDtos(){}
 public record CreateUserRequest(@NotBlank @Pattern(regexp="[A-Za-z0-9_.-]{3,64}",message="用户名格式不正确")String username,@NotBlank @Size(min=8,max=72,message="初始密码长度必须为8到72位")String initialPassword,@NotBlank @Size(max=100)String displayName,@NotEmpty List<Long> roleIds){}
 public record UserView(String id,String username,String displayName,String memberId,String status,List<String> roles,Integer version){}
 public record BindMemberRequest(Long memberId,@NotNull Integer version){}
 public record DataScopeUpdate(@NotBlank String resourceType,@Pattern(regexp="ALL|DIRECTION|GROUP|SELF|CUSTOM",message="数据范围不合法")String scopeType,Integer version){}
}
