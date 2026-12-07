package com.hospital.hms.dto;

import java.util.List;

public class ReceptionistDashboardDTO {

    private long totalRegisteredPatients;
    private long todayNewPatients;
    private long todayAppointments;
    private long upcomingAppointments;
    private long pendingAppointments;
    private long confirmedAppointments;
    private long cancelledAppointments;
    private long waitingPatients;

    private List<AppointmentDTO> todayScheduleList;
    private List<PatientDTO> recentRegistrationsList;
    private List<AppointmentDTO> waitingPatientsList;

    public ReceptionistDashboardDTO() {
    }

    public ReceptionistDashboardDTO(long totalRegisteredPatients, long todayNewPatients, long todayAppointments,
                                    long upcomingAppointments, long pendingAppointments, long confirmedAppointments,
                                    long cancelledAppointments, long waitingPatients, List<AppointmentDTO> todayScheduleList,
                                    List<PatientDTO> recentRegistrationsList, List<AppointmentDTO> waitingPatientsList) {
        this.totalRegisteredPatients = totalRegisteredPatients;
        this.todayNewPatients = todayNewPatients;
        this.todayAppointments = todayAppointments;
        this.upcomingAppointments = upcomingAppointments;
        this.pendingAppointments = pendingAppointments;
        this.confirmedAppointments = confirmedAppointments;
        this.cancelledAppointments = cancelledAppointments;
        this.waitingPatients = waitingPatients;
        this.todayScheduleList = todayScheduleList;
        this.recentRegistrationsList = recentRegistrationsList;
        this.waitingPatientsList = waitingPatientsList;
    }

    public long getTotalRegisteredPatients() { return totalRegisteredPatients; }
    public void setTotalRegisteredPatients(long totalRegisteredPatients) { this.totalRegisteredPatients = totalRegisteredPatients; }

    public long getTodayNewPatients() { return todayNewPatients; }
    public void setTodayNewPatients(long todayNewPatients) { this.todayNewPatients = todayNewPatients; }

    public long getTodayAppointments() { return todayAppointments; }
    public void setTodayAppointments(long todayAppointments) { this.todayAppointments = todayAppointments; }

    public long getUpcomingAppointments() { return upcomingAppointments; }
    public void setUpcomingAppointments(long upcomingAppointments) { this.upcomingAppointments = upcomingAppointments; }

    public long getPendingAppointments() { return pendingAppointments; }
    public void setPendingAppointments(long pendingAppointments) { this.pendingAppointments = pendingAppointments; }

    public long getConfirmedAppointments() { return confirmedAppointments; }
    public void setConfirmedAppointments(long confirmedAppointments) { this.confirmedAppointments = confirmedAppointments; }

    public long getCancelledAppointments() { return cancelledAppointments; }
    public void setCancelledAppointments(long cancelledAppointments) { this.cancelledAppointments = cancelledAppointments; }

    public long getWaitingPatients() { return waitingPatients; }
    public void setWaitingPatients(long waitingPatients) { this.waitingPatients = waitingPatients; }

    public List<AppointmentDTO> getTodayScheduleList() { return todayScheduleList; }
    public void setTodayScheduleList(List<AppointmentDTO> todayScheduleList) { this.todayScheduleList = todayScheduleList; }

    public List<PatientDTO> getRecentRegistrationsList() { return recentRegistrationsList; }
    public void setRecentRegistrationsList(List<PatientDTO> recentRegistrationsList) { this.recentRegistrationsList = recentRegistrationsList; }

    public List<AppointmentDTO> getWaitingPatientsList() { return waitingPatientsList; }
    public void setWaitingPatientsList(List<AppointmentDTO> waitingPatientsList) { this.waitingPatientsList = waitingPatientsList; }
}
