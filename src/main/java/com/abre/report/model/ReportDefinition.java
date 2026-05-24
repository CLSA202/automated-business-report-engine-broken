package com.abre.report.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "report_definitions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportDefinition {

    @Id
    @Column(name = "report_id")
    private String reportId;

    @Column(nullable = false)
    private String query;

    @Column(nullable = false)
    private String format;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "report_recipients", joinColumns = @JoinColumn(name = "report_id"))
    @Column(name = "recipient")
    private List<String> recipients;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
