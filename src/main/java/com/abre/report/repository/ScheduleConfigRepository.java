package com.abre.report.repository;

import com.abre.report.model.ScheduleConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScheduleConfigRepository extends JpaRepository<ScheduleConfig, Long> {
    List<ScheduleConfig> findByEnabled(boolean enabled);
    List<ScheduleConfig> findByReportId(String reportId);
}
