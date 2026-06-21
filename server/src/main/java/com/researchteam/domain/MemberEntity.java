package com.researchteam.domain;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDate;

@TableName("member")
public class MemberEntity {
 @TableId(type=IdType.ASSIGN_ID) private Long id;
 private String systemNo; private String academicNo; private String name; private String gender; private Long avatarFileId;
 private String memberType; private String status; private Long directionId; private Long groupId;
 private LocalDate joinDate; private LocalDate leaveDate; private String phone; private String email;
 private String address; private String remark; private String idCardCiphertext; private String bankCardCiphertext;
 @TableLogic private Integer deleted; @Version private Integer version;
 public Long getId(){return id;} public void setId(Long v){id=v;} public String getSystemNo(){return systemNo;} public void setSystemNo(String v){systemNo=v;}
 public String getAcademicNo(){return academicNo;} public void setAcademicNo(String v){academicNo=v;}
 public String getName(){return name;} public void setName(String v){name=v;} public String getGender(){return gender;} public void setGender(String v){gender=v;}
 public Long getAvatarFileId(){return avatarFileId;} public void setAvatarFileId(Long v){avatarFileId=v;} public String getMemberType(){return memberType;} public void setMemberType(String v){memberType=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;} public Long getDirectionId(){return directionId;} public void setDirectionId(Long v){directionId=v;}
 public Long getGroupId(){return groupId;} public void setGroupId(Long v){groupId=v;} public LocalDate getJoinDate(){return joinDate;} public void setJoinDate(LocalDate v){joinDate=v;}
 public LocalDate getLeaveDate(){return leaveDate;} public void setLeaveDate(LocalDate v){leaveDate=v;} public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;} public String getAddress(){return address;} public void setAddress(String v){address=v;}
 public String getRemark(){return remark;} public void setRemark(String v){remark=v;} public String getIdCardCiphertext(){return idCardCiphertext;} public void setIdCardCiphertext(String v){idCardCiphertext=v;}
 public String getBankCardCiphertext(){return bankCardCiphertext;} public void setBankCardCiphertext(String v){bankCardCiphertext=v;} public Integer getDeleted(){return deleted;} public void setDeleted(Integer v){deleted=v;}
 public Integer getVersion(){return version;} public void setVersion(Integer v){version=v;}
}
