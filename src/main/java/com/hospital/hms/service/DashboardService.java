package com.hospital.hms.service;

import com.hospital.hms.dto.AdminDashboardDTO;
import com.hospital.hms.dto.DashboardStatsDTO;
import com.hospital.hms.dto.DoctorDashboardDTO;
import com.hospital.hms.dto.ReceptionistDashboardDTO;

public interface DashboardService {

    DashboardStatsDTO getDashboardStats();

    AdminDashboardDTO getAdminDashboard();

    DoctorDashboardDTO getDoctorDashboard(String doctorUsernameOrEmail);

    ReceptionistDashboardDTO getReceptionistDashboard();
}
