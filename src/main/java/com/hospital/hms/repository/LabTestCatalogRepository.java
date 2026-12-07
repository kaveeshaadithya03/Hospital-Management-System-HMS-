package com.hospital.hms.repository;

import com.hospital.hms.entity.LabTestCatalog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LabTestCatalogRepository extends JpaRepository<LabTestCatalog, Long> {

    List<LabTestCatalog> findByActiveTrue();

    List<LabTestCatalog> findByCategoryAndActiveTrue(String category);
}
