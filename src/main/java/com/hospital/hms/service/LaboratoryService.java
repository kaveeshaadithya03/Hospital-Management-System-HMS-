package com.hospital.hms.service;

import com.hospital.hms.dto.LabDTOs.*;
import com.hospital.hms.entity.*;
import com.hospital.hms.exception.ResourceNotFoundException;
import com.hospital.hms.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class LaboratoryService {

    private final LabTestCatalogRepository catalogRepository;
    private final LabTestRequestRepository requestRepository;
    private final LabSampleRepository sampleRepository;
    private final LabResultRepository resultRepository;
    private final LabReportRepository reportRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    public LaboratoryService(LabTestCatalogRepository catalogRepository,
                             LabTestRequestRepository requestRepository,
                             LabSampleRepository sampleRepository,
                             LabResultRepository resultRepository,
                             LabReportRepository reportRepository,
                             PatientRepository patientRepository,
                             DoctorRepository doctorRepository,
                             AppointmentRepository appointmentRepository) {
        this.catalogRepository = catalogRepository;
        this.requestRepository = requestRepository;
        this.sampleRepository = sampleRepository;
        this.resultRepository = resultRepository;
        this.reportRepository = reportRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
    }

    // CATALOG
    public List<CatalogDTO> getCatalogTests() {
        return catalogRepository.findAll().stream().map(this::mapCatalogToDTO).collect(Collectors.toList());
    }

    public CatalogDTO createCatalogTest(CatalogDTO dto) {
        LabTestCatalog c = new LabTestCatalog(dto.getTestName(), dto.getCategory(), dto.getDescription(), dto.getCost(), dto.isActive());
        return mapCatalogToDTO(catalogRepository.save(c));
    }

    // REQUESTS
    @Transactional
    public RequestDTO createTestRequest(RequestDTO dto) {
        Patient patient = patientRepository.findById(dto.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + dto.getPatientId()));
        Doctor doctor = doctorRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found: " + dto.getDoctorId()));
        LabTestCatalog catalog = catalogRepository.findById(dto.getCatalogTestId())
                .orElseThrow(() -> new ResourceNotFoundException("Catalog test not found: " + dto.getCatalogTestId()));

        LabTestRequest request = new LabTestRequest();
        request.setPatient(patient);
        request.setDoctor(doctor);
        if (dto.getAppointmentId() != null) {
            request.setAppointment(appointmentRepository.findById(dto.getAppointmentId()).orElse(null));
        }
        request.setLabTestCatalog(catalog);
        request.setPriority(dto.getPriority() != null ? dto.getPriority() : "NORMAL");
        request.setClinicalNotes(dto.getClinicalNotes());
        request.setRequestDate(dto.getRequestDate() != null ? dto.getRequestDate() : LocalDate.now());
        request.setStatus("PENDING");

        return mapRequestToDTO(requestRepository.save(request));
    }

    public List<RequestDTO> getAllTestRequests() {
        return requestRepository.findAll().stream().map(this::mapRequestToDTO).collect(Collectors.toList());
    }

    public RequestDTO getTestRequestById(Long id) {
        return mapRequestToDTO(requestRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Request not found: " + id)));
    }

    @Transactional
    public RequestDTO acceptTestRequest(Long id) {
        LabTestRequest req = requestRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Request not found: " + id));
        req.setStatus("ACCEPTED");
        return mapRequestToDTO(requestRepository.save(req));
    }

    @Transactional
    public RequestDTO rejectTestRequest(Long id, String reason) {
        LabTestRequest req = requestRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Request not found: " + id));
        req.setStatus("REJECTED");
        req.setRejectionReason(reason);
        return mapRequestToDTO(requestRepository.save(req));
    }

    @Transactional
    public RequestDTO cancelTestRequest(Long id) {
        LabTestRequest req = requestRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Request not found: " + id));
        req.setStatus("CANCELLED");
        return mapRequestToDTO(requestRepository.save(req));
    }

    // SAMPLES
    @Transactional
    public SampleDTO recordSampleCollection(SampleDTO dto) {
        LabTestRequest req = requestRepository.findById(dto.getTestRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Request not found: " + dto.getTestRequestId()));

        LabSample sample = new LabSample();
        sample.setTestRequest(req);
        sample.setPatient(req.getPatient());
        sample.setSampleType(dto.getSampleType());
        sample.setCollectionDate(dto.getCollectionDate() != null ? dto.getCollectionDate() : LocalDate.now());
        sample.setCollectionTime(dto.getCollectionTime() != null ? dto.getCollectionTime() : LocalTime.now());
        sample.setCollectedBy(dto.getCollectedBy());
        sample.setStatus("COLLECTED");
        sample.setNotes(dto.getNotes());

        LabSample saved = sampleRepository.save(sample);
        req.setStatus("SAMPLE_COLLECTED");
        requestRepository.save(req);

        return mapSampleToDTO(saved);
    }

    public List<SampleDTO> getAllSamples() {
        return sampleRepository.findAll().stream().map(this::mapSampleToDTO).collect(Collectors.toList());
    }

    public SampleDTO getSampleById(Long id) {
        return mapSampleToDTO(sampleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Sample not found: " + id)));
    }

    @Transactional
    public SampleDTO updateSampleStatus(Long id, String status, String rejectionReason) {
        LabSample sample = sampleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Sample not found: " + id));
        sample.setStatus(status);
        if (rejectionReason != null) sample.setRejectionReason(rejectionReason);
        return mapSampleToDTO(sampleRepository.save(sample));
    }

    // RESULTS
    @Transactional
    public ResultDTO enterTestResult(ResultDTO dto) {
        LabTestRequest req = requestRepository.findById(dto.getTestRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Request not found: " + dto.getTestRequestId()));

        LabSample sample = dto.getSampleId() != null ? sampleRepository.findById(dto.getSampleId()).orElse(null) : null;
        LabResult res = resultRepository.findByTestRequestId(dto.getTestRequestId()).orElse(new LabResult());

        res.setTestRequest(req);
        res.setSample(sample);
        res.setTechnicianName(dto.getTechnicianName());
        res.setResultDate(dto.getResultDate() != null ? dto.getResultDate() : LocalDate.now());
        res.setStatus("DRAFT");
        res.setNotes(dto.getNotes());
        res.getParameters().clear();

        if (dto.getParameters() != null) {
            for (ParameterDTO pDTO : dto.getParameters()) {
                LabResultParameter p = new LabResultParameter();
                p.setParameterName(pDTO.getParameterName());
                p.setResultValue(pDTO.getResultValue());
                p.setUnit(pDTO.getUnit());
                p.setReferenceRange(pDTO.getReferenceRange());
                p.setInterpretation(pDTO.getInterpretation());
                p.setAbnormalStatus(pDTO.getAbnormalStatus() != null ? pDTO.getAbnormalStatus() : "NORMAL");
                res.addParameter(p);
            }
        }

        LabResult saved = resultRepository.save(res);
        req.setStatus("PROCESSING");
        requestRepository.save(req);

        return mapResultToDTO(saved);
    }

    public List<ResultDTO> getAllResults() {
        return resultRepository.findAll().stream().map(this::mapResultToDTO).collect(Collectors.toList());
    }

    public ResultDTO getResultById(Long id) {
        return mapResultToDTO(resultRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Result not found: " + id)));
    }

    public ResultDTO getResultByTestRequestId(Long requestId) {
        return mapResultToDTO(resultRepository.findByTestRequestId(requestId).orElseThrow(() -> new ResourceNotFoundException("Result not found for req: " + requestId)));
    }

    @Transactional
    public ResultDTO finalizeTestResult(Long id, String reviewerName) {
        LabResult res = resultRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Result not found: " + id));
        res.setStatus("FINALIZED");
        res.setReviewerName(reviewerName);
        res.setVerifiedAt(LocalDateTime.now());

        LabResult saved = resultRepository.save(res);
        LabTestRequest req = saved.getTestRequest();
        req.setStatus("COMPLETED");
        requestRepository.save(req);

        generateReport(saved.getId(), reviewerName);
        return mapResultToDTO(saved);
    }

    // REPORTS
    @Transactional
    public ReportDTO generateReport(Long resultId, String generatedBy) {
        LabResult res = resultRepository.findById(resultId).orElseThrow(() -> new ResourceNotFoundException("Result not found: " + resultId));
        if (!"FINALIZED".equalsIgnoreCase(res.getStatus())) {
            throw new IllegalStateException("Cannot generate report for draft result.");
        }

        LabReport report = reportRepository.findByLabResultId(resultId).orElse(new LabReport());
        if (report.getReportNumber() == null) {
            report.setReportNumber("LAB-REP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        report.setLabResult(res);
        report.setGeneratedAt(LocalDateTime.now());
        report.setGeneratedBy(generatedBy != null ? generatedBy : "System");

        return mapReportToDTO(reportRepository.save(report));
    }

    public List<ReportDTO> getAllReports() {
        return reportRepository.findAll().stream().map(this::mapReportToDTO).collect(Collectors.toList());
    }

    public ReportDTO getReportById(Long id) {
        return mapReportToDTO(reportRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Report not found: " + id)));
    }

    // Generates a clean, formatted HTML Printable Report document byte array (100% built-in Java, zero external dependencies!)
    public byte[] generateReportPdf(Long reportId) {
        LabReport report = reportRepository.findById(reportId).orElseThrow(() -> new ResourceNotFoundException("Report not found: " + reportId));
        LabResult result = report.getLabResult();
        LabTestRequest req = result.getTestRequest();

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Laboratory Report</title>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; margin: 30px; color: #1e293b; }");
        html.append(".header { text-align: center; border-bottom: 2px solid #2563eb; padding-bottom: 12px; margin-bottom: 20px; }");
        html.append(".title { font-size: 22px; font-weight: bold; color: #2563eb; }");
        html.append(".sub { font-size: 12px; color: #64748b; margin-top: 4px; }");
        html.append(".section-title { font-size: 15px; font-weight: bold; margin-top: 20px; margin-bottom: 8px; color: #0f172a; border-bottom: 1px solid #e2e8f0; padding-bottom: 4px; }");
        html.append("table { width: 100%; border-collapse: collapse; margin-top: 10px; }");
        html.append("th, td { border: 1px solid #cbd5e1; padding: 10px; text-align: left; font-size: 13px; }");
        html.append("th { background-color: #f1f5f9; font-weight: bold; }");
        html.append(".high { color: #dc2626; font-weight: bold; }");
        html.append(".footer { margin-top: 40px; display: flex; justify-content: space-between; font-size: 13px; }");
        html.append("</style></head><body>");

        html.append("<div class='header'>");
        html.append("<div class='title'>CITY GENERAL HOSPITAL</div>");
        html.append("<div class='sub'>123 Healthcare Blvd, Colombo | Phone: +94 11 234 5678 | Email: lab@cityhospital.com</div>");
        html.append("</div>");

        html.append("<div style='display:flex; justify-size: space-between;'>");
        html.append("<div><strong>Report Number:</strong> ").append(report.getReportNumber()).append("</div>");
        html.append("<div><strong>Generated Date:</strong> ").append(report.getGeneratedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append("</div>");
        html.append("</div>");

        html.append("<div class='section-title'>PATIENT & TEST INFORMATION</div>");
        html.append("<table>");
        html.append("<tr><td><strong>Patient Name:</strong> ").append(req.getPatient().getFullName()).append("</td>");
        html.append("<td><strong>Patient NIC:</strong> ").append(req.getPatient().getNic()).append("</td></tr>");
        html.append("<tr><td><strong>Ordering Doctor:</strong> ").append(req.getDoctor().getFullName()).append("</td>");
        html.append("<td><strong>Test Name:</strong> ").append(req.getLabTestCatalog().getTestName()).append("</td></tr>");
        html.append("</table>");

        html.append("<div class='section-title'>LABORATORY FINDINGS & RESULTS</div>");
        html.append("<table>");
        html.append("<tr><th>Parameter</th><th>Result Value</th><th>Unit</th><th>Reference Range</th><th>Status</th></tr>");

        for (LabResultParameter p : result.getParameters()) {
            html.append("<tr>");
            html.append("<td>").append(p.getParameterName()).append("</td>");
            html.append("<td><strong>").append(p.getResultValue()).append("</strong></td>");
            html.append("<td>").append(p.getUnit() != null ? p.getUnit() : "-").append("</td>");
            html.append("<td>").append(p.getReferenceRange() != null ? p.getReferenceRange() : "-").append("</td>");

            String statusClass = ("HIGH".equalsIgnoreCase(p.getAbnormalStatus()) || "LOW".equalsIgnoreCase(p.getAbnormalStatus())) ? "class='high'" : "";
            html.append("<td ").append(statusClass).append(">").append(p.getAbnormalStatus()).append("</td>");
            html.append("</tr>");
        }
        html.append("</table>");

        html.append("<div class='footer'>");
        html.append("<div><strong>Lab Technician:</strong> ").append(result.getTechnicianName()).append("</div>");
        html.append("<div><strong>Authorized Reviewer:</strong> ").append(result.getReviewerName() != null ? result.getReviewerName() : "Verified").append("</div>");
        html.append("</div>");

        html.append("<script>window.onload = function() { window.print(); }</script>");
        html.append("</body></html>");

        return html.toString().getBytes(StandardCharsets.UTF_8);
    }

    // DASHBOARD
    public StatsDTO getDashboardOverview() {
        return new StatsDTO(
                requestRepository.count(),
                requestRepository.countByStatus("PENDING"),
                requestRepository.countByStatus("ACCEPTED"),
                sampleRepository.countByStatus("COLLECTED"),
                requestRepository.countByStatus("PROCESSING"),
                requestRepository.countByStatus("COMPLETED"),
                resultRepository.countByStatus("DRAFT"),
                sampleRepository.countByStatus("REJECTED"),
                requestRepository.findAll().stream().sorted((a, b) -> b.getId().compareTo(a.getId())).limit(5).map(this::mapRequestToDTO).collect(Collectors.toList())
        );
    }

    // MAPPERS
    private CatalogDTO mapCatalogToDTO(LabTestCatalog c) {
        return new CatalogDTO(c.getId(), c.getTestName(), c.getCategory(), c.getDescription(), c.getCost(), c.isActive());
    }

    private RequestDTO mapRequestToDTO(LabTestRequest req) {
        return new RequestDTO(req.getId(), req.getPatient().getId(), req.getPatient().getFullName(), req.getDoctor().getId(), req.getDoctor().getFullName(),
                req.getAppointment() != null ? req.getAppointment().getId() : null, req.getLabTestCatalog().getId(), req.getLabTestCatalog().getTestName(),
                req.getLabTestCatalog().getCategory(), req.getPriority(), req.getClinicalNotes(), req.getRequestDate(), req.getStatus(), req.getRejectionReason());
    }

    private SampleDTO mapSampleToDTO(LabSample s) {
        return new SampleDTO(s.getId(), s.getTestRequest().getId(), s.getPatient().getId(), s.getPatient().getFullName(),
                s.getTestRequest().getLabTestCatalog().getTestName(), s.getSampleType(), s.getCollectionDate(), s.getCollectionTime(), s.getCollectedBy(), s.getStatus(), s.getRejectionReason(), s.getNotes());
    }

    private ResultDTO mapResultToDTO(LabResult r) {
        List<ParameterDTO> params = r.getParameters().stream()
                .map(p -> new ParameterDTO(p.getId(), p.getParameterName(), p.getResultValue(), p.getUnit(), p.getReferenceRange(), p.getInterpretation(), p.getAbnormalStatus()))
                .collect(Collectors.toList());
        return new ResultDTO(r.getId(), r.getTestRequest().getId(), r.getSample() != null ? r.getSample().getId() : null,
                r.getTestRequest().getPatient().getId(), r.getTestRequest().getPatient().getFullName(), r.getTestRequest().getDoctor().getFullName(),
                r.getTestRequest().getLabTestCatalog().getTestName(), r.getTestRequest().getLabTestCatalog().getCategory(), r.getTechnicianName(),
                r.getResultDate(), r.getStatus(), r.getReviewerName(), r.getVerifiedAt(), r.getNotes(), params);
    }

    private ReportDTO mapReportToDTO(LabReport rep) {
        return new ReportDTO(rep.getId(), rep.getReportNumber(), rep.getLabResult().getId(), rep.getGeneratedAt(), rep.getGeneratedBy(), mapResultToDTO(rep.getLabResult()));
    }
}
