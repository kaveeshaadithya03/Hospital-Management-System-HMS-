package com.hospital.hms.controller;

import com.hospital.hms.dto.AdminDashboardDTO;
import com.hospital.hms.dto.DashboardStatsDTO;
import com.hospital.hms.dto.DoctorDashboardDTO;
import com.hospital.hms.dto.ReceptionistDashboardDTO;
import com.hospital.hms.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDTO> getDashboardStats() {
        DashboardStatsDTO stats = dashboardService.getDashboardStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/admin")
    public ResponseEntity<AdminDashboardDTO> getAdminDashboard() {
        AdminDashboardDTO adminStats = dashboardService.getAdminDashboard();
        return ResponseEntity.ok(adminStats);
    }

    @GetMapping("/doctor")
    public ResponseEntity<DoctorDashboardDTO> getDoctorDashboard(@RequestParam(value = "identifier", required = false) String identifier) {
        DoctorDashboardDTO doctorStats = dashboardService.getDoctorDashboard(identifier);
        return ResponseEntity.ok(doctorStats);
    }

    @GetMapping("/receptionist")
    public ResponseEntity<ReceptionistDashboardDTO> getReceptionistDashboard() {
        ReceptionistDashboardDTO receptionistStats = dashboardService.getReceptionistDashboard();
        return ResponseEntity.ok(receptionistStats);
    }
}
