package com.ultra.uflow.extend.innovatev4.workloadreport.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * 工作量上报流程人力成本信息数据(InnovateWorkloadReportHr)实体类
 *
 * @author liusl
 * @since 2022-06-16 14:54:53
 */
@Entity
@Table(name = "innovate_workload_report_hr")
public class InnovateWorkloadReportHr implements Serializable {
    private static final long serialVersionUID = -42454985652381487L;
    /**
    * 主键
    */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
    * 组织创新编码
    */
    @Column(name = "KEY")
    private String key;
    /**
    * 组织创新标题
    */
    @Column(name = "TITLE")
    private String title;
    /**
    * 预算项目名称
    */
    @Column(name = "PROJECT_NAME")
    private String projectName;
    /**
    * 预算项目编号
    */
    @Column(name = "PROJECT_CODE")
    private String projectCode;
    /**
    * 上报月
    */
    @Column(name = "REPORT_DATE")
    private String reportDate;
    /**
    * 专业
    */
    @Column(name = "SPECIALITY")
    private String speciality;
    /**
    * 专业条线
    */
    @Column(name = "SPECIALITY_LINE")
    private String specialityLine;
    /**
    * 总部/省份
    */
    @Column(name = "REGION")
    private String region;
    /**
    * 工资薪酬
    */
    @Column(name = "PAY")
    private String pay;
    /**
    * 养老保险
    */
    @Column(name = "ENDOWMENT")
    private String endowment;
    /**
    * 医疗保险
    */
    @Column(name = "MEDICAL")
    private String medical;
    /**
    * 失业保险
    */
    @Column(name = "UNEMPLOYMENT")
    private String unemployment;
    /**
    * 工伤保险
    */
    @Column(name = "EMPLOYMENT_INJURY")
    private String employmentInjury;
    /**
    * 生育保险
    */
    @Column(name = "BIRTH_INSURANCE")
    private String birthInsurance;
    /**
    * 公积金
    */
    @Column(name = "ACCUMULATION_FUND")
    private String accumulationFund;
    /**
    * 企业年金
    */
    @Column(name = "ANNUITY")
    private String annuity;
    /**
    * 项目人工费用
    */
    @Column(name = "PROJECT_COST")
    private String projectCost;
    /**
    * 区域人工费用
    */
    @Column(name = "REGION_COST")
    private String regionCost;


    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getProjectCode() {
        return projectCode;
    }

    public void setProjectCode(String projectCode) {
        this.projectCode = projectCode;
    }

    public String getReportDate() {
        return reportDate;
    }

    public void setReportDate(String reportDate) {
        this.reportDate = reportDate;
    }

    public String getSpeciality() {
        return speciality;
    }

    public void setSpeciality(String speciality) {
        this.speciality = speciality;
    }

    public String getSpecialityLine() {
        return specialityLine;
    }

    public void setSpecialityLine(String specialityLine) {
        this.specialityLine = specialityLine;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getPay() {
        return pay;
    }

    public void setPay(String pay) {
        this.pay = pay;
    }

    public String getEndowment() {
        return endowment;
    }

    public void setEndowment(String endowment) {
        this.endowment = endowment;
    }

    public String getMedical() {
        return medical;
    }

    public void setMedical(String medical) {
        this.medical = medical;
    }

    public String getUnemployment() {
        return unemployment;
    }

    public void setUnemployment(String unemployment) {
        this.unemployment = unemployment;
    }

    public String getEmploymentInjury() {
        return employmentInjury;
    }

    public void setEmploymentInjury(String employmentInjury) {
        this.employmentInjury = employmentInjury;
    }

    public String getBirthInsurance() {
        return birthInsurance;
    }

    public void setBirthInsurance(String birthInsurance) {
        this.birthInsurance = birthInsurance;
    }

    public String getAccumulationFund() {
        return accumulationFund;
    }

    public void setAccumulationFund(String accumulationFund) {
        this.accumulationFund = accumulationFund;
    }

    public String getAnnuity() {
        return annuity;
    }

    public void setAnnuity(String annuity) {
        this.annuity = annuity;
    }

    public String getProjectCost() {
        return projectCost;
    }

    public void setProjectCost(String projectCost) {
        this.projectCost = projectCost;
    }

    public String getRegionCost() {
        return regionCost;
    }

    public void setRegionCost(String regionCost) {
        this.regionCost = regionCost;
    }

}
