package com.researchteam.modules.member;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

final class MemberExcelExporter {
    private static final String[] HEADERS={"系统编号","学号/工号","姓名","成员类别","状态","性别","加入时间","电话","邮箱","家庭地址","研究方向","参与项目","年级","本科学校","本科专业","本科毕业时间","本科排名","年级人数","硕士学校","硕士专业","硕士毕业时间","硕士科研成果","考研第一志愿学校","考研第一志愿专业","考研总分","考研英语","考研数学","四级","六级","身份证号码","银行卡号","父亲姓名","父亲联系方式","母亲姓名","母亲联系方式","人生规划","是否应届生","工作经历","备注"};

    private MemberExcelExporter(){}

    static byte[] write(List<MemberDtos.View> members){
        try(var workbook=new XSSFWorkbook();var output=new ByteArrayOutputStream()){
            Sheet sheet=workbook.createSheet("成员信息");sheet.createFreezePane(0,1);sheet.setAutoFilter(new org.apache.poi.ss.util.CellRangeAddress(0,0,0,HEADERS.length-1));
            CellStyle header=workbook.createCellStyle();header.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());header.setFillPattern(FillPatternType.SOLID_FOREGROUND);header.setAlignment(HorizontalAlignment.CENTER);
            Font font=workbook.createFont();font.setBold(true);font.setColor(IndexedColors.WHITE.getIndex());header.setFont(font);
            Row head=sheet.createRow(0);for(int i=0;i<HEADERS.length;i++){Cell cell=head.createCell(i);cell.setCellValue(HEADERS[i]);cell.setCellStyle(header);sheet.setColumnWidth(i,Math.min(40,Math.max(12,HEADERS[i].length()*3))*256);}
            int rowIndex=1;for(MemberDtos.View member:members){Map<String,Object> p=member.profile();Object[] values={member.systemNo(),member.academicNo(),member.name(),category(member),member.status(),member.gender(),member.joinDate(),member.phone(),member.email(),member.address(),p.get("researchInterest"),p.get("researchTopic"),p.get("grade"),p.get("undergraduateSchool"),p.get("undergraduateMajor"),p.get("undergraduateGraduationDate"),p.get("undergraduateRank"),p.get("undergraduateCohortSize"),p.get("masterSchool"),p.get("masterMajor"),p.get("masterGraduationDate"),p.get("masterResearchAchievements"),p.get("firstChoiceSchool"),p.get("examFirstChoiceProgram"),p.get("examTotalScore"),p.get("examEnglish"),p.get("examMath"),p.get("cet4Score"),p.get("cet6Score"),member.idCardNo(),member.bankCardNo(),p.get("fatherName"),p.get("fatherContact"),p.get("motherName"),p.get("motherContact"),p.get("lifePlan"),freshGraduate(p.get("isFreshGraduate")),p.get("workExperience"),member.remark()};Row row=sheet.createRow(rowIndex++);for(int i=0;i<values.length;i++)row.createCell(i).setCellValue(values[i]==null?"":values[i].toString());}
            workbook.write(output);return output.toByteArray();
        }catch(IOException e){throw new IllegalStateException("生成成员 Excel 失败",e);}
    }

    private static String category(MemberDtos.View member){if("TEACHER".equals(member.memberType()))return "团队老师";Object value=member.profile().get("degreeType");return value==null?("DOCTOR".equals(member.memberType())?"工学博士":"机械专硕"):value.toString();}
    private static String freshGraduate(Object value){if(value==null)return "";return Boolean.parseBoolean(value.toString())?"是":"否";}
}
