package com.hospital.hms.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "lab_test_requests")
public class LabTestRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id")
    private Appointment appointment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "catalog_test_id", nullable = false)
    private LabTestCatalog labTestCatalog;

    @Column(name = "priority", nullable = false)
    private String priority = "NORMAL"; // NORMAL, URGENT

    @Column(name = "clinical_notes", columnDefinition = "TEXT")
    private String clinicalNotes;

    @Column(name = "request_date", nullable = false)
    private LocalDate requestDate = LocalDate.now();

    @Column(name = "status", nullable = false)
    private String status = "PENDING"; // PENDING, ACCEPTED, REJECTED, SAMPLE_PENDING, SAMPLE_COLLECTED, PROCESSING, COMPLETED, CANCELLED

    @Column(name = "rejection_reason")
    private String rejectionReason;

    public LabTestRequest() {
    }

    public LabTestRequest(Patient patient, Doctor doctor, Appointment appointment, LabTestCatalog labTestCatalog, String priority, String clinicalNotes, LocalDate requestDate, String status, String rejectionReason) {
        this.patient = patient;
        this.doctor = doctor;
        this.appointment = appointment;
        this.labTestCatalog = labTestCatalog;
        this.priority = priority;
        this.clinicalNotes = clinicalNotes;
        this.requestDate = requestDate != null ? requestDate : LocalDate.now();
        this.status = status != null ? status : "PENDING";
        this.rejectionReason = rejectionReason;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public void setAppointment(Appointment appointment) {
        this.appointment = appointment;
    }

    public LabTestCatalog getLabTestCatalog() {
        return labTestCatalog;
    }

    public void setLabTestCatalog(LabTestCatalog labTestCatalog) {
        this.labTestCatalog = labTestCatalog;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getClinicalNotes() {
        return clinicalNotes;
    }

    public void setClinicalNotes(String clinicalNotes) {
        this.clinicalNotes = clinicalNotes;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDate requestDate) {
        this.requestDate = requestDate;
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
}
