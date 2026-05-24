package com.abre.report.service;

import com.abre.report.model.ReportDefinition;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class ExcelReportService {

    public byte[] generateReport(ReportDefinition report, List<Map<String, Object>> data) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Report");

            // Title row style
            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            titleStyle.setFont(titleFont);
            titleStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            titleStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font whiteTitleFont = workbook.createFont();
            whiteTitleFont.setBold(true);
            whiteTitleFont.setFontHeightInPoints((short) 14);
            whiteTitleFont.setColor(IndexedColors.WHITE.getIndex());
            titleStyle.setFont(whiteTitleFont);

            // Header style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);

            // Meta row
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Report: " + report.getReportId());
            titleCell.setCellStyle(titleStyle);

            Row generatedRow = sheet.createRow(1);
            generatedRow.createCell(0).setCellValue("Generated: " + LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            generatedRow.createCell(1).setCellValue("Query: " + report.getQuery());

            sheet.createRow(2); // spacer

            if (data == null || data.isEmpty()) {
                Row noDataRow = sheet.createRow(3);
                noDataRow.createCell(0).setCellValue("No data available for this report.");
            } else {
                // Header row from first record keys
                List<String> columns = List.copyOf(data.get(0).keySet());
                Row headerRow = sheet.createRow(3);
                for (int i = 0; i < columns.size(); i++) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(columns.get(i));
                    cell.setCellStyle(headerStyle);
                }

                // Data rows
                for (int rowIdx = 0; rowIdx < data.size(); rowIdx++) {
                    Row dataRow = sheet.createRow(4 + rowIdx);
                    Map<String, Object> record = data.get(rowIdx);
                    for (int colIdx = 0; colIdx < columns.size(); colIdx++) {
                        Object value = record.get(columns.get(colIdx));
                        Cell cell = dataRow.createCell(colIdx);
                        if (value != null) {
                            cell.setCellValue(value.toString());
                        }
                    }
                }

                // Auto-size columns
                for (int i = 0; i < columns.size(); i++) {
                    sheet.autoSizeColumn(i);
                }
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }
}
