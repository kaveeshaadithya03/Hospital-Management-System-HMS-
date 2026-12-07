package com.hospital.hms.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "lab_results")
public class LabResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_request_id", nullable = false)
    private LabTestRequest testRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sample_id")
    private LabSample sample;

    @Column(name = "technician_name", nullable = false)
    private String technicianName;

    @Column(name = "result_date", nullable = false)
    private LocalDate resultDate = LocalDate.now();

    @Column(name = "status", nullable = false)
    private String status = "DRAFT"; // DRAFT, FINALIZED

    @Column(name = "reviewer_name")
    private String reviewerName;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @OneToMany(mappedBy = "labResult", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LabResultParameter> parameters = new ArrayList<>();

    public LabResult() {
    }

    public LabResult(LabTestRequest testRequest, LabSample sample, String technicianName, LocalDate resultDate, String status, String reviewerName, LocalDateTime verifiedAt, String notes) {
        this.testRequest = testRequest;
        this.sample = sample;
        this.technicianName = technicianName;
        this.resultDate = resultDate != null ? resultDate : LocalDate.now();
        this.status = status != null ? status : "DRAFT";
        this.reviewerName = reviewerName;
        this.verifiedAt = verifiedAt;
        this.notes = notes;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LabTestRequest getTestRequest() {
        return testRequest;
    }

    public void setTestRequest(LabTestRequest testRequest) {
        this.testRequest = testRequest;
    }

    public LabSample getSample() {
        return sample;
    }

    public void setSample(LabSample sample) {
        this.sample = sample;
    }

    public String getTechnicianName() {
        return technicianName;
    }

    public void setTechnicianName(String technicianName) {
        this.technicianName = technicianName;
    }

    public LocalDate getResultDate() {
        return resultDate;
    }

    public void setResultDate(LocalDate resultDate) {
        this.resultDate = resultDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }

    public LocalDateTime getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(LocalDateTime verifiedAt) {
        this.verifiedAt = verifiedAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public List<LabResultParameter> getParameters() {
        return parameters;
    }

    public void setParameters(List<LabResultParameter> parameters) {
        this.parameters = parameters;
    }

    public void addParameter(LabResultParameter parameter) {
        parameters.add(parameter);
        parameter.setLabResult(this);
    }
}
