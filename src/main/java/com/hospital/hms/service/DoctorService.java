package com.hospital.hms.service;

import com.hospital.hms.dto.DoctorDTO;
import java.util.List;

public interface DoctorService {

    DoctorDTO createDoctor(DoctorDTO doctorDTO);

    List<DoctorDTO> getAllDoctors();

    DoctorDTO getDoctorById(Long id);

    List<DoctorDTO> getDoctorsByDepartment(Long departmentId);

    DoctorDTO updateDoctor(Long id, DoctorDTO doctorDTO);

    DoctorDTO approveDoctor(Long id);

    DoctorDTO rejectDoctor(Long id);

    void deleteDoctor(Long id);
}
