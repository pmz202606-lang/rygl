package com.researchteam.domain;
import com.baomidou.mybatisplus.annotation.*;
@TableName("data_scope_rule")
public class DataScopeEntity {
 @TableId(type=IdType.ASSIGN_ID) private Long id; private Long roleId; private String resourceType; private String scopeType; @TableLogic private Integer deleted; @Version private Integer version;
 public Long getId(){return id;} public Long getRoleId(){return roleId;} public String getResourceType(){return resourceType;} public String getScopeType(){return scopeType;}
 public Integer getVersion(){return version;} public void setId(Long v){id=v;} public void setRoleId(Long v){roleId=v;} public void setResourceType(String v){resourceType=v;} public void setScopeType(String v){scopeType=v;} public void setVersion(Integer v){version=v;}
}
