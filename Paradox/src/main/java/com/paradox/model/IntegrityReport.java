package com.paradox.model;

import java.time.LocalDateTime;

public class IntegrityReport {

    private Long id;
    private Long studentId;
    private LocalDateTime generatedAt;
    private Double riskScore;
    private String riskLevel;
    private String summary;
    private String details;

    public IntegrityReport() {
    }

    public IntegrityReport(Long id, Long studentId, LocalDateTime generatedAt,
                           Double riskScore, String riskLevel,
                           String summary, String details) {
        this.id = id;
        this.studentId = studentId;
        this.generatedAt = generatedAt;
        this.riskScore = riskScore;
        this.riskLevel = riskLevel;
        this.summary = summary;
        this.details = details;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    public Double getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(Double riskScore) {
        this.riskScore = riskScore;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    @Override
    public String toString() {
        return "IntegrityReport{" +
                "studentId=" + studentId +
                ", generatedAt=" + generatedAt +
                ", riskScore=" + riskScore +
                ", riskLevel='" + riskLevel + '\'' +
                ", summary='" + summary + '\'' +
                '}';
    }
}

