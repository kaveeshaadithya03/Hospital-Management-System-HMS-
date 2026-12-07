package com.hospital.hms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class LabDTOs {

    public static class CatalogDTO {
        private Long id;
        @NotBlank private String testName;
        @NotBlank private String category;
        private String description;
        @NotNull private BigDecimal cost;
        private boolean active = true;

        public CatalogDTO() {}
        public CatalogDTO(Long id, String testName, String category, String description, BigDecimal cost, boolean active) {
            this.id = id; this.testName = testName; this.category = category; this.description = description; this.cost = cost; this.active = active;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTestName() { return testName; }
        public void setTestName(String testName) { this.testName = testName; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public BigDecimal getCost() { return cost; }
        public void setCost(BigDecimal cost) { this.cost = cost; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
    }

    public static class RequestDTO {
        private Long id;
        @NotNull private Long patientId;
        private String patientName;
        @NotNull private Long doctorId;
        private String doctorName;
        private Long appointmentId;
        @NotNull private Long catalogTestId;
        private String testName;
        private String testCategory;
        private String priority = "NORMAL";
        private String clinicalNotes;
        private LocalDate requestDate;
        private String status = "PENDING";
        private String rejectionReason;

        public RequestDTO() {}
        public RequestDTO(Long id, Long patientId, String patientName, Long doctorId, String doctorName, Long appointmentId, Long catalogTestId, String testName, String testCategory, String priority, String clinicalNotes, LocalDate requestDate, String status, String rejectionReason) {
            this.id = id; this.patientId = patientId; this.patientName = patientName; this.doctorId = doctorId; this.doctorName = doctorName;
            this.appointmentId = appointmentId; this.catalogTestId = catalogTestId; this.testName = testName; this.testCategory = testCategory;
            this.priority = priority; this.clinicalNotes = clinicalNotes; this.requestDate = requestDate; this.status = status; this.rejectionReason = rejectionReason;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getPatientId() { return patientId; }
        public void setPatientId(Long patientId) { this.patientId = patientId; }
        public String getPatientName() { return patientName; }
        public void setPatientName(String patientName) { this.patientName = patientName; }
        public Long getDoctorId() { return doctorId; }
        public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
        public String getDoctorName() { return doctorName; }
        public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
        public Long getAppointmentId() { return appointmentId; }
        public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }
        public Long getCatalogTestId() { return catalogTestId; }
        public void setCatalogTestId(Long catalogTestId) { this.catalogTestId = catalogTestId; }
        public String getTestName() { return testName; }
        public void setTestName(String testName) { this.testName = testName; }
        public String getTestCategory() { return testCategory; }
        public void setTestCategory(String testCategory) { this.testCategory = testCategory; }
        public String getPriority() { return priority; }
        public void setPriority(String priority) { this.priority = priority; }
        public String getClinicalNotes() { return clinicalNotes; }
        public void setClinicalNotes(String clinicalNotes) { this.clinicalNotes = clinicalNotes; }
        public LocalDate getRequestDate() { return requestDate; }
        public void setRequestDate(LocalDate requestDate) { this.requestDate = requestDate; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getRejectionReason() { return rejectionReason; }
        public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    }

    public static class SampleDTO {
        private Long id;
        @NotNull private Long testRequestId;
        private Long patientId;
        private String patientName;
        private String testName;
        @NotBlank private String sampleType;
        private LocalDate collectionDate;
        private LocalTime collectionTime;
        @NotBlank private String collectedBy;
        private String status = "PENDING";
        private String rejectionReason;
        private String notes;

        public SampleDTO() {}
        public SampleDTO(Long id, Long testRequestId, Long patientId, String patientName, String testName, String sampleType, LocalDate collectionDate, LocalTime collectionTime, String collectedBy, String status, String rejectionReason, String notes) {
            this.id = id; this.testRequestId = testRequestId; this.patientId = patientId; this.patientName = patientName; this.testName = testName;
            this.sampleType = sampleType; this.collectionDate = collectionDate; this.collectionTime = collectionTime; this.collectedBy = collectedBy;
            this.status = status; this.rejectionReason = rejectionReason; this.notes = notes;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getTestRequestId() { return testRequestId; }
        public void setTestRequestId(Long testRequestId) { this.testRequestId = testRequestId; }
        public Long getPatientId() { return patientId; }
        public void setPatientId(Long patientId) { this.patientId = patientId; }
        public String getPatientName() { return patientName; }
        public void setPatientName(String patientName) { this.patientName = patientName; }
        public String getTestName() { return testName; }
        public void setTestName(String testName) { this.testName = testName; }
        public String getSampleType() { return sampleType; }
        public void setSampleType(String sampleType) { this.sampleType = sampleType; }
        public LocalDate getCollectionDate() { return collectionDate; }
        public void setCollectionDate(LocalDate collectionDate) { this.collectionDate = collectionDate; }
        public LocalTime getCollectionTime() { return collectionTime; }
        public void setCollectionTime(LocalTime collectionTime) { this.collectionTime = collectionTime; }
        public String getCollectedBy() { return collectedBy; }
        public void setCollectedBy(String collectedBy) { this.collectedBy = collectedBy; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getRejectionReason() { return rejectionReason; }
        public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    public static class ParameterDTO {
        private Long id;
        @NotBlank private String parameterName;
        @NotBlank private String resultValue;
        private String unit;
        private String referenceRange;
        private String interpretation;
        private String abnormalStatus = "NORMAL";

        public ParameterDTO() {}
        public ParameterDTO(Long id, String parameterName, String resultValue, String unit, String referenceRange, String interpretation, String abnormalStatus) {
            this.id = id; this.parameterName = parameterName; this.resultValue = resultValue; this.unit = unit; this.referenceRange = referenceRange; this.interpretation = interpretation; this.abnormalStatus = abnormalStatus;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getParameterName() { return parameterName; }
        public void setParameterName(String parameterName) { this.parameterName = parameterName; }
        public String getResultValue() { return resultValue; }
        public void setResultValue(String resultValue) { this.resultValue = resultValue; }
        public String getUnit() { return unit; }
        public void setUnit(String unit) { this.unit = unit; }
        public String getReferenceRange() { return referenceRange; }
        public void setReferenceRange(String referenceRange) { this.referenceRange = referenceRange; }
        public String getInterpretation() { return interpretation; }
        public void setInterpretation(String interpretation) { this.interpretation = interpretation; }
        public String getAbnormalStatus() { return abnormalStatus; }
        public void setAbnormalStatus(String abnormalStatus) { this.abnormalStatus = abnormalStatus; }
    }

    public static class ResultDTO {
        private Long id;
        @NotNull private Long testRequestId;
        private Long sampleId;
        private Long patientId;
        private String patientName;
        private String doctorName;
        private String testName;
        private String testCategory;
        @NotBlank private String technicianName;
        private LocalDate resultDate;
        private String status = "DRAFT";
        private String reviewerName;
        private LocalDateTime verifiedAt;
        private String notes;
        private List<ParameterDTO> parameters = new ArrayList<>();

        public ResultDTO() {}
        public ResultDTO(Long id, Long testRequestId, Long sampleId, Long patientId, String patientName, String doctorName, String testName, String testCategory, String technicianName, LocalDate resultDate, String status, String reviewerName, LocalDateTime verifiedAt, String notes, List<ParameterDTO> parameters) {
            this.id = id; this.testRequestId = testRequestId; this.sampleId = sampleId; this.patientId = patientId; this.patientName = patientName;
            this.doctorName = doctorName; this.testName = testName; this.testCategory = testCategory; this.technicianName = technicianName;
            this.resultDate = resultDate; this.status = status; this.reviewerName = reviewerName; this.verifiedAt = verifiedAt; this.notes = notes;
            this.parameters = parameters != null ? parameters : new ArrayList<>();
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getTestRequestId() { return testRequestId; }
        public void setTestRequestId(Long testRequestId) { this.testRequestId = testRequestId; }
        public Long getSampleId() { return sampleId; }
        public void setSampleId(Long sampleId) { this.sampleId = sampleId; }
        public Long getPatientId() { return patientId; }
        public void setPatientId(Long patientId) { this.patientId = patientId; }
        public String getPatientName() { return patientName; }
        public void setPatientName(String patientName) { this.patientName = patientName; }
        public String getDoctorName() { return doctorName; }
        public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
        public String getTestName() { return testName; }
        public void setTestName(String testName) { this.testName = testName; }
        public String getTestCategory() { return testCategory; }
        public void setTestCategory(String testCategory) { this.testCategory = testCategory; }
        public String getTechnicianName() { return technicianName; }
        public void setTechnicianName(String technicianName) { this.technicianName = technicianName; }
        public LocalDate getResultDate() { return resultDate; }
        public void setResultDate(LocalDate resultDate) { this.resultDate = resultDate; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getReviewerName() { return reviewerName; }
        public void setReviewerName(String reviewerName) { this.reviewerName = reviewerName; }
        public LocalDateTime getVerifiedAt() { return verifiedAt; }
        public void setVerifiedAt(LocalDateTime verifiedAt) { this.verifiedAt = verifiedAt; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
        public List<ParameterDTO> getParameters() { return parameters; }
        public void setParameters(List<ParameterDTO> parameters) { this.parameters = parameters; }
    }

    public static class ReportDTO {
        private Long id;
        private String reportNumber;
        private Long labResultId;
        private LocalDateTime generatedAt;
        private String generatedBy;
        private ResultDTO labResult;

        public ReportDTO() {}
        public ReportDTO(Long id, String reportNumber, Long labResultId, LocalDateTime generatedAt, String generatedBy, ResultDTO labResult) {
            this.id = id; this.reportNumber = reportNumber; this.labResultId = labResultId; this.generatedAt = generatedAt; this.generatedBy = generatedBy; this.labResult = labResult;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getReportNumber() { return reportNumber; }
        public void setReportNumber(String reportNumber) { this.reportNumber = reportNumber; }
        public Long getLabResultId() { return labResultId; }
        public void setLabResultId(Long labResultId) { this.labResultId = labResultId; }
        public LocalDateTime getGeneratedAt() { return generatedAt; }
        public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }
        public String getGeneratedBy() { return generatedBy; }
        public void setGeneratedBy(String generatedBy) { this.generatedBy = generatedBy; }
        public ResultDTO getLabResult() { return labResult; }
        public void setLabResult(ResultDTO labResult) { this.labResult = labResult; }
    }

    public static class StatsDTO {
        private long totalRequests;
        private long pendingRequests;
        private long samplesAwaitingCollection;
        private long samplesCollected;
        private long testsProcessing;
        private long completedTests;
        private long pendingResultVerification;
        private long rejectedSamples;
        private List<RequestDTO> recentRequests;

        public StatsDTO() {}
        public StatsDTO(long totalRequests, long pendingRequests, long samplesAwaitingCollection, long samplesCollected, long testsProcessing, long completedTests, long pendingResultVerification, long rejectedSamples, List<RequestDTO> recentRequests) {
            this.totalRequests = totalRequests; this.pendingRequests = pendingRequests; this.samplesAwaitingCollection = samplesAwaitingCollection;
            this.samplesCollected = samplesCollected; this.testsProcessing = testsProcessing; this.completedTests = completedTests;
            this.pendingResultVerification = pendingResultVerification; this.rejectedSamples = rejectedSamples; this.recentRequests = recentRequests;
        }

        public long getTotalRequests() { return totalRequests; }
        public void setTotalRequests(long totalRequests) { this.totalRequests = totalRequests; }
        public long getPendingRequests() { return pendingRequests; }
        public void setPendingRequests(long pendingRequests) { this.pendingRequests = pendingRequests; }
        public long getSamplesAwaitingCollection() { return samplesAwaitingCollection; }
        public void setSamplesAwaitingCollection(long samplesAwaitingCollection) { this.samplesAwaitingCollection = samplesAwaitingCollection; }
        public long getSamplesCollected() { return samplesCollected; }
        public void setSamplesCollected(long samplesCollected) { this.samplesCollected = samplesCollected; }
        public long getTestsProcessing() { return testsProcessing; }
        public void setTestsProcessing(long testsProcessing) { this.testsProcessing = testsProcessing; }
        public long getCompletedTests() { return completedTests; }
        public void setCompletedTests(long completedTests) { this.completedTests = completedTests; }
        public long getPendingResultVerification() { return pendingResultVerification; }
        public void setPendingResultVerification(long pendingResultVerification) { this.pendingResultVerification = pendingResultVerification; }
        public long getRejectedSamples() { return rejectedSamples; }
        public void setRejectedSamples(long rejectedSamples) { this.rejectedSamples = rejectedSamples; }
        public List<RequestDTO> getRecentRequests() { return recentRequests; }
        public void setRecentRequests(List<RequestDTO> recentRequests) { this.recentRequests = recentRequests; }
    }
}
