package com.hospital.hms.controller;

import com.hospital.hms.dto.LabDTOs.*;
import com.hospital.hms.service.LaboratoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/laboratory")
@CrossOrigin(origins = "*")
public class LaboratoryController {

    private final LaboratoryService laboratoryService;

    public LaboratoryController(LaboratoryService laboratoryService) {
        this.laboratoryService = laboratoryService;
    }

    // CATALOG
    @GetMapping("/catalog")
    public ResponseEntity<List<CatalogDTO>> getCatalogTests() {
        return ResponseEntity.ok(laboratoryService.getCatalogTests());
    }

    @PostMapping("/catalog")
    public ResponseEntity<CatalogDTO> createCatalogTest(@Valid @RequestBody CatalogDTO dto) {
        return new ResponseEntity<>(laboratoryService.createCatalogTest(dto), HttpStatus.CREATED);
    }

    // REQUESTS
    @PostMapping("/requests")
    public ResponseEntity<RequestDTO> createTestRequest(@Valid @RequestBody RequestDTO dto) {
        return new ResponseEntity<>(laboratoryService.createTestRequest(dto), HttpStatus.CREATED);
    }

    @GetMapping("/requests")
    public ResponseEntity<List<RequestDTO>> getAllTestRequests() {
        return ResponseEntity.ok(laboratoryService.getAllTestRequests());
    }

    @GetMapping("/requests/{id}")
    public ResponseEntity<RequestDTO> getTestRequestById(@PathVariable Long id) {
        return ResponseEntity.ok(laboratoryService.getTestRequestById(id));
    }

    @PutMapping("/requests/{id}/accept")
    public ResponseEntity<RequestDTO> acceptTestRequest(@PathVariable Long id) {
        return ResponseEntity.ok(laboratoryService.acceptTestRequest(id));
    }

    @PutMapping("/requests/{id}/reject")
    public ResponseEntity<RequestDTO> rejectTestRequest(@PathVariable Long id, @RequestParam(value = "reason", required = false) String reason) {
        return ResponseEntity.ok(laboratoryService.rejectTestRequest(id, reason));
    }

    @PutMapping("/requests/{id}/cancel")
    public ResponseEntity<RequestDTO> cancelTestRequest(@PathVariable Long id) {
        return ResponseEntity.ok(laboratoryService.cancelTestRequest(id));
    }

    // SAMPLES
    @PostMapping("/samples")
    public ResponseEntity<SampleDTO> recordSampleCollection(@Valid @RequestBody SampleDTO dto) {
        return new ResponseEntity<>(laboratoryService.recordSampleCollection(dto), HttpStatus.CREATED);
    }

    @GetMapping("/samples")
    public ResponseEntity<List<SampleDTO>> getAllSamples() {
        return ResponseEntity.ok(laboratoryService.getAllSamples());
    }

    @GetMapping("/samples/{id}")
    public ResponseEntity<SampleDTO> getSampleById(@PathVariable Long id) {
        return ResponseEntity.ok(laboratoryService.getSampleById(id));
    }

    @PutMapping("/samples/{id}/status")
    public ResponseEntity<SampleDTO> updateSampleStatus(
            @PathVariable Long id,
            @RequestParam("status") String status,
            @RequestParam(value = "rejectionReason", required = false) String rejectionReason) {
        return ResponseEntity.ok(laboratoryService.updateSampleStatus(id, status, rejectionReason));
    }

    // RESULTS
    @PostMapping("/results")
    public ResponseEntity<ResultDTO> enterTestResult(@Valid @RequestBody ResultDTO dto) {
        return new ResponseEntity<>(laboratoryService.enterTestResult(dto), HttpStatus.CREATED);
    }

    @GetMapping("/results")
    public ResponseEntity<List<ResultDTO>> getAllResults() {
        return ResponseEntity.ok(laboratoryService.getAllResults());
    }

    @GetMapping("/results/{id}")
    public ResponseEntity<ResultDTO> getResultById(@PathVariable Long id) {
        return ResponseEntity.ok(laboratoryService.getResultById(id));
    }

    @GetMapping("/results/request/{requestId}")
    public ResponseEntity<ResultDTO> getResultByTestRequestId(@PathVariable Long requestId) {
        return ResponseEntity.ok(laboratoryService.getResultByTestRequestId(requestId));
    }

    @PutMapping("/results/{id}/finalize")
    public ResponseEntity<ResultDTO> finalizeTestResult(
            @PathVariable Long id,
            @RequestParam("reviewerName") String reviewerName) {
        return ResponseEntity.ok(laboratoryService.finalizeTestResult(id, reviewerName));
    }

    // REPORTS
    @PostMapping("/reports/generate/{resultId}")
    public ResponseEntity<ReportDTO> generateReport(
            @PathVariable Long resultId,
            @RequestParam(value = "generatedBy", defaultValue = "Lab Staff") String generatedBy) {
        return new ResponseEntity<>(laboratoryService.generateReport(resultId, generatedBy), HttpStatus.CREATED);
    }

    @GetMapping("/reports")
    public ResponseEntity<List<ReportDTO>> getAllReports() {
        return ResponseEntity.ok(laboratoryService.getAllReports());
    }

    @GetMapping("/reports/{id}")
    public ResponseEntity<ReportDTO> getReportById(@PathVariable Long id) {
        return ResponseEntity.ok(laboratoryService.getReportById(id));
    }

    @GetMapping("/reports/{id}/download")
    public ResponseEntity<byte[]> downloadReportPdf(@PathVariable Long id) {
        byte[] htmlBytes = laboratoryService.generateReportPdf(id);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_HTML);
        return new ResponseEntity<>(htmlBytes, headers, HttpStatus.OK);
    }

    // DASHBOARD
    @GetMapping("/dashboard/overview")
    public ResponseEntity<StatsDTO> getDashboardOverview() {
        return ResponseEntity.ok(laboratoryService.getDashboardOverview());
    }
}
