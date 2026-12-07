package com.hospital.hms.dto;

import java.util.List;

public class DoctorDashboardDTO {

    private long todayAppointments;
    private long upcomingAppointments;
    private long completedAppointments;
    private long pendingAppointments;
    private long totalAssignedPatients;
    private long pendingLabResults;

    private List<AppointmentDTO> todayAppointmentsList;
    private List<AppointmentDTO> upcomingAppointmentsList;
    private List<PatientDTO> myPatientsList;
    private List<LabTestDTO> pendingLabResultsList;

    public DoctorDashboardDTO() {
    }

    public DoctorDashboardDTO(long todayAppointments, long upcomingAppointments, long completedAppointments,
                              long pendingAppointments, long totalAssignedPatients, long pendingLabResults,
                              List<AppointmentDTO> todayAppointmentsList, List<AppointmentDTO> upcomingAppointmentsList,
                              List<PatientDTO> myPatientsList, List<LabTestDTO> pendingLabResultsList) {
        this.todayAppointments = todayAppointments;
        this.upcomingAppointments = upcomingAppointments;
        this.completedAppointments = completedAppointments;
        this.pendingAppointments = pendingAppointments;
        this.totalAssignedPatients = totalAssignedPatients;
        this.pendingLabResults = pendingLabResults;
        this.todayAppointmentsList = todayAppointmentsList;
        this.upcomingAppointmentsList = upcomingAppointmentsList;
        this.myPatientsList = myPatientsList;
        this.pendingLabResultsList = pendingLabResultsList;
    }

    public long getTodayAppointments() { return todayAppointments; }
    public void setTodayAppointments(long todayAppointments) { this.todayAppointments = todayAppointments; }

    public long getUpcomingAppointments() { return upcomingAppointments; }
    public void setUpcomingAppointments(long upcomingAppointments) { this.upcomingAppointments = upcomingAppointments; }

    public long getCompletedAppointments() { return completedAppointments; }
    public void setCompletedAppointments(long completedAppointments) { this.completedAppointments = completedAppointments; }

    public long getPendingAppointments() { return pendingAppointments; }
    public void setPendingAppointments(long pendingAppointments) { this.pendingAppointments = pendingAppointments; }

    public long getTotalAssignedPatients() { return totalAssignedPatients; }
    public void setTotalAssignedPatients(long totalAssignedPatients) { this.totalAssignedPatients = totalAssignedPatients; }

    public long getPendingLabResults() { return pendingLabResults; }
    public void setPendingLabResults(long pendingLabResults) { this.pendingLabResults = pendingLabResults; }

    public List<AppointmentDTO> getTodayAppointmentsList() { return todayAppointmentsList; }
    public void setTodayAppointmentsList(List<AppointmentDTO> todayAppointmentsList) { this.todayAppointmentsList = todayAppointmentsList; }

    public List<AppointmentDTO> getUpcomingAppointmentsList() { return upcomingAppointmentsList; }
    public void setUpcomingAppointmentsList(List<AppointmentDTO> upcomingAppointmentsList) { this.upcomingAppointmentsList = upcomingAppointmentsList; }

    public List<PatientDTO> getMyPatientsList() { return myPatientsList; }
    public void setMyPatientsList(List<PatientDTO> myPatientsList) { this.myPatientsList = myPatientsList; }

    public List<LabTestDTO> getPendingLabResultsList() { return pendingLabResultsList; }
    public void setPendingLabResultsList(List<LabTestDTO> pendingLabResultsList) { this.pendingLabResultsList = pendingLabResultsList; }
}
