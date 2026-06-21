package com.researchteam.domain;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

@TableName("sys_user")
public class UserEntity {
    @TableId(type = IdType.ASSIGN_ID) private Long id;
    private String username;
    private String passwordHash;
    private String displayName;
    private Long memberId;
    private String status;
    private Integer failedAttempts;
    private LocalDateTime lockedUntil;
    private LocalDateTime lastLoginAt;
    @TableLogic private Integer deleted;
    @Version private Integer version;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getUsername(){return username;} public void setUsername(String v){username=v;}
    public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String v){passwordHash=v;}
    public String getDisplayName(){return displayName;} public void setDisplayName(String v){displayName=v;}
    public Long getMemberId(){return memberId;} public void setMemberId(Long v){memberId=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Integer getFailedAttempts(){return failedAttempts;} public void setFailedAttempts(Integer v){failedAttempts=v;}
    public LocalDateTime getLockedUntil(){return lockedUntil;} public void setLockedUntil(LocalDateTime v){lockedUntil=v;}
    public LocalDateTime getLastLoginAt(){return lastLoginAt;} public void setLastLoginAt(LocalDateTime v){lastLoginAt=v;}
    public Integer getDeleted(){return deleted;} public void setDeleted(Integer v){deleted=v;}
    public Integer getVersion(){return version;} public void setVersion(Integer v){version=v;}
}

