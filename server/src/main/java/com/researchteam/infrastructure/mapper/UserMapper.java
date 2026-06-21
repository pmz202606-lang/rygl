package com.researchteam.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.researchteam.domain.UserEntity;
import org.apache.ibatis.annotations.*;
import java.time.LocalDateTime;
import java.util.List;

public interface UserMapper extends BaseMapper<UserEntity> {
 @Select("SELECT r.code FROM sys_role r JOIN sys_user_role ur ON ur.role_id=r.id WHERE ur.user_id=#{userId} AND r.deleted=0")
 List<String> findRoleCodes(long userId);
 @Select("SELECT DISTINCT p.code FROM sys_permission p JOIN sys_role_permission rp ON rp.permission_id=p.id JOIN sys_user_role ur ON ur.role_id=rp.role_id WHERE ur.user_id=#{userId} AND p.deleted=0")
 List<String> findPermissionCodes(long userId);
 @Select("SELECT DISTINCT ds.scope_type FROM data_scope_rule ds JOIN sys_user_role ur ON ur.role_id=ds.role_id WHERE ur.user_id=#{userId} AND ds.resource_type=#{resourceType} AND ds.deleted=0")
 List<String> findScopes(long userId, String resourceType);
 @Update("UPDATE sys_user SET failed_attempts=failed_attempts+1, locked_until=CASE WHEN failed_attempts+1>=5 THEN #{lockedUntil} ELSE locked_until END WHERE id=#{id}")
 int recordFailure(long id, LocalDateTime lockedUntil);
 @Update("UPDATE sys_user SET failed_attempts=0, locked_until=NULL, last_login_at=UTC_TIMESTAMP(3) WHERE id=#{id}")
 int recordSuccess(long id);
 @Insert("INSERT INTO sys_user_role(user_id,role_id,created_by) VALUES(#{userId},#{roleId},#{createdBy})")
 int addRole(long userId,long roleId,long createdBy);
 @Update("UPDATE sys_user SET deleted=1,member_id=NULL,version=version+1,updated_at=UTC_TIMESTAMP(3) WHERE id=#{id} AND version=#{version} AND deleted=0")
 int softDelete(long id,int version);
}
