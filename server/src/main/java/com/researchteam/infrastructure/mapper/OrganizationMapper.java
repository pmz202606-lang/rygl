package com.researchteam.infrastructure.mapper;
import org.apache.ibatis.annotations.*;import java.util.*;
public interface OrganizationMapper {
 @Select("SELECT d.id,d.code,d.name,d.leader_member_id leaderMemberId,d.leader_type leaderType,d.description,d.status,d.sort_order sortOrder,d.version,COALESCE(a.enabled,0) sensitiveAuthorized FROM research_direction d LEFT JOIN direction_sensitive_authorization a ON a.direction_id=d.id WHERE d.deleted=0 ORDER BY d.sort_order,d.id") List<Map<String,Object>> directions();
 @Select("SELECT id,direction_id directionId,code,name,leader_member_id leaderMemberId,description,status,version FROM research_group WHERE deleted=0 ORDER BY name") List<Map<String,Object>> groups();
 @Select("SELECT direction_id FROM research_group WHERE id=#{id} AND deleted=0") Long groupDirection(long id);
 @Select("SELECT COUNT(*) FROM research_direction WHERE id=#{id} AND deleted=0") int directionExists(long id);
 @Select("SELECT leader_member_id FROM team_organization WHERE id=1") Long teamLeaderMemberId();
 @Select("SELECT version FROM team_organization WHERE id=1") int teamVersion();
 @Select("SELECT COUNT(*) FROM team_organization WHERE id=1 AND leader_member_id=#{memberId}") int isTeamLeader(long memberId);
 @Select("SELECT COUNT(*) FROM research_direction d JOIN direction_sensitive_authorization a ON a.direction_id=d.id AND a.enabled=1 WHERE d.id=#{directionId} AND d.leader_member_id=#{memberId} AND d.deleted=0") int isAuthorizedDirectionLeader(long memberId,long directionId);
 @Insert("INSERT INTO direction_sensitive_authorization(direction_id,enabled,created_by,updated_by) VALUES(#{directionId},#{enabled},#{actor},#{actor}) ON DUPLICATE KEY UPDATE enabled=VALUES(enabled),updated_by=VALUES(updated_by),version=version+1") int setSensitiveAuthorization(long directionId,boolean enabled,long actor);
 @Select("SELECT COUNT(*) FROM member WHERE id=#{memberId} AND deleted=0") int memberExists(long memberId);
 @Select("SELECT COUNT(*) FROM member WHERE direction_id=#{directionId} AND deleted=0") int directionMemberCount(long directionId);
 @Select("SELECT COUNT(*) FROM research_group WHERE direction_id=#{directionId} AND deleted=0") int directionGroupCount(long directionId);
 @Select("SELECT COUNT(*) FROM member WHERE group_id=#{groupId} AND deleted=0") int groupMemberCount(long groupId);
 @Select("SELECT COUNT(*) FROM member WHERE id=#{memberId} AND direction_id=#{directionId} AND deleted=0") int memberInDirection(long memberId,long directionId);
 @Select("SELECT COUNT(*) FROM member WHERE id=#{memberId} AND group_id=#{groupId} AND deleted=0") int memberInGroup(long memberId,long groupId);
 @Insert("INSERT INTO research_direction(id,code,name,leader_member_id,leader_type,description,sort_order,created_by) SELECT #{id},#{code},#{name},#{leaderMemberId},#{leaderType},#{description},COALESCE(MAX(sort_order),0)+10,#{actor} FROM research_direction") int addDirection(long id,String code,String name,Long leaderMemberId,String leaderType,String description,long actor);
 @Select("SELECT COUNT(*) FROM research_direction WHERE deleted=0") int directionCount();
 @Update("UPDATE research_direction SET sort_order=#{sortOrder},updated_by=#{actor},version=version+1 WHERE id=#{id} AND deleted=0") int setDirectionSort(long id,int sortOrder,long actor);
 @Insert("INSERT INTO research_group(id,direction_id,code,name,leader_member_id,description,created_by) VALUES(#{id},#{directionId},#{code},#{name},#{leaderMemberId},#{description},#{actor})") int addGroup(long id,Long directionId,String code,String name,Long leaderMemberId,String description,long actor);
 @Update("UPDATE research_direction SET leader_member_id=#{memberId},leader_type=#{leaderType},updated_by=#{actor},version=version+1 WHERE id=#{id} AND version=#{version} AND deleted=0") int setDirectionLeader(long id,long memberId,String leaderType,int version,long actor);
 @Update("UPDATE research_group SET leader_member_id=#{memberId},updated_by=#{actor},version=version+1 WHERE id=#{id} AND version=#{version} AND deleted=0") int setGroupLeader(long id,long memberId,int version,long actor);
 @Update("UPDATE team_organization SET leader_member_id=#{memberId},updated_by=#{actor},version=version+1 WHERE id=1 AND version=#{version}") int setTeamLeader(long memberId,int version,long actor);
 @Update("UPDATE research_direction SET deleted=1,updated_by=#{actor},version=version+1 WHERE id=#{id} AND version=#{version} AND deleted=0") int deleteDirection(long id,int version,long actor);
 @Update("UPDATE research_group SET deleted=1,updated_by=#{actor},version=version+1 WHERE id=#{id} AND version=#{version} AND deleted=0") int deleteGroup(long id,int version,long actor);
}
