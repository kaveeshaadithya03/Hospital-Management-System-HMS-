package com.hospital.hms.dto;

import java.math.BigDecimal;
import java.util.List;

public class AdminDashboardDTO {

    private long totalRegisteredPatients;
    private long totalApprovedDoctors;
    private long totalRegisteredStaff;
    private long totalAppointments;
    private long todayAppointments;
    private long completedAppointments;
    private long pendingAppointments;
    private long pendingDoctorApprovals;
    private BigDecimal totalRevenue;
    private BigDecimal pendingPayments;
    private long pendingLabTests;
    private long lowStockAlerts;

    private List<DoctorDTO> pendingDoctorApprovalsList;
    private List<AppointmentDTO> recentAppointments;

    public AdminDashboardDTO() {
    }

    public AdminDashboardDTO(long totalRegisteredPatients, long totalApprovedDoctors, long totalRegisteredStaff,
                             long totalAppointments, long todayAppointments, long completedAppointments,
                             long pendingAppointments, long pendingDoctorApprovals, BigDecimal totalRevenue,
                             BigDecimal pendingPayments, long pendingLabTests, long lowStockAlerts,
                             List<DoctorDTO> pendingDoctorApprovalsList, List<AppointmentDTO> recentAppointments) {
        this.totalRegisteredPatients = totalRegisteredPatients;
        this.totalApprovedDoctors = totalApprovedDoctors;
        this.totalRegisteredStaff = totalRegisteredStaff;
        this.totalAppointments = totalAppointments;
        this.todayAppointments = todayAppointments;
        this.completedAppointments = completedAppointments;
        this.pendingAppointments = pendingAppointments;
        this.pendingDoctorApprovals = pendingDoctorApprovals;
        this.totalRevenue = totalRevenue;
        this.pendingPayments = pendingPayments;
        this.pendingLabTests = pendingLabTests;
        this.lowStockAlerts = lowStockAlerts;
        this.pendingDoctorApprovalsList = pendingDoctorApprovalsList;
        this.recentAppointments = recentAppointments;
    }

    public long getTotalRegisteredPatients() { return totalRegisteredPatients; }
    public void setTotalRegisteredPatients(long totalRegisteredPatients) { this.totalRegisteredPatients = totalRegisteredPatients; }

    public long getTotalApprovedDoctors() { return totalApprovedDoctors; }
    public void setTotalApprovedDoctors(long totalApprovedDoctors) { this.totalApprovedDoctors = totalApprovedDoctors; }

    public long getTotalRegisteredStaff() { return totalRegisteredStaff; }
    public void setTotalRegisteredStaff(long totalRegisteredStaff) { this.totalRegisteredStaff = totalRegisteredStaff; }

    public long getTotalAppointments() { return totalAppointments; }
    public void setTotalAppointments(long totalAppointments) { this.totalAppointments = totalAppointments; }

    public long getTodayAppointments() { return todayAppointments; }
    public void setTodayAppointments(long todayAppointments) { this.todayAppointments = todayAppointments; }

    public long getCompletedAppointments() { return completedAppointments; }
    public void setCompletedAppointments(long completedAppointments) { this.completedAppointments = completedAppointments; }

    public long getPendingAppointments() { return pendingAppointments; }
    public void setPendingAppointments(long pendingAppointments) { this.pendingAppointments = pendingAppointments; }

    public long getPendingDoctorApprovals() { return pendingDoctorApprovals; }
    public void setPendingDoctorApprovals(long pendingDoctorApprovals) { this.pendingDoctorApprovals = pendingDoctorApprovals; }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

    public BigDecimal getPendingPayments() { return pendingPayments; }
    public void setPendingPayments(BigDecimal pendingPayments) { this.pendingPayments = pendingPayments; }

    public long getPendingLabTests() { return pendingLabTests; }
    public void setPendingLabTests(long pendingLabTests) { this.pendingLabTests = pendingLabTests; }

    public long getLowStockAlerts() { return lowStockAlerts; }
    public void setLowStockAlerts(long lowStockAlerts) { this.lowStockAlerts = lowStockAlerts; }

    public List<DoctorDTO> getPendingDoctorApprovalsList() { return pendingDoctorApprovalsList; }
    public void setPendingDoctorApprovalsList(List<DoctorDTO> pendingDoctorApprovalsList) { this.pendingDoctorApprovalsList = pendingDoctorApprovalsList; }

    public List<AppointmentDTO> getRecentAppointments() { return recentAppointments; }
    public void setRecentAppointments(List<AppointmentDTO> recentAppointments) { this.recentAppointments = recentAppointments; }
}
