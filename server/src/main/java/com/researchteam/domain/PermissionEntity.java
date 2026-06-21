package com.researchteam.domain;
import com.baomidou.mybatisplus.annotation.*;
@TableName("sys_permission")
public class PermissionEntity {
 @TableId(type=IdType.ASSIGN_ID) private Long id; private Long parentId; private String code; private String name; private String type; private String path; private String method; private Integer sortOrder; @TableLogic private Integer deleted; @Version private Integer version;
 public Long getId(){return id;} public String getCode(){return code;} public String getName(){return name;} public String getType(){return type;} public String getPath(){return path;} public String getMethod(){return method;} public Integer getSortOrder(){return sortOrder;}
}

