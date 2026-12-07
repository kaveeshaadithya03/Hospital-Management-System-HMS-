package com.hospital.hms.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "lab_samples")
public class LabSample {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_request_id", nullable = false)
    private LabTestRequest testRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(name = "sample_type", nullable = false)
    private String sampleType; // Blood, Urine, Stool, Swab, Other

    @Column(name = "collection_date", nullable = false)
    private LocalDate collectionDate = LocalDate.now();

    @Column(name = "collection_time", nullable = false)
    private LocalTime collectionTime = LocalTime.now();

    @Column(name = "collected_by", nullable = false)
    private String collectedBy;

    @Column(name = "status", nullable = false)
    private String status = "PENDING"; // PENDING, COLLECTED, RECEIVED, REJECTED

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    public LabSample() {
    }

    public LabSample(LabTestRequest testRequest, Patient patient, String sampleType, LocalDate collectionDate, LocalTime collectionTime, String collectedBy, String status, String rejectionReason, String notes) {
        this.testRequest = testRequest;
        this.patient = patient;
        this.sampleType = sampleType;
        this.collectionDate = collectionDate != null ? collectionDate : LocalDate.now();
        this.collectionTime = collectionTime != null ? collectionTime : LocalTime.now();
        this.collectedBy = collectedBy;
        this.status = status != null ? status : "PENDING";
        this.rejectionReason = rejectionReason;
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

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public String getSampleType() {
        return sampleType;
    }

    public void setSampleType(String sampleType) {
        this.sampleType = sampleType;
    }

    public LocalDate getCollectionDate() {
        return collectionDate;
    }

    public void setCollectionDate(LocalDate collectionDate) {
        this.collectionDate = collectionDate;
    }

    public LocalTime getCollectionTime() {
        return collectionTime;
    }

    public void setCollectionTime(LocalTime collectionTime) {
        this.collectionTime = collectionTime;
    }

    public String getCollectedBy() {
        return collectedBy;
    }

    public void setCollectedBy(String collectedBy) {
        this.collectedBy = collectedBy;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
