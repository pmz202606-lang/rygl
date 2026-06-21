package com.researchteam.modules.member;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.researchteam.common.BusinessException;
import com.researchteam.domain.MemberEntity;
import com.researchteam.infrastructure.mapper.MemberMapper;
import com.researchteam.infrastructure.mapper.OrganizationMapper;
import com.researchteam.infrastructure.mapper.UserMapper;
import com.researchteam.infrastructure.repository.MemberProfileRepository;
import com.researchteam.infrastructure.repository.MemberBasicProfileRepository;
import com.researchteam.security.CurrentUser;
import com.researchteam.security.SensitiveCryptoService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;

@Service
public class MemberService {
    private final MemberMapper members;
    private final OrganizationMapper org;
    private final UserMapper users;
    private final SensitiveCryptoService crypto;
    private final MemberProfileRepository profiles;
    private final MemberBasicProfileRepository basics;
    private final AvatarStorageService avatars;

    public MemberService(MemberMapper members, OrganizationMapper org, UserMapper users,
                         SensitiveCryptoService crypto, MemberProfileRepository profiles,MemberBasicProfileRepository basics,AvatarStorageService avatars) {
        this.members = members; this.org = org; this.users = users; this.crypto = crypto; this.profiles = profiles;this.basics=basics;this.avatars=avatars;
    }

    public MemberDtos.PageResult list(MemberDtos.Query q, CurrentUser actor) {
        int page = q.page() == null ? 1 : Math.max(q.page(), 1);
        int size = q.size() == null ? 20 : Math.min(Math.max(q.size(), 1), 100);
        LambdaQueryWrapper<MemberEntity> w = new LambdaQueryWrapper<>();
        if (q.keyword() != null && !q.keyword().isBlank()) w.and(x -> x.like(MemberEntity::getName,q.keyword()).or().like(MemberEntity::getSystemNo,q.keyword()).or().like(MemberEntity::getAcademicNo,q.keyword()));
        w.eq(q.memberType()!=null&&!q.memberType().isBlank(),MemberEntity::getMemberType,q.memberType())
         .eq(q.status()!=null&&!q.status().isBlank(),MemberEntity::getStatus,q.status())
         .eq(q.directionId()!=null,MemberEntity::getDirectionId,q.directionId())
         .eq(q.groupId()!=null,MemberEntity::getGroupId,q.groupId());
        scope(w, actor); w.orderByDesc(MemberEntity::getId);
        Page<MemberEntity> result = members.selectPage(new Page<>(page,size),w);
        return new MemberDtos.PageResult(result.getRecords().stream().map(m->view(m,actor)).toList(),result.getCurrent(),result.getSize(),result.getTotal(),result.getPages());
    }

    public MemberDtos.View get(long id, CurrentUser actor) {
        MemberEntity m = members.selectById(id); if (m == null || !allowed(m,actor)) throw hidden(); return view(m,actor);
    }

    public byte[] export(MemberDtos.ExportRequest request,CurrentUser actor){LambdaQueryWrapper<MemberEntity>w=new LambdaQueryWrapper<>();List<Long> ids=request==null||request.ids()==null?List.of():request.ids().stream().filter(Objects::nonNull).map(Long::parseLong).distinct().toList();if(!ids.isEmpty())w.in(MemberEntity::getId,ids);scope(w,actor);w.orderByAsc(MemberEntity::getSystemNo);return MemberExcelExporter.write(members.selectList(w).stream().map(m->view(m,actor)).toList());}

    @Transactional public MemberDtos.View create(MemberDtos.Upsert r, CurrentUser actor) {
        validateOrg(r.directionId(),r.groupId());
        if (members.selectCount(new LambdaQueryWrapper<MemberEntity>().eq(MemberEntity::getSystemNo,r.systemNo())) > 0)
            throw new BusinessException("MEMBER_NO_EXISTS","系统编号已存在",HttpStatus.CONFLICT);
        if (r.academicNo()!=null&&!r.academicNo().isBlank()&&members.selectCount(new LambdaQueryWrapper<MemberEntity>().eq(MemberEntity::getAcademicNo,r.academicNo())) > 0)
            throw new BusinessException("ACADEMIC_NO_EXISTS","学号/工号已存在",HttpStatus.CONFLICT);
        boolean sensitiveAllowed=canEditSensitive(r.directionId(),actor);
        MemberEntity m = apply(new MemberEntity(),r,sensitiveAllowed); m.setDeleted(0); m.setVersion(0); members.insert(m);
        profiles.save(m.getId(),m.getMemberType(),typeProfile(r.profile()),actor.userId());basics.save(m.getId(),r.profile(),actor.userId(),sensitiveAllowed);
        members.addAssignment(IdWorker.getId(),m.getId(),m.getDirectionId(),m.getGroupId(),"MEMBER",now(),"新增成员",actor.userId());
        return view(m,actor);
    }

    @Transactional public MemberDtos.View update(long id, MemberDtos.Upsert r, CurrentUser actor) {
        MemberEntity m=members.selectById(id); if(m==null||!allowed(m,actor)) throw hidden(); validateOrg(r.directionId(),r.groupId());
        if(members.selectCount(new LambdaQueryWrapper<MemberEntity>().eq(MemberEntity::getSystemNo,r.systemNo()).ne(MemberEntity::getId,id))>0)throw new BusinessException("MEMBER_NO_EXISTS","系统编号已存在",HttpStatus.CONFLICT);
        if(r.academicNo()!=null&&!r.academicNo().isBlank()&&members.selectCount(new LambdaQueryWrapper<MemberEntity>().eq(MemberEntity::getAcademicNo,r.academicNo()).ne(MemberEntity::getId,id))>0)throw new BusinessException("ACADEMIC_NO_EXISTS","学号/工号已存在",HttpStatus.CONFLICT);
        boolean sensitiveAllowed=canViewSensitive(m,actor);Long oldD=m.getDirectionId(),oldG=m.getGroupId(); apply(m,r,sensitiveAllowed); m.setVersion(r.version());
        if(members.updateById(m)==0) throw conflict();
        profiles.save(m.getId(),m.getMemberType(),typeProfile(r.profile()),actor.userId());basics.save(m.getId(),r.profile(),actor.userId(),sensitiveAllowed);
        if(!Objects.equals(oldD,m.getDirectionId())||!Objects.equals(oldG,m.getGroupId())) changeAssignment(m,oldD,oldG,"编辑成员时调整归属",actor);
        return view(m,actor);
    }

    @Transactional public void delete(long id,CurrentUser actor){MemberEntity m=members.selectById(id);if(m==null||!allowed(m,actor))throw hidden();if(members.protectedReferenceCount(id)>0)throw new BusinessException("MEMBER_IN_USE","该成员仍是组织负责人或已绑定登录账号，请先解除关联",HttpStatus.CONFLICT);members.deleteById(id);avatars.delete(id,m.getAvatarFileId());}
    @Transactional public MemberDtos.View status(long id,String status,CurrentUser actor){MemberEntity m=members.selectById(id);if(m==null||!allowed(m,actor))throw hidden();m.setStatus(status);if(members.updateById(m)==0)throw conflict();return view(m,actor);}
    @Transactional public MemberDtos.View assign(long id,MemberDtos.Assignment r,CurrentUser actor){MemberEntity m=members.selectById(id);if(m==null||!allowed(m,actor))throw hidden();validateOrg(r.directionId(),r.groupId());Long oldD=m.getDirectionId(),oldG=m.getGroupId();m.setDirectionId(r.directionId());m.setGroupId(r.groupId());m.setVersion(r.version());if(members.updateById(m)==0)throw conflict();members.closeAssignment(id,now(),actor.userId());members.addAssignment(IdWorker.getId(),id,r.directionId(),r.groupId(),r.responsibility(),now(),r.reason(),actor.userId());members.logAssignment(IdWorker.getId(),id,summary(oldD,oldG),summary(r.directionId(),r.groupId()),r.reason(),actor.userId());return view(m,actor);}

    public Map<String,String> reveal(long id,MemberDtos.Reveal r,CurrentUser actor,String ip){MemberEntity m=members.selectById(id);if(m==null||!allowed(m,actor))throw hidden();if(!canRevealSensitive(m,actor))throw new BusinessException("SENSITIVE_FORBIDDEN","无权查看该成员敏感信息明文",HttpStatus.FORBIDDEN);Map<String,String> out=new LinkedHashMap<>();if(r.fields().contains("idCardNo"))out.put("idCardNo",crypto.decrypt(m.getIdCardCiphertext()));if(r.fields().contains("bankCardNo"))out.put("bankCardNo",crypto.decrypt(m.getBankCardCiphertext()));members.logSensitive(IdWorker.getId(),actor.userId(),id,String.join(",",r.fields()),r.reason(),ip);return out;}
    public List<Map<String,Object>> history(long id,CurrentUser actor){get(id,actor);return members.assignmentHistory(id);}
    @Transactional public MemberDtos.View avatar(long id,org.springframework.web.multipart.MultipartFile file,CurrentUser actor){MemberEntity member=members.selectById(id);if(member==null||!allowed(member,actor))throw hidden();Long previous=member.getAvatarFileId();long fileId=avatars.save(id,file);member.setAvatarFileId(fileId);if(members.updateById(member)==0){avatars.delete(id,fileId);throw conflict();}avatars.delete(id,previous);return view(member,actor);}

    private MemberEntity apply(MemberEntity m,MemberDtos.Upsert r,boolean sensitiveAllowed){m.setSystemNo(r.systemNo());m.setAcademicNo(blankToNull(r.academicNo()));m.setName(r.name());m.setGender(r.gender());m.setMemberType(r.memberType());m.setStatus(r.status());m.setDirectionId(r.directionId());m.setGroupId(r.groupId());m.setJoinDate(r.joinDate());m.setLeaveDate(r.leaveDate());m.setPhone(r.phone());m.setEmail(r.email());m.setAddress(r.address());m.setRemark(r.remark());if(sensitiveAllowed&&hasPlain(r.idCardNo()))m.setIdCardCiphertext(crypto.encrypt(r.idCardNo()));if(sensitiveAllowed&&hasPlain(r.bankCardNo()))m.setBankCardCiphertext(crypto.encrypt(r.bankCardNo()));return m;}
    private boolean hasPlain(String value){return value!=null&&!value.isBlank()&&!value.contains("*");}
    private String blankToNull(String value){return value==null||value.isBlank()?null:value.trim();}
    private MemberDtos.View view(MemberEntity m,CurrentUser actor){boolean sensitive=canViewSensitive(m,actor);Map<String,Object> profile=new LinkedHashMap<>(typeProfile(profiles.load(m.getId(),m.getMemberType())));profile.putAll(basics.load(m.getId(),sensitive));return new MemberDtos.View(m.getId().toString(),m.getSystemNo(),m.getAcademicNo(),m.getName(),avatars.dataUrl(m.getId(),m.getAvatarFileId()),m.getGender(),m.getMemberType(),m.getStatus(),s(m.getDirectionId()),s(m.getGroupId()),m.getJoinDate(),m.getLeaveDate(),m.getPhone(),m.getEmail(),m.getAddress(),m.getRemark(),sensitive?crypto.mask(crypto.decrypt(m.getIdCardCiphertext()),4):null,sensitive?crypto.mask(crypto.decrypt(m.getBankCardCiphertext()),4):null,sensitive,m.getVersion(),profile);}

    private Map<String,Object> typeProfile(Map<String,Object> source){Map<String,Object> out=new LinkedHashMap<>(source==null?Map.of():source);for(String key:List.of("fatherName","fatherPhone","fatherContact","motherName","motherPhone","motherContact","cet4Score","cet6Score","undergraduateSchool","careerPlan","planDescription","lifePlan"))out.remove(key);return out;}
    private boolean canEditSensitive(Long directionId,CurrentUser actor){return true;}
    private boolean canViewSensitive(MemberEntity member,CurrentUser actor){return true;}
    private boolean canRevealSensitive(MemberEntity member,CurrentUser actor){return actor.roles().contains("TEAM_LEADER")||(actor.memberId()!=null&&(org.isTeamLeader(actor.memberId())>0||(member.getDirectionId()!=null&&org.isAuthorizedDirectionLeader(actor.memberId(),member.getDirectionId())>0)));}

    private void scope(LambdaQueryWrapper<MemberEntity>w,CurrentUser a){Set<String> scopes=new HashSet<>(users.findScopes(a.userId(),"MEMBER"));if(a.roles().contains("SUPER_ADMIN")||a.roles().contains("TEAM_LEADER")||scopes.contains("ALL"))return;List<Long> grants=members.grantedMemberIds(a.userId());if(a.memberId()==null&&grants.isEmpty()){w.eq(MemberEntity::getId,-1L);return;}Long d=a.memberId()==null?null:members.directionOf(a.memberId()),g=a.memberId()==null?null:members.groupOf(a.memberId());w.and(x->{boolean any=false;if(scopes.contains("DIRECTION")&&d!=null){x.eq(MemberEntity::getDirectionId,d);any=true;}if(scopes.contains("GROUP")&&g!=null){if(any)x.or();x.eq(MemberEntity::getGroupId,g);any=true;}if(a.memberId()!=null){if(any)x.or();x.eq(MemberEntity::getId,a.memberId());any=true;}if(!grants.isEmpty()){if(any)x.or();x.in(MemberEntity::getId,grants);}});}
    private boolean allowed(MemberEntity m,CurrentUser a){Set<String> sc=new HashSet<>(users.findScopes(a.userId(),"MEMBER"));if(a.roles().contains("SUPER_ADMIN")||a.roles().contains("TEAM_LEADER")||sc.contains("ALL"))return true;Long own=a.memberId();return Objects.equals(own,m.getId())||(own!=null&&sc.contains("DIRECTION")&&Objects.equals(members.directionOf(own),m.getDirectionId()))||(own!=null&&sc.contains("GROUP")&&Objects.equals(members.groupOf(own),m.getGroupId()))||members.grantedMemberIds(a.userId()).contains(m.getId());}
    private void validateOrg(Long d,Long g){if(d!=null&&org.directionExists(d)==0)throw new BusinessException("DIRECTION_NOT_FOUND","研究方向不存在",HttpStatus.BAD_REQUEST);if(g!=null&&!Objects.equals(org.groupDirection(g),d))throw new BusinessException("GROUP_DIRECTION_MISMATCH","小组不属于所选研究方向",HttpStatus.BAD_REQUEST);}
    private void changeAssignment(MemberEntity m,Long od,Long og,String reason,CurrentUser a){members.closeAssignment(m.getId(),now(),a.userId());members.addAssignment(IdWorker.getId(),m.getId(),m.getDirectionId(),m.getGroupId(),"MEMBER",now(),reason,a.userId());members.logAssignment(IdWorker.getId(),m.getId(),summary(od,og),summary(m.getDirectionId(),m.getGroupId()),reason,a.userId());}
    private LocalDateTime now(){return LocalDateTime.now(ZoneOffset.UTC);} private String summary(Long d,Long g){return "direction="+d+",group="+g;} private String s(Long v){return v==null?null:v.toString();}
    private BusinessException hidden(){return new BusinessException("MEMBER_NOT_FOUND","成员不存在或无权访问",HttpStatus.NOT_FOUND);} private BusinessException conflict(){return new BusinessException("VERSION_CONFLICT","数据已被其他用户修改",HttpStatus.CONFLICT);}
}
