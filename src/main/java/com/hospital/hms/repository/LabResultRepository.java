package com.hospital.hms.repository;

import com.hospital.hms.entity.LabResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LabResultRepository extends JpaRepository<LabResult, Long> {

    Optional<LabResult> findByTestRequestId(Long testRequestId);

    List<LabResult> findByStatus(String status);

    long countByStatus(String status);
}
