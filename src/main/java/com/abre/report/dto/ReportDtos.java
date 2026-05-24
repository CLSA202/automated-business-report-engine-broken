package com.abre.report.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

public class ReportDtos {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateReportRequest {
        private String reportId;
        private String query;
        private String format;
        private List<String> recipients;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RunReportRequest {
        private String reportId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RunReportResponse {
        private String jobId;
        private String status;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class JobStatusResponse {
        private String jobId;
        private String status;
        private String reportId;
        private String errorMessage;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReportListResponse {
        private List<ReportSummary> reports;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReportSummary {
        private String reportId;
        private String query;
        private String format;
        private List<String> recipients;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScheduleEntry {
        private String reportId;
        private String cronExpression;
        private boolean enabled;
        private String description;
        private String timezone;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScheduleResponse {
        private List<ScheduleEntry> schedules;
        private String defaultTimezone;
        private boolean schedulingEnabled;
    }
}
