package com.hospital.hms.repository;

import com.hospital.hms.entity.LabTestRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LabTestRequestRepository extends JpaRepository<LabTestRequest, Long> {

    List<LabTestRequest> findByPatientId(Long patientId);

    List<LabTestRequest> findByDoctorId(Long doctorId);

    List<LabTestRequest> findByStatus(String status);

    long countByStatus(String status);
}
