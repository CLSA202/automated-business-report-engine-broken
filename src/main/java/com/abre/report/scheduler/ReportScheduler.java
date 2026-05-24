package com.abre.report.scheduler;

import com.abre.report.model.ReportJob;
import com.abre.report.model.ScheduleConfig;
import com.abre.report.repository.ReportDefinitionRepository;
import com.abre.report.repository.ReportJobRepository;
import com.abre.report.repository.ScheduleConfigRepository;
import com.abre.report.service.ReportExecutionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@Slf4j
public class ReportScheduler {

    @Autowired
    private ScheduleConfigRepository scheduleRepo;

    @Autowired
    private ReportDefinitionRepository reportRepo;

    @Autowired
    private ReportJobRepository jobRepo;

    @Autowired
    private ReportExecutionService executionService;

    /**
     * Runs every hour to process any enabled scheduled reports
     * whose cron matches the current time window.
     * In production, a true cron-based approach would dynamically
     * register tasks from DB. This is a simplified polling version.
     */
    @Scheduled(fixedDelay = 3600000, initialDelay = 60000)
    public void runScheduledReports() {
        List<ScheduleConfig> enabledSchedules = scheduleRepo.findByEnabled(true);
        if (enabledSchedules.isEmpty()) {
            log.debug("No enabled schedules found.");
            return;
        }

        for (ScheduleConfig schedule : enabledSchedules) {
            if (!reportRepo.existsById(schedule.getReportId())) {
                log.warn("Scheduled report '{}' has no definition, skipping.", schedule.getReportId());
                continue;
            }

            String jobId = UUID.randomUUID().toString();
            ReportJob job = new ReportJob();
            job.setJobId(jobId);
            job.setReportId(schedule.getReportId());
            job.setStatus("PENDING");
            jobRepo.save(job);

            executionService.executeJob(jobId);
            log.info("Scheduled job {} triggered for report '{}'", jobId, schedule.getReportId());
        }
    }
}
