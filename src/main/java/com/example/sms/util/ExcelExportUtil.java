package com.example.sms.util;

import com.example.sms.entity.Grade;
import com.example.sms.entity.Student;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * Excel文档导出工具类
 */
public class ExcelExportUtil {

    // 样式常量
    private static final short HEADER_BG_COLOR = IndexedColors.GREY_25_PERCENT.getIndex();
    private static final short HEADER_FONT_COLOR = IndexedColors.WHITE.getIndex();
    private static final String HEADER_FONT_NAME = "Arial";
    private static final short HEADER_FONT_HEIGHT = 12;
    private static final short DATA_FONT_HEIGHT = 11;

    /**
     * 导出学生列表到Excel文档
     */
    public static byte[] exportStudentsToExcel(List<Student> students) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("学生信息");

            // 创建表头样式
            CellStyle headerStyle = createHeaderStyle(workbook);

            // 创建数据样式
            CellStyle dataStyle = createDataStyle(workbook);

            // 创建表头行
            Row headerRow = sheet.createRow(0);
            String[] headers = {"学号", "姓名", "性别", "年龄", "专业", "班级", "邮箱", "电话", "地址"};

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // 填充数据
            int rowNum = 1;
            for (Student student : students) {
                Row row = sheet.createRow(rowNum++);

                createCell(row, 0, student.getStudentNumber(), dataStyle);
                createCell(row, 1, student.getName(), dataStyle);
                createCell(row, 2, student.getGender(), dataStyle);
                createCell(row, 3, student.getAge() != null ? String.valueOf(student.getAge()) : "", dataStyle);
                createCell(row, 4, student.getMajor() != null ? student.getMajor() : "", dataStyle);
                createCell(row, 5, student.getClassName() != null ? student.getClassName() : "", dataStyle);
                createCell(row, 6, student.getEmail() != null ? student.getEmail() : "", dataStyle);
                createCell(row, 7, student.getPhone() != null ? student.getPhone() : "", dataStyle);
                createCell(row, 8, student.getAddress() != null ? student.getAddress() : "", dataStyle);
            }

            // 自动调整列宽
            autoSizeColumns(sheet, headers.length);

            // 输出到字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    /**
     * 导出成绩列表到Excel文档
     */
    public static byte[] exportGradesToExcel(List<Grade> grades) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("学生成绩");

            // 创建表头样式
            CellStyle headerStyle = createHeaderStyle(workbook);

            // 创建数据样式
            CellStyle dataStyle = createDataStyle(workbook);

            // 创建及格样式
            CellStyle passStyle = createPassStyle(workbook, true);
            CellStyle failStyle = createPassStyle(workbook, false);

            // 创建表头行
            Row headerRow = sheet.createRow(0);
            String[] headers = {"学号", "姓名", "课程名称", "成绩", "学期", "学年", "状态", "备注"};

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // 填充数据
            int rowNum = 1;
            for (Grade grade : grades) {
                Row row = sheet.createRow(rowNum++);

                createCell(row, 0, grade.getStudentNumber(), dataStyle);
                createCell(row, 1, grade.getStudentName(), dataStyle);
                createCell(row, 2, grade.getCourseName(), dataStyle);

                // 成绩单元格
                Cell scoreCell = row.createCell(3);
                if (grade.getScore() != null) {
                    scoreCell.setCellValue(grade.getScore().doubleValue());
                } else {
                    scoreCell.setCellValue("");
                }
                scoreCell.setCellStyle(dataStyle);

                createCell(row, 4, grade.getSemester(), dataStyle);
                createCell(row, 5, grade.getAcademicYear(), dataStyle);

                // 状态单元格
                boolean isPass = grade.getScore() != null && grade.getScore().compareTo(new java.math.BigDecimal("60")) >= 0;
                Cell statusCell = row.createCell(6);
                statusCell.setCellValue(isPass ? "及格" : "不及格");
                statusCell.setCellStyle(isPass ? passStyle : failStyle);

                createCell(row, 7, grade.getRemark() != null ? grade.getRemark() : "", dataStyle);
            }

            // 自动调整列宽
            autoSizeColumns(sheet, headers.length);

            // 输出到字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    /**
     * 创建单元格
     */
    private static void createCell(Row row, int column, String value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value != null ? value : "");
        cell.setCellStyle(style);
    }

    /**
     * 创建表头样式
     */
    private static CellStyle createHeaderStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();

        // 背景色
        style.setFillForegroundColor(HEADER_BG_COLOR);
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // 边框
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        // 字体
        Font font = workbook.createFont();
        font.setFontName(HEADER_FONT_NAME);
        font.setBold(true);
        font.setColor(HEADER_FONT_COLOR);
        font.setFontHeightInPoints(HEADER_FONT_HEIGHT);
        style.setFont(font);

        // 对齐
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        return style;
    }

    /**
     * 创建数据样式
     */
    private static CellStyle createDataStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();

        // 边框
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        // 字体
        Font font = workbook.createFont();
        font.setFontName("Arial");
        font.setFontHeightInPoints(DATA_FONT_HEIGHT);
        style.setFont(font);

        // 对齐
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        return style;
    }

    /**
     * 创建及格/不及格样式
     */
    private static CellStyle createPassStyle(XSSFWorkbook workbook, boolean isPass) {
        CellStyle style = workbook.createCellStyle();

        // 边框
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        // 背景色
        if (isPass) {
            style.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
        } else {
            style.setFillForegroundColor(IndexedColors.LIGHT_ORANGE.getIndex());
        }
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // 字体
        Font font = workbook.createFont();
        font.setFontName("Arial");
        font.setFontHeightInPoints(DATA_FONT_HEIGHT);
        font.setBold(true);
        if (isPass) {
            font.setColor(IndexedColors.DARK_GREEN.getIndex());
        } else {
            font.setColor(IndexedColors.DARK_RED.getIndex());
        }
        style.setFont(font);

        // 对齐
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        return style;
    }

    /**
     * 自动调整列宽
     */
    private static void autoSizeColumns(Sheet sheet, int columnCount) {
        for (int i = 0; i < columnCount; i++) {
            sheet.autoSizeColumn(i);
            // 设置最小和最大列宽
            int width = sheet.getColumnWidth(i);
            if (width < 2000) {
                sheet.setColumnWidth(i, 2000);
            } else if (width > 6000) {
                sheet.setColumnWidth(i, 6000);
            }
        }
    }
}
