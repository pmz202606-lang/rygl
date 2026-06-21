package com.researchteam.infrastructure.repository;

import com.researchteam.security.SensitiveCryptoService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.Map;

@Repository
public class MemberProfileRepository {
    private final JdbcTemplate jdbc;
    private final SensitiveCryptoService crypto;

    public MemberProfileRepository(JdbcTemplate jdbc, SensitiveCryptoService crypto) {
        this.jdbc = jdbc;
        this.crypto = crypto;
    }

    public void save(long memberId, String memberType, Map<String, Object> values, long actorId) {
        Map<String, Object> profile = values == null ? Map.of() : values;
        switch (memberType) {
            case "MASTER" -> saveMaster(memberId, profile, actorId);
            case "DOCTOR" -> saveDoctor(memberId, profile, actorId);
            case "TEACHER" -> saveTeacher(memberId, profile, actorId);
            default -> throw new IllegalArgumentException("Unsupported member type: " + memberType);
        }
    }

    public Map<String, Object> load(long memberId, String memberType) {
        return switch (memberType) {
            case "MASTER" -> one("SELECT undergraduate_school,undergraduate_major,exam_english,exam_politics,exam_math,exam_professional,cet4_score,cet6_score,hometown_address,father_name,father_phone_ciphertext,mother_name,mother_phone_ciphertext,research_interest,career_plan,plan_description FROM master_profile WHERE member_id=? AND deleted=0", memberId, true);
            case "DOCTOR" -> one("SELECT undergraduate_school,undergraduate_major,master_school,master_major,research_interest,career_plan,plan_description FROM doctor_profile WHERE member_id=? AND deleted=0", memberId, false);
            case "TEACHER" -> one("SELECT title,research_interest FROM teacher_profile WHERE member_id=? AND deleted=0", memberId, false);
            default -> Map.of();
        };
    }

    private void saveMaster(long id, Map<String, Object> p, long actor) {
        String sql = """
            INSERT INTO master_profile(member_id,undergraduate_school,undergraduate_major,exam_english,exam_politics,exam_math,exam_professional,cet4_score,cet6_score,hometown_address,father_name,father_phone_ciphertext,mother_name,mother_phone_ciphertext,research_interest,career_plan,plan_description,created_by,updated_by)
            VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
            ON DUPLICATE KEY UPDATE undergraduate_school=VALUES(undergraduate_school),undergraduate_major=VALUES(undergraduate_major),exam_english=VALUES(exam_english),exam_politics=VALUES(exam_politics),exam_math=VALUES(exam_math),exam_professional=VALUES(exam_professional),cet4_score=VALUES(cet4_score),cet6_score=VALUES(cet6_score),hometown_address=VALUES(hometown_address),father_name=VALUES(father_name),father_phone_ciphertext=COALESCE(VALUES(father_phone_ciphertext),father_phone_ciphertext),mother_name=VALUES(mother_name),mother_phone_ciphertext=COALESCE(VALUES(mother_phone_ciphertext),mother_phone_ciphertext),research_interest=VALUES(research_interest),career_plan=VALUES(career_plan),plan_description=VALUES(plan_description),updated_by=VALUES(updated_by),deleted=0
            """;
        jdbc.update(sql, id, v(p,"undergraduateSchool"),v(p,"undergraduateMajor"),v(p,"examEnglish"),v(p,"examPolitics"),v(p,"examMath"),v(p,"examProfessional"),v(p,"cet4Score"),v(p,"cet6Score"),v(p,"hometownAddress"),v(p,"fatherName"),enc(p,"fatherPhone"),v(p,"motherName"),enc(p,"motherPhone"),v(p,"researchInterest"),v(p,"careerPlan"),v(p,"planDescription"),actor,actor);
    }

    private void saveDoctor(long id, Map<String, Object> p, long actor) {
        jdbc.update("INSERT INTO doctor_profile(member_id,undergraduate_school,undergraduate_major,master_school,master_major,research_interest,career_plan,plan_description,created_by,updated_by) VALUES(?,?,?,?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE undergraduate_school=VALUES(undergraduate_school),undergraduate_major=VALUES(undergraduate_major),master_school=VALUES(master_school),master_major=VALUES(master_major),research_interest=VALUES(research_interest),career_plan=VALUES(career_plan),plan_description=VALUES(plan_description),updated_by=VALUES(updated_by),deleted=0",
            id,v(p,"undergraduateSchool"),v(p,"undergraduateMajor"),v(p,"masterSchool"),v(p,"masterMajor"),v(p,"researchInterest"),v(p,"careerPlan"),v(p,"planDescription"),actor,actor);
    }

    private void saveTeacher(long id, Map<String, Object> p, long actor) {
        jdbc.update("INSERT INTO teacher_profile(member_id,title,research_interest,created_by,updated_by) VALUES(?,?,?,?,?) ON DUPLICATE KEY UPDATE title=VALUES(title),research_interest=VALUES(research_interest),updated_by=VALUES(updated_by),deleted=0", id,v(p,"title"),v(p,"researchInterest"),actor,actor);
    }

    private Map<String, Object> one(String sql, long id, boolean master) {
        var rows = jdbc.queryForList(sql, id);
        if (rows.isEmpty()) return Map.of();
        Map<String, Object> source = rows.getFirst();
        Map<String, Object> out = new LinkedHashMap<>();
        source.forEach((key,value) -> {
            String camel = camel(key);
            if (master && (key.equals("father_phone_ciphertext") || key.equals("mother_phone_ciphertext"))) {
                camel = key.startsWith("father") ? "fatherPhone" : "motherPhone";
                value = crypto.mask(crypto.decrypt(value == null ? null : value.toString()), 4);
            }
            out.put(camel, value);
        });
        return out;
    }

    private Object v(Map<String,Object> p, String key) { return p.get(key); }
    private String enc(Map<String,Object> p, String key) {
        Object value = p.get(key);
        return value == null || value.toString().isBlank() || value.toString().contains("*") ? null : crypto.encrypt(value.toString());
    }
    private String camel(String value) {
        StringBuilder out = new StringBuilder(); boolean upper = false;
        for (char c : value.toCharArray()) { if (c == '_') upper = true; else { out.append(upper ? Character.toUpperCase(c) : c); upper = false; } }
        return out.toString();
    }
}
