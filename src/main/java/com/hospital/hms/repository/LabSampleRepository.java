package com.hospital.hms.repository;

import com.hospital.hms.entity.LabSample;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LabSampleRepository extends JpaRepository<LabSample, Long> {

    List<LabSample> findByPatientId(Long patientId);

    List<LabSample> findByStatus(String status);

    long countByStatus(String status);
}
