package com.hospital.hms.service.impl;

import com.hospital.hms.dto.*;
import com.hospital.hms.entity.*;
import com.hospital.hms.repository.*;
import com.hospital.hms.service.DashboardService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final AppointmentRepository appointmentRepository;
    private final BillRepository billRepository;
    private final LabTestRepository labTestRepository;
    private final MedicineRepository medicineRepository;
    private final UserRepository userRepository;

    public DashboardServiceImpl(PatientRepository patientRepository,
                                DoctorRepository doctorRepository,
                                DepartmentRepository departmentRepository,
                                AppointmentRepository appointmentRepository,
                                BillRepository billRepository,
                                LabTestRepository labTestRepository,
                                MedicineRepository medicineRepository,
                                UserRepository userRepository) {
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
        this.appointmentRepository = appointmentRepository;
        this.billRepository = billRepository;
        this.labTestRepository = labTestRepository;
        this.medicineRepository = medicineRepository;
        this.userRepository = userRepository;
    }

    @Override
    public DashboardStatsDTO getDashboardStats() {
        AdminDashboardDTO admin = getAdminDashboard();
        return new DashboardStatsDTO(
                admin.getTotalRegisteredPatients(),
                admin.getTotalApprovedDoctors(),
                departmentRepository.count(),
                admin.getTotalAppointments(),
                admin.getTodayAppointments(),
                admin.getPendingAppointments(),
                admin.getCompletedAppointments(),
                appointmentRepository.countByStatus("CANCELLED"),
                admin.getTotalRevenue(),
                admin.getPendingLabTests(),
                admin.getLowStockAlerts(),
                admin.getRecentAppointments()
        );
    }

    @Override
    public AdminDashboardDTO getAdminDashboard() {
        long totalPatients = patientRepository.count();
        long approvedDoctors = doctorRepository.countByStatus("APPROVED");
        long totalStaff = userRepository.countByRole("ADMIN") + userRepository.countByRole("RECEPTIONIST");
        long totalAppointments = appointmentRepository.count();

        long todayAppointments = appointmentRepository.countByAppointmentDate(LocalDate.now());
        long completedAppointments = appointmentRepository.countByStatus("COMPLETED");
        long pendingAppointments = appointmentRepository.countByStatus("SCHEDULED");
        long pendingDoctorApprovals = doctorRepository.countByStatus("PENDING");

        BigDecimal totalRevenue = billRepository.calculateTotalRevenue();
        if (totalRevenue == null) totalRevenue = BigDecimal.ZERO;

        BigDecimal pendingPayments = billRepository.calculatePendingPayments();
        if (pendingPayments == null) pendingPayments = BigDecimal.ZERO;

        long pendingLabTests = labTestRepository.countByStatus("REQUESTED");
        long lowStockAlerts = medicineRepository.countLowStockMedicines();

        List<DoctorDTO> pendingDoctors = doctorRepository.findByStatus("PENDING")
                .stream()
                .map(this::mapToDoctorDTO)
                .collect(Collectors.toList());

        List<AppointmentDTO> recentAppointments = appointmentRepository.findTop5ByOrderByIdDesc()
                .stream()
                .map(this::mapToAppointmentDTO)
                .collect(Collectors.toList());

        return new AdminDashboardDTO(
                totalPatients, approvedDoctors, totalStaff, totalAppointments,
                todayAppointments, completedAppointments, pendingAppointments,
                pendingDoctorApprovals, totalRevenue, pendingPayments,
                pendingLabTests, lowStockAlerts, pendingDoctors, recentAppointments
        );
    }

    @Override
    public DoctorDashboardDTO getDoctorDashboard(String identifier) {
        Doctor doctor = null;
        if (identifier != null && !identifier.isEmpty()) {
            doctor = doctorRepository.findByEmail(identifier).orElse(null);
            if (doctor == null) {
                User user = userRepository.findByUsername(identifier).orElse(null);
                if (user != null) {
                    doctor = doctorRepository.findByUserId(user.getId()).orElse(null);
                }
            }
        }

        if (doctor == null) {
            List<Doctor> docs = doctorRepository.findAll();
            if (!docs.isEmpty()) {
                doctor = docs.get(0);
            }
        }

        if (doctor == null) {
            return new DoctorDashboardDTO(0, 0, 0, 0, 0, 0, new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        }

        final Long doctorId = doctor.getId();

        List<Appointment> doctorAppts = appointmentRepository.findByDoctorId(doctorId);

        List<AppointmentDTO> todayList = doctorAppts.stream()
                .filter(a -> LocalDate.now().equals(a.getAppointmentDate()))
                .map(this::mapToAppointmentDTO)
                .collect(Collectors.toList());

        List<AppointmentDTO> upcomingList = doctorAppts.stream()
                .filter(a -> a.getAppointmentDate() != null && a.getAppointmentDate().isAfter(LocalDate.now()))
                .map(this::mapToAppointmentDTO)
                .collect(Collectors.toList());

        long completedCount = doctorAppts.stream().filter(a -> "COMPLETED".equalsIgnoreCase(a.getStatus())).count();
        long pendingCount = doctorAppts.stream().filter(a -> "SCHEDULED".equalsIgnoreCase(a.getStatus())).count();

        List<PatientDTO> myPatients = doctorAppts.stream()
                .map(Appointment::getPatient)
                .distinct()
                .map(this::mapToPatientDTO)
                .collect(Collectors.toList());

        List<LabTestDTO> pendingLabResults = labTestRepository.findByDoctorId(doctorId)
                .stream()
                .filter(l -> "REQUESTED".equalsIgnoreCase(l.getStatus()))
                .map(this::mapToLabTestDTO)
                .collect(Collectors.toList());

        return new DoctorDashboardDTO(
                todayList.size(),
                upcomingList.size(),
                completedCount,
                pendingCount,
                myPatients.size(),
                pendingLabResults.size(),
                todayList,
                upcomingList,
                myPatients,
                pendingLabResults
        );
    }

    @Override
    public ReceptionistDashboardDTO getReceptionistDashboard() {
        long totalPatients = patientRepository.count();
        long todayAppointmentsCount = appointmentRepository.countByAppointmentDate(LocalDate.now());

        List<Appointment> todayAppts = appointmentRepository.findByAppointmentDate(LocalDate.now());

        List<AppointmentDTO> todaySchedule = todayAppts.stream()
                .map(this::mapToAppointmentDTO)
                .collect(Collectors.toList());

        List<AppointmentDTO> waitingPatients = todayAppts.stream()
                .filter(a -> "SCHEDULED".equalsIgnoreCase(a.getStatus()))
                .map(this::mapToAppointmentDTO)
                .collect(Collectors.toList());

        List<PatientDTO> recentPatients = patientRepository.findAll()
                .stream()
                .sorted((p1, p2) -> Long.compare(p2.getId(), p1.getId()))
                .limit(5)
                .map(this::mapToPatientDTO)
                .collect(Collectors.toList());

        long pendingCount = appointmentRepository.countByStatus("SCHEDULED");
        long confirmedCount = appointmentRepository.countByStatus("SCHEDULED");
        long cancelledCount = appointmentRepository.countByStatus("CANCELLED");

        List<Appointment> allAppts = appointmentRepository.findAll();
        long upcomingCount = allAppts.stream()
                .filter(a -> a.getAppointmentDate() != null && a.getAppointmentDate().isAfter(LocalDate.now()))
                .count();

        return new ReceptionistDashboardDTO(
                totalPatients,
                recentPatients.size(),
                todayAppointmentsCount,
                upcomingCount,
                pendingCount,
                confirmedCount,
                cancelledCount,
                waitingPatients.size(),
                todaySchedule,
                recentPatients,
                waitingPatients
        );
    }

    private DoctorDTO mapToDoctorDTO(Doctor doctor) {
        String status = doctor.getStatus() != null ? doctor.getStatus().toUpperCase() : "PENDING";
        if (doctor.getUser() != null && doctor.getUser().getStatus() != null) {
            status = doctor.getUser().getStatus().toUpperCase();
        }
        boolean approved = "APPROVED".equalsIgnoreCase(status);
        Long userId = doctor.getUser() != null ? doctor.getUser().getId() : null;

        return new DoctorDTO(
                doctor.getId(),
                doctor.getFullName(),
                doctor.getSpecialization(),
                doctor.getQualifications() != null ? doctor.getQualifications() : "MBBS",
                doctor.getExperience() != null ? doctor.getExperience() : "1 Year",
                doctor.getPhone(),
                doctor.getEmail(),
                doctor.getDepartment().getId(),
                doctor.getDepartment().getName(),
                status,
                approved,
                doctor.getRegistrationDate() != null ? doctor.getRegistrationDate() : LocalDate.now(),
                userId
        );
    }

    private AppointmentDTO mapToAppointmentDTO(Appointment appointment) {
        return new AppointmentDTO(
                appointment.getId(),
                appointment.getPatient().getId(),
                appointment.getPatient().getFullName(),
                appointment.getDoctor().getId(),
                appointment.getDoctor().getFullName(),
                appointment.getDoctor().getSpecialization(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                appointment.getStatus(),
                appointment.getReason()
        );
    }

    private PatientDTO mapToPatientDTO(Patient patient) {
        return new PatientDTO(
                patient.getId(),
                patient.getFullName(),
                patient.getNic(),
                patient.getDob(),
                patient.getGender(),
                patient.getPhone(),
                patient.getEmail(),
                patient.getAddress(),
                patient.getBloodGroup()
        );
    }

    private LabTestDTO mapToLabTestDTO(LabTest test) {
        return new LabTestDTO(
                test.getId(),
                test.getPatient().getId(),
                test.getPatient().getFullName(),
                test.getDoctor().getId(),
                test.getDoctor().getFullName(),
                test.getTestName(),
                test.getTestCategory(),
                test.getCost(),
                test.getStatus(),
                test.getResultNotes(),
                test.getTestDate()
        );
    }
}
