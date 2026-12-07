package com.hospital.hms;

import com.hospital.hms.entity.LabTestCatalog;
import com.hospital.hms.repository.LabTestCatalogRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
public class HmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(HmsApplication.class, args);
    }

    @Bean
    public CommandLineRunner seedLabCatalog(LabTestCatalogRepository catalogRepository) {
        return args -> {
            if (catalogRepository.count() == 0) {
                catalogRepository.save(new LabTestCatalog("Full Blood Count (FBC/CBC)", "Hematology", "Complete Blood Count including Hb, WBC, RBC, Platelets", new BigDecimal("1500.00"), true));
                catalogRepository.save(new LabTestCatalog("Fasting Blood Sugar (FBS)", "Biochemistry", "Blood glucose level test after overnight fasting", new BigDecimal("750.00"), true));
                catalogRepository.save(new LabTestCatalog("Lipid Profile", "Biochemistry", "Comprehensive Cholesterol, HDL, LDL, Triglycerides test", new BigDecimal("2500.00"), true));
                catalogRepository.save(new LabTestCatalog("Liver Function Test (LFT)", "Biochemistry", "Assesses liver enzymes, bilirubin, and proteins", new BigDecimal("3200.00"), true));
                catalogRepository.save(new LabTestCatalog("Kidney Function Test (KFT / Serum Creatinine)", "Biochemistry", "Measures blood urea and creatinine levels", new BigDecimal("2200.00"), true));
                catalogRepository.save(new LabTestCatalog("Urine Full Report (UFR)", "Urinalysis", "Microscopic and chemical urinalysis report", new BigDecimal("600.00"), true));
                catalogRepository.save(new LabTestCatalog("Thyroid Function Test (TFT - T3, T4, TSH)", "Immunology", "Hormonal evaluation of thyroid gland activity", new BigDecimal("3800.00"), true));
            }
        };
    }
}
