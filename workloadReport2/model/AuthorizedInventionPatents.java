package com.ultra.uflow.extend.innovatev4.workloadReport2.model;

import com.ultra.uflow.extend.innovatev4.importExcel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author lizhancheng
 * @date 2024 11 18 上午 09:17
 */
public class AuthorizedInventionPatents {



    @Excel(columnName = "序号",columnIndex = 0)
    private String serialNumber;

    @Excel(columnName = "申请号", columnIndex = 1)
    private String applicationNumber;

    @Excel(columnName = "标题", columnIndex = 2)
    private String title;

    @Excel(columnName = "专利类型", columnIndex = 3)
    private String patentType;

    @Excel(columnName = "原始申请(专利权)人", columnIndex = 4)
    private String originalApplicant;

    @Excel(columnName = "申请日" ,columnIndex = 5)
    private Date applicationDate;

    @Excel(columnName = "摘要", columnIndex = 6)
    private String abstracts;

    @Excel(columnName = "当前申请(专利权)人",columnIndex = 7)
    private String currentApplicant;

    @Excel(columnName = "发明人", columnIndex = 8)
    private String inventor;

    @Excel(columnName = "授权日", columnIndex = 9)
    private Date authorizationDate;

    @Excel(columnName = "负责单位", columnIndex = 10)
    private String responsibleUnit;

    @Excel(columnName = "是否经过复审", columnIndex = 11)
    private String isReviewed;

    @Excel(columnName = "权利要求数量", columnIndex = 12)
    private String rightRequirementsNumber;

    @Excel(columnName = "相似专利数量", columnIndex = 13)
    private String similarPatentNumber;

    @Excel(columnName = "战新分类", columnIndex = 14)
    private String battleNewClassification;

    @Excel(columnName = "被引用次数", columnIndex = 15)
    private String referenceTimes;

    @Excel(columnName = "专利宽度", columnIndex = 16)
    private String patentWidth;

    @Excel(columnName = "IPC分类号", columnIndex = 17)
    private String ipcClassificationNumber;

    @Excel(columnName = "专利维持年限", columnIndex = 18)
    private String patentMaintenanceYears;

    @Excel(columnName = "报奖截止日期", columnIndex = 19)
    private Date awardDeadline;

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getApplicationNumber() {
        return applicationNumber;
    }

    public void setApplicationNumber(String applicationNumber) {
        this.applicationNumber = applicationNumber;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPatentType() {
        return patentType;
    }

    public void setPatentType(String patentType) {
        this.patentType = patentType;
    }

    public String getOriginalApplicant() {
        return originalApplicant;
    }

    public void setOriginalApplicant(String originalApplicant) {
        this.originalApplicant = originalApplicant;
    }

    public Date getApplicationDate() {
        return applicationDate;
    }
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    public void setApplicationDate(Date applicationDate) {
        this.applicationDate = applicationDate;
    }

    public String getAbstracts() {
        return abstracts;
    }

    public void setAbstracts(String abstracts) {
        this.abstracts = abstracts;
    }

    public String getCurrentApplicant() {
        return currentApplicant;
    }

    public void setCurrentApplicant(String currentApplicant) {
        this.currentApplicant = currentApplicant;
    }

    public String getInventor() {
        return inventor;
    }

    public void setInventor(String inventor) {
        this.inventor = inventor;
    }

    public Date getAuthorizationDate() {
        return authorizationDate;
    }
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    public void setAuthorizationDate(Date authorizationDate) {
        this.authorizationDate = authorizationDate;
    }

    public String getResponsibleUnit() {
        return responsibleUnit;
    }

    public void setResponsibleUnit(String responsibleUnit) {
        this.responsibleUnit = responsibleUnit;
    }

    public String getIsReviewed() {
        return isReviewed;
    }

    public void setIsReviewed(String isReviewed) {
        this.isReviewed = isReviewed;
    }

    public String getRightRequirementsNumber() {
        return rightRequirementsNumber;
    }

    public void setRightRequirementsNumber(String rightRequirementsNumber) {
        this.rightRequirementsNumber = rightRequirementsNumber;
    }

    public String getSimilarPatentNumber() {
        return similarPatentNumber;
    }

    public void setSimilarPatentNumber(String similarPatentNumber) {
        this.similarPatentNumber = similarPatentNumber;
    }

    public String getBattleNewClassification() {
        return battleNewClassification;
    }

    public void setBattleNewClassification(String battleNewClassification) {
        this.battleNewClassification = battleNewClassification;
    }

    public String getReferenceTimes() {
        return referenceTimes;
    }

    public void setReferenceTimes(String referenceTimes) {
        this.referenceTimes = referenceTimes;
    }

    public String getPatentWidth() {
        return patentWidth;
    }

    public void setPatentWidth(String patentWidth) {
        this.patentWidth = patentWidth;
    }

    public String getIpcClassificationNumber() {
        return ipcClassificationNumber;
    }

    public void setIpcClassificationNumber(String ipcClassificationNumber) {
        this.ipcClassificationNumber = ipcClassificationNumber;
    }

    public String getPatentMaintenanceYears() {
        return patentMaintenanceYears;
    }

    public void setPatentMaintenanceYears(String patentMaintenanceYears) {
        this.patentMaintenanceYears = patentMaintenanceYears;
    }

    public Date getAwardDeadline() {
        return awardDeadline;
    }
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    public void setAwardDeadline(Date awardDeadline) {
        this.awardDeadline = awardDeadline;
    }

}
