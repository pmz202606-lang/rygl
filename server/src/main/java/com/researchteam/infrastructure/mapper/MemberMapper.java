package com.researchteam.infrastructure.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.researchteam.domain.MemberEntity;
import org.apache.ibatis.annotations.*;
import java.time.LocalDateTime;
import java.util.*;
public interface MemberMapper extends BaseMapper<MemberEntity> {
 @Select("SELECT (SELECT COUNT(*) FROM team_organization WHERE leader_member_id=#{memberId})+(SELECT COUNT(*) FROM research_direction WHERE leader_member_id=#{memberId} AND deleted=0)+(SELECT COUNT(*) FROM research_group WHERE leader_member_id=#{memberId} AND deleted=0)+(SELECT COUNT(*) FROM sys_user WHERE member_id=#{memberId} AND deleted=0)") int protectedReferenceCount(long memberId);
 @Select("SELECT direction_id FROM member WHERE id=#{memberId} AND deleted=0") Long directionOf(long memberId);
 @Select("SELECT group_id FROM member WHERE id=#{memberId} AND deleted=0") Long groupOf(long memberId);
 @Update("UPDATE member_org_assignment SET effective_to=#{time},updated_by=#{actor},version=version+1 WHERE member_id=#{memberId} AND effective_to IS NULL AND deleted=0") int closeAssignment(long memberId, LocalDateTime time,long actor);
 @Insert("INSERT INTO member_org_assignment(id,member_id,direction_id,group_id,responsibility,effective_from,reason,created_by) VALUES(#{id},#{memberId},#{directionId},#{groupId},#{responsibility},#{time},#{reason},#{actor})") int addAssignment(long id,long memberId,Long directionId,Long groupId,String responsibility,LocalDateTime time,String reason,long actor);
 @Insert("INSERT INTO org_change_log(id,member_id,before_summary,after_summary,reason,operator_user_id) VALUES(#{id},#{memberId},#{beforeSummary},#{afterSummary},#{reason},#{actor})") int logAssignment(long id,long memberId,String beforeSummary,String afterSummary,String reason,long actor);
 @Insert("INSERT INTO sensitive_access_log(id,operator_user_id,member_id,field_names,reason,ip_address,result) VALUES(#{id},#{actor},#{memberId},#{fields},#{reason},#{ip},'SUCCESS')") int logSensitive(long id,long actor,long memberId,String fields,String reason,String ip);
 @Select("SELECT id,before_summary beforeSummary,after_summary afterSummary,reason,operator_user_id operatorUserId,created_at createdAt FROM org_change_log WHERE member_id=#{memberId} ORDER BY created_at DESC") List<Map<String,Object>> assignmentHistory(long memberId);
 @Select("SELECT resource_id FROM data_grant WHERE subject_type='USER' AND subject_id=#{userId} AND resource_type='MEMBER' AND deleted=0 AND (valid_from IS NULL OR valid_from<=UTC_TIMESTAMP(3)) AND (valid_to IS NULL OR valid_to>UTC_TIMESTAMP(3))") List<Long> grantedMemberIds(long userId);
}
