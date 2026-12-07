package com.hospital.hms.service.impl;

import com.hospital.hms.dto.DoctorDTO;
import com.hospital.hms.entity.Department;
import com.hospital.hms.entity.Doctor;
import com.hospital.hms.entity.User;
import com.hospital.hms.exception.ResourceNotFoundException;
import com.hospital.hms.repository.DepartmentRepository;
import com.hospital.hms.repository.DoctorRepository;
import com.hospital.hms.repository.UserRepository;
import com.hospital.hms.service.DoctorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;

    public DoctorServiceImpl(DoctorRepository doctorRepository,
                             DepartmentRepository departmentRepository,
                             UserRepository userRepository) {
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public DoctorDTO createDoctor(DoctorDTO doctorDTO) {
        Department department = departmentRepository.findById(doctorDTO.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + doctorDTO.getDepartmentId()));

        Doctor doctor = mapToEntity(doctorDTO, department);
        doctor.setStatus("PENDING");
        if (doctor.getRegistrationDate() == null) {
            doctor.setRegistrationDate(LocalDate.now());
        }

        if (doctorDTO.getEmail() != null && !doctorDTO.getEmail().isEmpty()) {
            User user = userRepository.findByEmail(doctorDTO.getEmail()).orElse(null);
            if (user == null) {
                user = new User();
                user.setFullName(doctorDTO.getFullName());
                user.setEmail(doctorDTO.getEmail());
                user.setUsername(doctorDTO.getEmail());
                user.setPassword("doctor123");
                user.setRole("DOCTOR");
                user.setStatus("PENDING");
                user = userRepository.save(user);
            } else {
                user.setStatus("PENDING");
                userRepository.save(user);
            }
            doctor.setUser(user);
        }

        Doctor savedDoctor = doctorRepository.save(doctor);
        return mapToDTO(savedDoctor);
    }

    @Override
    @Transactional
    public List<DoctorDTO> getAllDoctors() {
        List<User> doctorUsers = userRepository.findByRole("DOCTOR");
        Department defaultDept = departmentRepository.findAll().stream().findFirst().orElseGet(() -> {
            Department d = new Department("General Medicine", "General Medical Department");
            return departmentRepository.save(d);
        });

        for (User u : doctorUsers) {
            boolean exists = doctorRepository.findAll().stream()
                    .anyMatch(doc -> (doc.getUser() != null && doc.getUser().getId().equals(u.getId()))
                            || (doc.getEmail() != null && doc.getEmail().equalsIgnoreCase(u.getEmail())));

            if (!exists) {
                Doctor newDoc = new Doctor();
                newDoc.setFullName(u.getFullName());
                newDoc.setSpecialization("General Practice");
                newDoc.setQualifications("MBBS");
                newDoc.setExperience("1 Year");
                newDoc.setPhone("0000000000");
                newDoc.setEmail(u.getEmail());
                newDoc.setStatus(u.getStatus() != null ? u.getStatus() : "PENDING");
                newDoc.setRegistrationDate(LocalDate.now());
                newDoc.setDepartment(defaultDept);
                newDoc.setUser(u);
                doctorRepository.save(newDoc);
            } else {
                // Ensure doctor status matches user status
                Doctor existingDoc = doctorRepository.findAll().stream()
                        .filter(doc -> (doc.getUser() != null && doc.getUser().getId().equals(u.getId()))
                                || (doc.getEmail() != null && doc.getEmail().equalsIgnoreCase(u.getEmail())))
                        .findFirst().orElse(null);
                if (existingDoc != null && u.getStatus() != null && !u.getStatus().equalsIgnoreCase(existingDoc.getStatus())) {
                    existingDoc.setStatus(u.getStatus());
                    doctorRepository.save(existingDoc);
                }
            }
        }

        return doctorRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public DoctorDTO getDoctorById(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));
        return mapToDTO(doctor);
    }

    @Override
    public List<DoctorDTO> getDoctorsByDepartment(Long departmentId) {
        if (!departmentRepository.existsById(departmentId)) {
            throw new ResourceNotFoundException("Department not found with id: " + departmentId);
        }
        return doctorRepository.findByDepartmentId(departmentId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DoctorDTO updateDoctor(Long id, DoctorDTO doctorDTO) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));

        Department department = departmentRepository.findById(doctorDTO.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + doctorDTO.getDepartmentId()));

        doctor.setFullName(doctorDTO.getFullName());
        doctor.setSpecialization(doctorDTO.getSpecialization());
        if (doctorDTO.getQualifications() != null) doctor.setQualifications(doctorDTO.getQualifications());
        if (doctorDTO.getExperience() != null) doctor.setExperience(doctorDTO.getExperience());
        doctor.setPhone(doctorDTO.getPhone());
        doctor.setEmail(doctorDTO.getEmail());
        doctor.setDepartment(department);

        Doctor updatedDoctor = doctorRepository.save(doctor);
        return mapToDTO(updatedDoctor);
    }

    @Override
    @Transactional
    public DoctorDTO approveDoctor(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));

        doctor.setStatus("APPROVED");

        if (doctor.getUser() != null) {
            User user = doctor.getUser();
            user.setStatus("APPROVED");
            userRepository.save(user);
        } else if (doctor.getEmail() != null) {
            User user = userRepository.findByEmail(doctor.getEmail()).orElse(null);
            if (user != null) {
                user.setStatus("APPROVED");
                userRepository.save(user);
                doctor.setUser(user);
            }
        }

        Doctor savedDoctor = doctorRepository.save(doctor);
        return mapToDTO(savedDoctor);
    }

    @Override
    @Transactional
    public DoctorDTO rejectDoctor(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));

        doctor.setStatus("REJECTED");

        if (doctor.getUser() != null) {
            User user = doctor.getUser();
            user.setStatus("REJECTED");
            userRepository.save(user);
        } else if (doctor.getEmail() != null) {
            User user = userRepository.findByEmail(doctor.getEmail()).orElse(null);
            if (user != null) {
                user.setStatus("REJECTED");
                userRepository.save(user);
                doctor.setUser(user);
            }
        }

        Doctor savedDoctor = doctorRepository.save(doctor);
        return mapToDTO(savedDoctor);
    }

    @Override
    @Transactional
    public void deleteDoctor(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));

        if (doctor.getUser() != null) {
            userRepository.delete(doctor.getUser());
        }

        doctorRepository.delete(doctor);
    }

    private DoctorDTO mapToDTO(Doctor doctor) {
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

    private Doctor mapToEntity(DoctorDTO dto, Department department) {
        Doctor doctor = new Doctor();
        doctor.setFullName(dto.getFullName());
        doctor.setSpecialization(dto.getSpecialization());
        doctor.setQualifications(dto.getQualifications() != null ? dto.getQualifications() : "MBBS");
        doctor.setExperience(dto.getExperience() != null ? dto.getExperience() : "1 Year");
        doctor.setPhone(dto.getPhone());
        doctor.setEmail(dto.getEmail());
        doctor.setStatus(dto.getStatus() != null ? dto.getStatus() : "PENDING");
        doctor.setRegistrationDate(dto.getRegistrationDate() != null ? dto.getRegistrationDate() : LocalDate.now());
        doctor.setDepartment(department);
        return doctor;
    }
}
