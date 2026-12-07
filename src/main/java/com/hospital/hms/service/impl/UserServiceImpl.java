package com.hospital.hms.service.impl;

import com.hospital.hms.dto.AuthResponseDTO;
import com.hospital.hms.dto.LoginRequestDTO;
import com.hospital.hms.dto.RegisterRequestDTO;
import com.hospital.hms.entity.Department;
import com.hospital.hms.entity.Doctor;
import com.hospital.hms.entity.User;
import com.hospital.hms.exception.ResourceAlreadyExistsException;
import com.hospital.hms.exception.ResourceNotFoundException;
import com.hospital.hms.repository.DepartmentRepository;
import com.hospital.hms.repository.DoctorRepository;
import com.hospital.hms.repository.UserRepository;
import com.hospital.hms.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;

    public UserServiceImpl(UserRepository userRepository,
                           DoctorRepository doctorRepository,
                           DepartmentRepository departmentRepository) {
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
        this.departmentRepository = departmentRepository;
    }

    @Override
    @Transactional
    public AuthResponseDTO registerUser(RegisterRequestDTO dto) {
        if ("ADMIN".equalsIgnoreCase(dto.getRole())) {
            throw new ResourceAlreadyExistsException("Admin registration is disabled. Please use default Admin credentials (admin / admin123).");
        }

        String reqUsername = dto.getUsername() != null ? dto.getUsername().trim() : "";
        String reqEmail = dto.getEmail() != null ? dto.getEmail().trim() : "";

        if (userRepository.existsByUsername(reqUsername)) {
            throw new ResourceAlreadyExistsException("Username '" + reqUsername + "' is already taken");
        }

        if (userRepository.existsByEmail(reqEmail)) {
            throw new ResourceAlreadyExistsException("Email '" + reqEmail + "' is already registered");
        }

        boolean isDoctor = "DOCTOR".equalsIgnoreCase(dto.getRole());

        User user = new User();
        user.setUsername(reqUsername);
        user.setPassword(dto.getPassword() != null ? dto.getPassword().trim() : "");
        user.setFullName(dto.getFullName());
        user.setEmail(reqEmail);
        user.setRole(dto.getRole().toUpperCase());
        user.setStatus(isDoctor ? "PENDING" : "APPROVED");

        User savedUser = userRepository.save(user);

        if (isDoctor) {
            Department department = null;
            if (dto.getDepartmentId() != null) {
                department = departmentRepository.findById(dto.getDepartmentId()).orElse(null);
            }
            if (department == null) {
                List<Department> departments = departmentRepository.findAll();
                if (!departments.isEmpty()) {
                    department = departments.get(0);
                } else {
                    department = new Department("General Medicine", "General Medical Department");
                    department = departmentRepository.save(department);
                }
            }

            Doctor doctor = new Doctor();
            doctor.setFullName(dto.getFullName());
            doctor.setSpecialization(dto.getSpecialization() != null && !dto.getSpecialization().trim().isEmpty() ? dto.getSpecialization() : "General Practice");
            doctor.setQualifications(dto.getQualifications() != null ? dto.getQualifications() : "MBBS");
            doctor.setExperience(dto.getExperience() != null ? dto.getExperience() : "1 Year");
            doctor.setPhone(dto.getPhone() != null && !dto.getPhone().trim().isEmpty() ? dto.getPhone() : "0000000000");
            doctor.setEmail(reqEmail);
            doctor.setStatus("PENDING");
            doctor.setRegistrationDate(LocalDate.now());
            doctor.setDepartment(department);
            doctor.setUser(savedUser);
            doctorRepository.save(doctor);
        }

        String mockToken = "Bearer-token-" + UUID.randomUUID().toString();
        String responseMessage = isDoctor
                ? "Your account is currently pending administrator approval. Please wait until your account is approved."
                : "User registered successfully";

        return new AuthResponseDTO(
                responseMessage,
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getFullName(),
                savedUser.getRole(),
                mockToken
        );
    }

    @Override
    public AuthResponseDTO loginUser(LoginRequestDTO dto) {
        String username = dto.getUsername() != null ? dto.getUsername().trim() : "";
        String password = dto.getPassword() != null ? dto.getPassword().trim() : "";

        User user = userRepository.findByUsername(username)
                .orElseGet(() -> userRepository.findAll().stream()
                        .filter(u -> u.getUsername() != null && u.getUsername().equalsIgnoreCase(username))
                        .findFirst()
                        .orElseThrow(() -> new ResourceNotFoundException("Invalid username or password")));

        if (!user.getPassword().equals(password)) {
            throw new ResourceNotFoundException("Invalid username or password");
        }

        if ("DOCTOR".equalsIgnoreCase(user.getRole())) {
            String status = user.getStatus() != null ? user.getStatus().toUpperCase() : "PENDING";
            if (!"APPROVED".equals(status)) {
                if ("REJECTED".equals(status)) {
                    throw new ResourceAlreadyExistsException("Your registration request has been rejected by the administrator. Please contact the hospital administrator for further information.");
                } else {
                    throw new ResourceAlreadyExistsException("Your account is currently pending administrator approval. Please wait until your account is approved.");
                }
            }
        }

        String mockToken = "Bearer-token-" + UUID.randomUUID().toString();

        return new AuthResponseDTO(
                "Login successful",
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getRole(),
                mockToken
        );
    }

    @Override
    public List<AuthResponseDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(user -> new AuthResponseDTO(
                        "User retrieved",
                        user.getId(),
                        user.getUsername(),
                        user.getFullName(),
                        user.getRole(),
                        null
                ))
                .collect(Collectors.toList());
    }
}
