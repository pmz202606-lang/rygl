package com.researchteam.modules.member;
import jakarta.validation.constraints.*;import java.time.LocalDate;import java.util.*;
public final class MemberDtos {private MemberDtos(){}
 public record Upsert(@NotBlank @Pattern(regexp="(?:[1-9]|[1-9]\\d|[1-9]\\d{2}|1000)",message="系统编号必须为1至1000") String systemNo,@Size(max=64)String academicNo,@NotBlank String name,@Pattern(regexp="MALE|FEMALE|OTHER")String gender,@Pattern(regexp="MASTER|DOCTOR|TEACHER")String memberType,@Pattern(regexp="EMPLOYED|ENROLLED|GRADUATED|JOINT|EXTERNAL")String status,Long directionId,Long groupId,@NotNull LocalDate joinDate,LocalDate leaveDate,@Size(max=30)String phone,@Email String email,@Size(max=500)String address,@Size(max=1000)String remark,String idCardNo,String bankCardNo,Integer version,Map<String,Object> profile){}
 public record Query(String keyword,String memberType,String status,Long directionId,Long groupId,@Min(1)Integer page,@Min(1)@Max(100)Integer size){}
 public record View(String id,String systemNo,String academicNo,String name,String avatarUrl,String gender,String memberType,String status,String directionId,String groupId,LocalDate joinDate,LocalDate leaveDate,String phone,String email,String address,String remark,String idCardNo,String bankCardNo,boolean sensitiveVisible,Integer version,Map<String,Object> profile){}
 public record PageResult(List<View> items,long page,long size,long total,long pages){}
 public record Assignment(Long directionId,Long groupId,@Pattern(regexp="TEAM_LEADER|DIRECTION_LEADER|GROUP_LEADER|MEMBER")String responsibility,@NotBlank @Size(max=500)String reason,Integer version){}
 public record Reveal(@NotBlank @Size(min=5,max=500)String reason,@NotEmpty Set<@Pattern(regexp="idCardNo|bankCardNo")String> fields){}
 public record ExportRequest(List<String> ids){}
}
