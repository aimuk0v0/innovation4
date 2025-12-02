package com.ultra.uflow.extend.innovatev4.workloadreport.model;


import java.util.Date;

/**
 * <p>
 * Description: 人力推送-创新平台接受参数
 * </p>
 *
 * @author LiuSL
 *
 *
 * <p>
 * History:
 * <p>
 * Date                         Author            Description
 * ---------------------------------------------------------------------------------
 * 2022年 06月 16日   16:50         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
public class ReceiveProjectCostRequestParam {
    private String key;//组织创新流程编码
    private String title;//组织创新流程标题
    private String projectName;//预算项目名称
    private String projectCode;//预算项目编码
    private String reportDate;//上报月
    private String speciality;//专业
    private String specialityLine;//专业条线
    private String region;//总部/省份
    private String pay;//工资薪酬
    private String endowment;//养老保险
    private String medical;//医疗保险
    private String unemployment;//失业保险
    private String employmentInjury;//工伤保险
    private String birthInsurance;//生育保险
    private String accumulationFund;//公积金
    private String annuity;//企业年金
    private String peojectCost;//项目人工费用
    private String regionCost;//区域人工费用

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

    public String getPeojectCost() {
        return peojectCost;
    }

    public void setPeojectCost(String peojectCost) {
        this.peojectCost = peojectCost;
    }

    public String getRegionCost() {
        return regionCost;
    }

    public void setRegionCost(String regionCost) {
        this.regionCost = regionCost;
    }
}
