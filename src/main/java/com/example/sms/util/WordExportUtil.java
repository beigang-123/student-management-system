package com.example.sms.util;

import com.example.sms.entity.Grade;
import com.example.sms.entity.Student;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.math.BigDecimal;
import java.util.List;

/**
 * Word文档导出工具类
 */
public class WordExportUtil {

    /**
     * 导出学生列表到Word文档
     */
    public static byte[] exportStudentsToWord(List<Student> students) throws IOException {
        try (XWPFDocument document = new XWPFDocument()) {
            // 创建标题
            XWPFParagraph titleParagraph = document.createParagraph();
            titleParagraph.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = titleParagraph.createRun();
            titleRun.setText("学生信息表");
            titleRun.setBold(true);
            titleRun.setFontSize(18);
            titleRun.setFontFamily("宋体");

            // 创建表格
            XWPFTable table = document.createTable();
            table.setRowBandSize(1);

            // 设置表格宽度
            CTTblPr tblPr = table.getCTTbl().getTblPr();
            CTTblWidth tblWidth = tblPr.isSetTblW() ? tblPr.getTblW() : tblPr.addNewTblW();
            tblWidth.setW(BigInteger.valueOf(10000));
            tblWidth.setType(STTblWidth.DXA);

            // 创建表头
            XWPFTableRow headerRow = table.getRow(0);
            setCellText(headerRow.getCell(0), "学号");
            addCell(headerRow, "姓名");
            addCell(headerRow, "性别");
            addCell(headerRow, "年龄");
            addCell(headerRow, "专业");
            addCell(headerRow, "班级");
            addCell(headerRow, "邮箱");
            addCell(headerRow, "电话");
            addCell(headerRow, "地址");

            // 设置表头样式
            for (XWPFTableCell cell : headerRow.getTableCells()) {
                cell.setColor("D9D9D9");
                for (XWPFParagraph p : cell.getParagraphs()) {
                    for (XWPFRun r : p.getRuns()) {
                        r.setBold(true);
                    }
                }
            }

            // 填充数据
            for (Student student : students) {
                XWPFTableRow dataRow = table.createRow();
                setCellText(dataRow.getCell(0), student.getStudentNumber());
                setCellText(dataRow.getCell(1), student.getName());
                setCellText(dataRow.getCell(2), student.getGender() != null ? student.getGender() : "");
                setCellText(dataRow.getCell(3), student.getAge() != null ? String.valueOf(student.getAge()) : "");
                setCellText(dataRow.getCell(4), student.getMajor() != null ? student.getMajor() : "");
                setCellText(dataRow.getCell(5), student.getClassName() != null ? student.getClassName() : "");
                setCellText(dataRow.getCell(6), student.getEmail() != null ? student.getEmail() : "");
                setCellText(dataRow.getCell(7), student.getPhone() != null ? student.getPhone() : "");
                setCellText(dataRow.getCell(8), student.getAddress() != null ? student.getAddress() : "");
            }

            // 输出到字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            document.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    /**
     * 导出成绩列表到Word文档
     */
    public static byte[] exportGradesToWord(List<Grade> grades) throws IOException {
        try (XWPFDocument document = new XWPFDocument()) {
            // 创建标题
            XWPFParagraph titleParagraph = document.createParagraph();
            titleParagraph.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = titleParagraph.createRun();
            titleRun.setText("学生成绩表");
            titleRun.setBold(true);
            titleRun.setFontSize(18);
            titleRun.setFontFamily("宋体");

            // 创建表格
            XWPFTable table = document.createTable();

            // 设置表格宽度
            CTTblPr tblPr = table.getCTTbl().getTblPr();
            CTTblWidth tblWidth = tblPr.isSetTblW() ? tblPr.getTblW() : tblPr.addNewTblW();
            tblWidth.setW(BigInteger.valueOf(10000));
            tblWidth.setType(STTblWidth.DXA);

            // 创建表头
            XWPFTableRow headerRow = table.getRow(0);
            setCellText(headerRow.getCell(0), "学号");
            addCell(headerRow, "姓名");
            addCell(headerRow, "课程名称");
            addCell(headerRow, "成绩");
            addCell(headerRow, "学期");
            addCell(headerRow, "学年");
            addCell(headerRow, "状态");
            addCell(headerRow, "备注");

            // 设置表头样式
            for (XWPFTableCell cell : headerRow.getTableCells()) {
                cell.setColor("D9D9D9");
                for (XWPFParagraph p : cell.getParagraphs()) {
                    for (XWPFRun r : p.getRuns()) {
                        r.setBold(true);
                    }
                }
            }

            // 填充数据
            for (Grade grade : grades) {
                XWPFTableRow dataRow = table.createRow();
                setCellText(dataRow.getCell(0), grade.getStudentNumber());
                setCellText(dataRow.getCell(1), grade.getStudentName());
                setCellText(dataRow.getCell(2), grade.getCourseName());
                setCellText(dataRow.getCell(3), grade.getScore() != null ? grade.getScore().toString() : "");
                setCellText(dataRow.getCell(4), grade.getSemester());
                setCellText(dataRow.getCell(5), grade.getAcademicYear());

                // 判断及格状态
                BigDecimal score = grade.getScore();
                String status = (score != null && score.compareTo(new BigDecimal("60")) >= 0) ? "及格" : "不及格";
                setCellText(dataRow.getCell(6), status);

                setCellText(dataRow.getCell(7), grade.getRemark() != null ? grade.getRemark() : "");
            }

            // 输出到字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            document.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    /**
     * 设置单元格文本
     */
    private static void setCellText(XWPFTableCell cell, String text) {
        XWPFParagraph paragraph = cell.getParagraphs().get(0);
        XWPFRun run = paragraph.createRun();
        run.setText(text);
        run.setFontSize(11);
        run.setFontFamily("宋体");
    }

    /**
     * 添加单元格
     */
    private static void addCell(XWPFTableRow row, String text) {
        XWPFTableCell cell = row.createCell();
        setCellText(cell, text);
    }
}
