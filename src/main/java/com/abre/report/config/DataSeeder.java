package com.abre.report.config;

import com.abre.report.model.ReportDefinition;
import com.abre.report.model.ScheduleConfig;
import com.abre.report.repository.ReportDefinitionRepository;
import com.abre.report.repository.ScheduleConfigRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private ReportDefinitionRepository reportRepo;

    @Autowired
    private ScheduleConfigRepository scheduleRepo;

    @Override
    public void run(String... args) {
        seedReports();
        seedSchedules();
    }

    private void seedReports() {
        if (reportRepo.count() > 0) {
            log.info("Reports already seeded, skipping.");
            return;
        }

        reportRepo.saveAll(List.of(
            new ReportDefinition(
                "monthly_summary",
                "SELECT month, revenue, expenses FROM monthly_stats ORDER BY month",
                "excel",
                List.of("finance@company.com", "ceo@company.com")
            ),
            new ReportDefinition(
                "weekly_signups",
                "SELECT date, new_users, conversions FROM user_events WHERE type='signup'",
                "pdf",
                List.of("marketing@company.com")
            ),
            new ReportDefinition(
                "quarterly_sales",
                "SELECT region, product, total_sales FROM sales WHERE quarter=CURRENT_QUARTER",
                "excel",
                List.of("sales@company.com", "vp-sales@company.com")
            )
        ));

        log.info("Seeded {} default report definitions.", reportRepo.count());
    }

    private void seedSchedules() {
        if (scheduleRepo.count() > 0) {
            log.info("Schedules already seeded, skipping.");
            return;
        }

        scheduleRepo.saveAll(List.of(
            new ScheduleConfig(null, "monthly_summary", "0 0 1 * *", true, "Run on the 1st of every month", "UTC"),
            new ScheduleConfig(null, "weekly_signups", "0 8 * * MON", true, "Every Monday at 8 AM UTC", "UTC"),
            new ScheduleConfig(null, "quarterly_sales", "0 0 1 1,4,7,10 *", true, "First day of each quarter", "UTC")
        ));

        log.info("Seeded {} schedule configs.", scheduleRepo.count());
    }
}
