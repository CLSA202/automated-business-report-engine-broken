package com.abre.report.repository;

import com.abre.report.model.ReportJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportJobRepository extends JpaRepository<ReportJob, String> {
    List<ReportJob> findByReportIdOrderByCreatedAtDesc(String reportId);
    List<ReportJob> findByStatus(String status);
}
