package com.abre.report;

import com.abre.report.dto.ReportDtos.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ReportEngineIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String base() {
        return "http://localhost:" + port;
    }

    @Test
    void actuatorHealthReturns200() {
        ResponseEntity<Map> response = restTemplate.getForEntity(base() + "/actuator/health", Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void listReportsReturnsReportsArray() {
        ResponseEntity<ReportListResponse> response = restTemplate.getForEntity(base() + "/api/reports", ReportListResponse.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getReports()).isNotNull();
    }

    @Test
    void createAndRunReportLifecycle() throws InterruptedException {
        // 1. Create report
        CreateReportRequest create = new CreateReportRequest(
                "test_report_" + System.currentTimeMillis(),
                "SELECT * FROM test",
                "excel",
                List.of("test@example.com")
        );
        ResponseEntity<ReportSummary> createResp = restTemplate.postForEntity(base() + "/api/reports", create, ReportSummary.class);
        assertThat(createResp.getStatusCode().is2xxSuccessful()).isTrue();

        // 2. Run report
        RunReportRequest run = new RunReportRequest(create.getReportId());
        ResponseEntity<RunReportResponse> runResp = restTemplate.postForEntity(base() + "/api/reports/run", run, RunReportResponse.class);
        assertThat(runResp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(runResp.getBody().getJobId()).isNotBlank();

        // 3. Poll job status
        String jobId = runResp.getBody().getJobId();
        Thread.sleep(2000); // Allow async job to complete
        ResponseEntity<JobStatusResponse> statusResp = restTemplate.getForEntity(
                base() + "/api/reports/jobs/" + jobId, JobStatusResponse.class);
        assertThat(statusResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(statusResp.getBody().getStatus()).isIn("PENDING", "RUNNING", "COMPLETED");
    }

    @Test
    void getScheduleReturns200() {
        ResponseEntity<Map> response = restTemplate.getForEntity(base() + "/api/reports/schedule", Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}
