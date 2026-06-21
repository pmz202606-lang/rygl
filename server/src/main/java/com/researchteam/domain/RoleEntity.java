package com.researchteam.domain;
import com.baomidou.mybatisplus.annotation.*;
@TableName("sys_role")
public class RoleEntity {
 @TableId(type=IdType.ASSIGN_ID) private Long id; private String code; private String name; private String description; private Boolean builtIn; @TableLogic private Integer deleted; @Version private Integer version;
 public Long getId(){return id;} public String getCode(){return code;} public String getName(){return name;} public String getDescription(){return description;} public Boolean getBuiltIn(){return builtIn;}
}

