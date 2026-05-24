package com.abre.report.service;

import com.abre.report.model.ReportDefinition;
import com.abre.report.model.ReportJob;
import com.abre.report.repository.ReportDefinitionRepository;
import com.abre.report.repository.ReportJobRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Slf4j
public class ReportExecutionService {

    @Autowired
    private ReportDefinitionRepository reportRepo;

    @Autowired
    private ReportJobRepository jobRepo;

    @Autowired
    private ExcelReportService excelService;

    @Autowired
    private PdfReportService pdfService;

    @Autowired
    private EmailService emailService;

    @Async
    public void executeJob(String jobId) {
        ReportJob job = jobRepo.findById(jobId).orElseThrow(() ->
                new IllegalArgumentException("Job not found: " + jobId));

        job.setStatus("RUNNING");
        job.setStartedAt(LocalDateTime.now());
        jobRepo.save(job);

        try {
            ReportDefinition report = reportRepo.findById(job.getReportId()).orElseThrow(() ->
                    new IllegalArgumentException("Report definition not found: " + job.getReportId()));

            // Generate mock data — in production, this would execute the query
            List<Map<String, Object>> data = generateMockData(report.getReportId());

            byte[] reportBytes;
            String format = report.getFormat().toLowerCase();

            if ("pdf".equals(format)) {
                reportBytes = pdfService.generateReport(report, data);
            } else {
                // default to Excel
                reportBytes = excelService.generateReport(report, data);
            }

            // Send the report via email
            emailService.sendReport(report.getReportId(), reportBytes, format, report.getRecipients());

            job.setStatus("COMPLETED");
            job.setCompletedAt(LocalDateTime.now());
            job.setOutputPath("/reports/" + jobId + "." + format);
            jobRepo.save(job);

            log.info("Job {} completed successfully for report '{}'", jobId, report.getReportId());

        } catch (Exception e) {
            log.error("Job {} failed: {}", jobId, e.getMessage(), e);
            job.setStatus("FAILED");
            job.setCompletedAt(LocalDateTime.now());
            job.setErrorMessage(e.getMessage());
            jobRepo.save(job);
        }
    }

    private List<Map<String, Object>> generateMockData(String reportId) {
        List<Map<String, Object>> rows = new ArrayList<>();

        if (reportId.contains("monthly") || reportId.contains("summary")) {
            String[] months = {"January", "February", "March", "April", "May", "June"};
            Random rng = new Random(42);
            for (String month : months) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("Month", month);
                row.put("Revenue", "$" + (50000 + rng.nextInt(100000)));
                row.put("Expenses", "$" + (20000 + rng.nextInt(50000)));
                row.put("Profit Margin", (10 + rng.nextInt(40)) + "%");
                row.put("Active Users", 1000 + rng.nextInt(9000));
                row.put("New Signups", 50 + rng.nextInt(500));
                rows.add(row);
            }
        } else {
            // Generic sample data
            for (int i = 1; i <= 10; i++) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("ID", i);
                row.put("Name", "Record " + i);
                row.put("Value", Math.round(Math.random() * 10000) / 100.0);
                row.put("Status", i % 2 == 0 ? "Active" : "Inactive");
                row.put("Created", LocalDateTime.now().minusDays(i).toString());
                rows.add(row);
            }
        }

        return rows;
    }
}
