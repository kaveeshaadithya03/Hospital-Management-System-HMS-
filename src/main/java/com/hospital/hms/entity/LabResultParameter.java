package com.hospital.hms.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "lab_result_parameters")
public class LabResultParameter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lab_result_id", nullable = false)
    private LabResult labResult;

    @Column(name = "parameter_name", nullable = false)
    private String parameterName;

    @Column(name = "result_value", nullable = false)
    private String resultValue;

    @Column(name = "unit")
    private String unit;

    @Column(name = "reference_range")
    private String referenceRange;

    @Column(name = "interpretation")
    private String interpretation;

    @Column(name = "abnormal_status")
    private String abnormalStatus = "NORMAL"; // NORMAL, HIGH, LOW

    public LabResultParameter() {
    }

    public LabResultParameter(LabResult labResult, String parameterName, String resultValue, String unit, String referenceRange, String interpretation, String abnormalStatus) {
        this.labResult = labResult;
        this.parameterName = parameterName;
        this.resultValue = resultValue;
        this.unit = unit;
        this.referenceRange = referenceRange;
        this.interpretation = interpretation;
        this.abnormalStatus = abnormalStatus != null ? abnormalStatus : "NORMAL";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LabResult getLabResult() {
        return labResult;
    }

    public void setLabResult(LabResult labResult) {
        this.labResult = labResult;
    }

    public String getParameterName() {
        return parameterName;
    }

    public void setParameterName(String parameterName) {
        this.parameterName = parameterName;
    }

    public String getResultValue() {
        return resultValue;
    }

    public void setResultValue(String resultValue) {
        this.resultValue = resultValue;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getReferenceRange() {
        return referenceRange;
    }

    public void setReferenceRange(String referenceRange) {
        this.referenceRange = referenceRange;
    }

    public String getInterpretation() {
        return interpretation;
    }

    public void setInterpretation(String interpretation) {
        this.interpretation = interpretation;
    }

    public String getAbnormalStatus() {
        return abnormalStatus;
    }

    public void setAbnormalStatus(String abnormalStatus) {
        this.abnormalStatus = abnormalStatus;
    }
}
