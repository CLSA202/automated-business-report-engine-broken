package com.abre.report.service;

import com.abre.report.model.ReportDefinition;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class PdfReportService {

    private static final DeviceRgb HEADER_COLOR = new DeviceRgb(30, 58, 138);
    private static final DeviceRgb ROW_ALT_COLOR = new DeviceRgb(240, 244, 255);

    public byte[] generateReport(ReportDefinition report, List<Map<String, Object>> data) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(out);
        PdfDocument pdf = new PdfDocument(writer);

        try (Document document = new Document(pdf)) {
            // Title
            Paragraph title = new Paragraph("Business Report: " + report.getReportId())
                    .setFontSize(18)
                    .setBold()
                    .setFontColor(HEADER_COLOR)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(title);

            // Meta info
            Paragraph meta = new Paragraph(
                    "Generated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                    + "  |  Query: " + report.getQuery()
                    + "  |  Format: " + report.getFormat().toUpperCase())
                    .setFontSize(9)
                    .setFontColor(ColorConstants.GRAY)
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(meta);

            document.add(new Paragraph("\n"));

            if (data == null || data.isEmpty()) {
                document.add(new Paragraph("No data available for this report.")
                        .setFontSize(12)
                        .setFontColor(ColorConstants.GRAY));
            } else {
                List<String> columns = List.copyOf(data.get(0).keySet());

                // Create table with equal column widths
                Table table = new Table(UnitValue.createPercentArray(columns.size()))
                        .setWidth(UnitValue.createPercentValue(100));

                // Header row
                for (String col : columns) {
                    Cell headerCell = new Cell()
                            .add(new Paragraph(col).setBold().setFontColor(ColorConstants.WHITE).setFontSize(10))
                            .setBackgroundColor(HEADER_COLOR)
                            .setPadding(6);
                    table.addHeaderCell(headerCell);
                }

                // Data rows
                for (int i = 0; i < data.size(); i++) {
                    Map<String, Object> record = data.get(i);
                    DeviceRgb rowColor = (i % 2 == 0) ? null : ROW_ALT_COLOR;
                    for (String col : columns) {
                        Object value = record.get(col);
                        Cell dataCell = new Cell()
                                .add(new Paragraph(value != null ? value.toString() : "").setFontSize(9))
                                .setPadding(5);
                        if (rowColor != null) {
                            dataCell.setBackgroundColor(rowColor);
                        }
                        table.addCell(dataCell);
                    }
                }

                document.add(table);
            }

            // Footer
            document.add(new Paragraph("\n"));
            document.add(new Paragraph("Recipients: " + String.join(", ", report.getRecipients()))
                    .setFontSize(9)
                    .setFontColor(ColorConstants.GRAY));
        }

        return out.toByteArray();
    }
}
