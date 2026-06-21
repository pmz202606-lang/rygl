package com.researchteam.infrastructure.repository;

import com.researchteam.security.SensitiveCryptoService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.Map;

@Repository
public class MemberBasicProfileRepository {
    private final JdbcTemplate jdbc;
    private final SensitiveCryptoService crypto;

    public MemberBasicProfileRepository(JdbcTemplate jdbc, SensitiveCryptoService crypto) {
        this.jdbc = jdbc;
        this.crypto = crypto;
    }

    public void save(long memberId, Map<String,Object> values, long actorId, boolean sensitiveAllowed) {
        Map<String,Object> p=values==null?Map.of():values;
        String sql="""
            INSERT INTO member_basic_profile(
              member_id,grade,research_topic,father_name,father_contact_ciphertext,mother_name,mother_contact_ciphertext,
              cet4_score,cet6_score,undergraduate_school,undergraduate_major,undergraduate_graduation_date,
              undergraduate_rank,undergraduate_cohort_size,master_school,master_major,master_graduation_date,
              master_research_achievements,first_choice_school,exam_first_choice_program,exam_total_score,degree_type,exam_english,exam_math,life_plan,
              is_fresh_graduate,work_experience,created_by,updated_by)
            VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
            ON DUPLICATE KEY UPDATE
              grade=VALUES(grade),research_topic=VALUES(research_topic),
              father_name=IF(?,VALUES(father_name),father_name),
              father_contact_ciphertext=IF(?,COALESCE(VALUES(father_contact_ciphertext),father_contact_ciphertext),father_contact_ciphertext),
              mother_name=IF(?,VALUES(mother_name),mother_name),
              mother_contact_ciphertext=IF(?,COALESCE(VALUES(mother_contact_ciphertext),mother_contact_ciphertext),mother_contact_ciphertext),
              cet4_score=VALUES(cet4_score),cet6_score=VALUES(cet6_score),
              undergraduate_school=IF(?,VALUES(undergraduate_school),undergraduate_school),
              undergraduate_major=VALUES(undergraduate_major),undergraduate_graduation_date=VALUES(undergraduate_graduation_date),
              undergraduate_rank=VALUES(undergraduate_rank),undergraduate_cohort_size=VALUES(undergraduate_cohort_size),
              master_school=VALUES(master_school),master_major=VALUES(master_major),master_graduation_date=VALUES(master_graduation_date),
              master_research_achievements=VALUES(master_research_achievements),first_choice_school=VALUES(first_choice_school),
              exam_first_choice_program=VALUES(exam_first_choice_program),exam_total_score=VALUES(exam_total_score),
              degree_type=VALUES(degree_type),exam_english=VALUES(exam_english),exam_math=VALUES(exam_math),
              life_plan=IF(?,VALUES(life_plan),life_plan),is_fresh_graduate=VALUES(is_fresh_graduate),
              work_experience=VALUES(work_experience),updated_by=VALUES(updated_by),version=version+1
            """;
        jdbc.update(sql,memberId,
            v(p,"grade"),v(p,"researchTopic"),
            sensitiveAllowed?v(p,"fatherName"):null,sensitiveAllowed?enc(p,"fatherContact"):null,
            sensitiveAllowed?v(p,"motherName"):null,sensitiveAllowed?enc(p,"motherContact"):null,
            v(p,"cet4Score"),v(p,"cet6Score"),sensitiveAllowed?v(p,"undergraduateSchool"):null,
            v(p,"undergraduateMajor"),v(p,"undergraduateGraduationDate"),v(p,"undergraduateRank"),v(p,"undergraduateCohortSize"),
            v(p,"masterSchool"),v(p,"masterMajor"),v(p,"masterGraduationDate"),v(p,"masterResearchAchievements"),
            v(p,"firstChoiceSchool"),v(p,"examFirstChoiceProgram"),v(p,"examTotalScore"),v(p,"degreeType"),v(p,"examEnglish"),v(p,"examMath"),
            sensitiveAllowed?v(p,"lifePlan"):null,v(p,"isFreshGraduate"),v(p,"workExperience"),actorId,actorId,
            sensitiveAllowed,sensitiveAllowed,sensitiveAllowed,sensitiveAllowed,sensitiveAllowed,sensitiveAllowed);
    }

    public Map<String,Object> load(long memberId, boolean sensitiveAllowed) {
        var rows=jdbc.queryForList("""
            SELECT grade,research_topic,father_name,father_contact_ciphertext,mother_name,mother_contact_ciphertext,
                   cet4_score,cet6_score,undergraduate_school,undergraduate_major,undergraduate_graduation_date,
                   undergraduate_rank,undergraduate_cohort_size,master_school,master_major,master_graduation_date,
                   master_research_achievements,first_choice_school,exam_first_choice_program,exam_total_score,degree_type,exam_english,exam_math,life_plan,
                   is_fresh_graduate,work_experience
            FROM member_basic_profile WHERE member_id=?
            """,memberId);
        if(rows.isEmpty())return Map.of();
        Map<String,Object> row=rows.getFirst(),out=new LinkedHashMap<>();
        out.put("grade",row.get("grade"));out.put("researchTopic",row.get("research_topic"));
        out.put("cet4Score",row.get("cet4_score"));out.put("cet6Score",row.get("cet6_score"));
        out.put("undergraduateMajor",row.get("undergraduate_major"));out.put("undergraduateGraduationDate",row.get("undergraduate_graduation_date"));
        out.put("undergraduateRank",row.get("undergraduate_rank"));out.put("undergraduateCohortSize",row.get("undergraduate_cohort_size"));
        out.put("masterSchool",row.get("master_school"));out.put("masterMajor",row.get("master_major"));out.put("masterGraduationDate",row.get("master_graduation_date"));
        out.put("masterResearchAchievements",row.get("master_research_achievements"));out.put("firstChoiceSchool",row.get("first_choice_school"));
        out.put("examFirstChoiceProgram",row.get("exam_first_choice_program"));out.put("examTotalScore",row.get("exam_total_score"));
        out.put("degreeType",row.get("degree_type"));out.put("examEnglish",row.get("exam_english"));out.put("examMath",row.get("exam_math"));
        out.put("isFreshGraduate",row.get("is_fresh_graduate"));out.put("workExperience",row.get("work_experience"));
        if(sensitiveAllowed){
            out.put("fatherName",row.get("father_name"));out.put("motherName",row.get("mother_name"));
            out.put("fatherContact",masked(row.get("father_contact_ciphertext")));out.put("motherContact",masked(row.get("mother_contact_ciphertext")));
            out.put("undergraduateSchool",row.get("undergraduate_school"));out.put("lifePlan",row.get("life_plan"));
        }
        return out;
    }

    private Object v(Map<String,Object> p,String key){return p.get(key);}
    private String enc(Map<String,Object> p,String key){Object value=p.get(key);return value==null||value.toString().isBlank()||value.toString().contains("*")?null:crypto.encrypt(value.toString());}
    private String masked(Object cipher){return cipher==null?null:crypto.mask(crypto.decrypt(cipher.toString()),4);}
}
