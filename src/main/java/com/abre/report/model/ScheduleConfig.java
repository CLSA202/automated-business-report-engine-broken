package com.abre.report.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "schedule_config")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_id", nullable = false)
    private String reportId;

    @Column(name = "cron_expression", nullable = false)
    private String cronExpression;

    @Column(name = "enabled")
    private boolean enabled = true;

    @Column(name = "description")
    private String description;

    @Column(name = "timezone")
    private String timezone = "UTC";
}
