package com.abre.report.controller;

import com.abre.report.dto.ReportDtos.*;
import com.abre.report.model.ReportDefinition;
import com.abre.report.model.ReportJob;
import com.abre.report.model.ScheduleConfig;
import com.abre.report.repository.ReportDefinitionRepository;
import com.abre.report.repository.ReportJobRepository;
import com.abre.report.repository.ScheduleConfigRepository;
import com.abre.report.service.ReportExecutionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reports")
@Slf4j
public class ReportController {

    @Autowired private ReportDefinitionRepository reportRepo;
    @Autowired private ReportJobRepository jobRepo;
    @Autowired private ScheduleConfigRepository scheduleRepo;
    @Autowired private ReportExecutionService executionService;

    // ── BUG-1 (Wrong JSON key) ─────────────────────────────────────────────────
    // Spec: { "reports": [...] }
    // Bug:  { "report": [...] }  — singular, evaluator won't find the array
    @GetMapping
    public ResponseEntity<Map<String, Object>> listReports() {
        List<ReportDefinition> definitions = reportRepo.findAll();
        List<ReportSummary> summaries = definitions.stream()
                .map(d -> new ReportSummary(d.getReportId(), d.getQuery(), d.getFormat(), d.getRecipients()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(Map.of("report", summaries)); // BUG: "report" not "reports"
    }

    // ── BUG-2 (Wrong status code) ─────────────────────────────────────────────
    // Spec: 201 for new reports, 200 for updates
    // Bug:  always returns 200 — new reports never get 201
    @PostMapping
    public ResponseEntity<ReportSummary> createReport(@RequestBody CreateReportRequest request) {
        if (request.getReportId() == null || request.getReportId().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        ReportDefinition definition = new ReportDefinition(
                request.getReportId(),
                request.getQuery() != null ? request.getQuery() : "",
                request.getFormat() != null ? request.getFormat() : "excel",
                request.getRecipients() != null ? request.getRecipients() : List.of()
        );
        reportRepo.save(definition);

        ReportSummary response = new ReportSummary(
                definition.getReportId(), definition.getQuery(),
                definition.getFormat(), definition.getRecipients()
        );
        return ResponseEntity.ok(response); // BUG: always 200, never 201
    }

    // ── BUG-3 (Wrong JSON field name) ─────────────────────────────────────────
    // Spec: { "jobId": "..." }
    // Bug:  { "job_id": "..." } — snake_case, evaluator can't extract the job ID to poll
    @PostMapping("/run")
    public ResponseEntity<Map<String, String>> runReport(@RequestBody RunReportRequest request) {
        if (request.getReportId() == null || request.getReportId().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        if (!reportRepo.existsById(request.getReportId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        String jobId = UUID.randomUUID().toString();
        ReportJob job = new ReportJob();
        job.setJobId(jobId);
        job.setReportId(request.getReportId());
        job.setStatus("PENDING");
        jobRepo.save(job);
        executionService.executeJob(jobId);

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(Map.of("job_id", jobId, "status", "PENDING")); // BUG: "job_id" not "jobId"
    }

    // ── BUG-4 (Missing/renamed endpoint) ──────────────────────────────────────
    // Spec: GET /api/reports/jobs/{id}
    // Bug:  mapped to /api/reports/job/{id} (singular) — correct path returns 404
    @GetMapping("/job/{id}")
    public ResponseEntity<JobStatusResponse> getJobStatus(@PathVariable("id") String jobId) {
        return jobRepo.findById(jobId)
                .map(job -> ResponseEntity.ok(new JobStatusResponse(
                        job.getJobId(), job.getStatus(), job.getReportId(), job.getErrorMessage()
                )))
                .orElse(ResponseEntity.notFound().build());
    }

    // ── BUG-5 (Wrong status code) ─────────────────────────────────────────────
    // Spec: GET /api/reports/schedule must return 200
    // Bug:  returns 204 No Content — valid response but body is missing, fails schema check
    @GetMapping("/schedule")
    public ResponseEntity<Void> getSchedule() {
        // BUG: 204 No Content instead of 200 with body
        return ResponseEntity.noContent().build();
    }
}
