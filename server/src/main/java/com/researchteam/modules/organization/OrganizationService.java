package com.researchteam.modules.organization;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.researchteam.common.BusinessException;
import com.researchteam.infrastructure.mapper.OrganizationMapper;
import com.researchteam.security.CurrentUser;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

@Service
public class OrganizationService {
    private final OrganizationMapper mapper;

    public OrganizationService(OrganizationMapper mapper) { this.mapper = mapper; }

    public Map<String,Object> tree(CurrentUser actor) {
        Long teamLeader=mapper.teamLeaderMemberId();
        return Map.of("directions", normalize(mapper.directions()), "groups", normalize(mapper.groups()),"teamLeaderMemberId",teamLeader==null?"":teamLeader.toString(),"teamVersion",mapper.teamVersion(),"canManageSensitive",isTeamLeader(actor));
    }

    @Transactional public void sensitiveAuthorization(long directionId,OrganizationDtos.SensitiveAuthorization request,CurrentUser actor){
        if(!isTeamLeader(actor))throw new BusinessException("SENSITIVE_AUTH_FORBIDDEN","仅团队负责人可以配置敏感信息授权",HttpStatus.FORBIDDEN);
        if(mapper.directionExists(directionId)==0)throw new BusinessException("DIRECTION_NOT_FOUND","研究方向不存在",HttpStatus.NOT_FOUND);
        mapper.setSensitiveAuthorization(directionId,request.enabled(),actor.userId());
    }

    @Transactional
    public Map<String,Object> direction(OrganizationDtos.DirectionCreate request, CurrentUser actor) {
        long id = IdWorker.getId();
        try {
            mapper.addDirection(id,request.code().trim(),request.name().trim(),request.leaderMemberId(),leaderType(request.leaderType()),trim(request.description()),actor.userId());
        } catch (DuplicateKeyException exception) {
            throw new BusinessException("DIRECTION_CODE_EXISTS","方向编码已存在",HttpStatus.CONFLICT);
        }
        return find(normalize(mapper.directions()), id);
    }

    @Transactional
    public Map<String,Object> group(OrganizationDtos.GroupCreate request, CurrentUser actor) {
        if(request.directionId()!=null&&mapper.directionExists(request.directionId())==0)
            throw new BusinessException("DIRECTION_NOT_FOUND","研究方向不存在",HttpStatus.BAD_REQUEST);
        long id = IdWorker.getId();
        try {
            mapper.addGroup(id,request.directionId(),request.code().trim(),request.name().trim(),request.leaderMemberId(),trim(request.description()),actor.userId());
        } catch (DuplicateKeyException exception) {
            throw new BusinessException("GROUP_CODE_EXISTS","小组编码已存在",HttpStatus.CONFLICT);
        }
        return find(normalize(mapper.groups()), id);
    }

    @Transactional public void directionLeader(long id,OrganizationDtos.LeaderUpdate request,CurrentUser actor){
        if(mapper.memberInDirection(request.memberId(),id)==0)throw new BusinessException("LEADER_NOT_IN_DIRECTION","方向负责人必须是本方向成员",HttpStatus.BAD_REQUEST);
        if(mapper.setDirectionLeader(id,request.memberId(),leaderType(request.leaderType()),request.version(),actor.userId())==0)throw conflict();
    }

    @Transactional public void directionOrder(OrganizationDtos.DirectionOrder request,CurrentUser actor){
        List<Long> ids=request.directionIds();
        if(ids.size()!=mapper.directionCount()||new HashSet<>(ids).size()!=ids.size()||ids.stream().anyMatch(id->mapper.directionExists(id)==0))
            throw new BusinessException("DIRECTION_ORDER_INVALID","方向排序数据与当前方向列表不一致，请刷新后重试",HttpStatus.CONFLICT);
        for(int index=0;index<ids.size();index++)mapper.setDirectionSort(ids.get(index),(index+1)*10,actor.userId());
    }

    @Transactional public void teamLeader(OrganizationDtos.LeaderUpdate request,CurrentUser actor){
        if(mapper.memberExists(request.memberId())==0)throw new BusinessException("MEMBER_NOT_FOUND","团队负责人必须是有效成员",HttpStatus.BAD_REQUEST);
        if(mapper.setTeamLeader(request.memberId(),request.version(),actor.userId())==0)throw conflict();
    }

    @Transactional public void groupLeader(long id,OrganizationDtos.LeaderUpdate request,CurrentUser actor){
        if(mapper.memberInGroup(request.memberId(),id)==0)throw new BusinessException("LEADER_NOT_IN_GROUP","小组负责人必须是本小组成员",HttpStatus.BAD_REQUEST);
        if(mapper.setGroupLeader(id,request.memberId(),request.version(),actor.userId())==0)throw conflict();
    }

    @Transactional public void deleteDirection(long id,int version,CurrentUser actor){
        if(mapper.directionMemberCount(id)>0||mapper.directionGroupCount(id)>0)throw new BusinessException("DIRECTION_NOT_EMPTY","方向下仍有小组或成员，请先迁移或删除下级数据",HttpStatus.CONFLICT);
        if(mapper.deleteDirection(id,version,actor.userId())==0)throw conflict();
    }

    @Transactional public void deleteGroup(long id,int version,CurrentUser actor){
        if(mapper.groupMemberCount(id)>0)throw new BusinessException("GROUP_NOT_EMPTY","小组内仍有成员，请先调整成员归属",HttpStatus.CONFLICT);
        if(mapper.deleteGroup(id,version,actor.userId())==0)throw conflict();
    }

    private List<Map<String,Object>> normalize(List<Map<String,Object>> rows) {
        return rows.stream().map(row -> {
            Map<String,Object> out = new LinkedHashMap<>(row);
            stringify(out,"id"); stringify(out,"directionId"); stringify(out,"leaderMemberId");
            return out;
        }).toList();
    }

    private void stringify(Map<String,Object> row,String key) {
        Object value=row.get(key); if(value!=null) row.put(key,value.toString());
    }

    private Map<String,Object> find(List<Map<String,Object>> rows,long id) {
        String expected=Long.toString(id);
        return rows.stream().filter(row->expected.equals(row.get("id"))).findFirst().orElse(Map.of("id",expected));
    }

    private String trim(String value) { return value==null?null:value.trim(); }
    private String leaderType(String value){return "BUSINESS".equals(value)?"BUSINESS":"RESEARCH";}
    private boolean isTeamLeader(CurrentUser actor){return actor.roles().contains("TEAM_LEADER")||(actor.memberId()!=null&&mapper.isTeamLeader(actor.memberId())>0);}
    private BusinessException conflict(){return new BusinessException("VERSION_CONFLICT","组织数据已被其他用户修改，请刷新后重试",HttpStatus.CONFLICT);}
}
