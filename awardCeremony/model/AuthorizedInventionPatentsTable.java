package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @author lizhancheng
 * @date 2024 11 18 上午 10:42
 */
@Entity
@Table(name = "AUTHORIZED_INVENTION_PATENTS")
public class AuthorizedInventionPatentsTable implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;

    /**
     * 流程ID
     */
    @Column(name = "PROCESS_INFO_")
    private Long processInfo_;

    /**
     * 申请号
     */
    @Column(name = "APPLICATION_NUMBER")
    private String applicationNumber;
    /**
     * 标题
     */
    @Column(name = "TITLE")
    private String title;
    /**
     * 专利类型
     */
    @Column(name = "PATENT_TYPE")
    private String patentType;
    /**
     * 原始申请(专利权)人
     */
    @Column(name = "ORIGINAL_APPLICANT")
    private String originalApplicant;
    /**
     * 申请日
     */
    @Column(name = "APPLICATION_DATE")
    private Date applicationDate;
    /**
     * 摘要
     */
    @Column(name = "ABSTRACTS")
    private String abstracts;
    /**
     * 当前申请(专利权)人
     */
    @Column(name = "CURRENT_APPLICANT")
    private String currentApplicant;
    /**
     * 发明人
     */
    @Column(name = "INVENTOR")
    private String inventor;
    /**
     * 授权日
     */
    @Column(name = "AUTHORIZATION_DATE")
    private Date authorizationDate;
    /**
     * 负责单位
     */
    @Column(name = "RESPONSIBLE_UNIT")
    private String responsibleUnit;
    /**
     * 是否经过复审
     */
    @Column(name = "IS_REVIEWED")
    private String isReviewed;
    /**
     * 权利要求数量
     */
    @Column(name = "RIGHT_REQUIREMENTS_NUMBER")
    private String rightRequirementsNumber;
    /**
     * 相似专利数量
     */
    @Column(name = "SIMILAR_PATENT_NUMBER")
    private String similarPatentNumber;
    /**
     * 战新分类
     */
    @Column(name = "BATTLE_NEWCLASSIFICATION")
    private String battleNewClassification;
    /**
     * 被引用次数
     */
    @Column(name = "REFERENCE_TIMES")
    private String referenceTimes;
    /**
     * 专利宽度
     */
    @Column(name = "PATENT_WIDTH")
    private String patentWidth;

    /**
     * IPC分类号
     */
    @Column(name = "IPCCLASSIFICATION_NUMBER")
    private String ipcClassificationNumber;
    /**
     * 专利维持年限
     */
    @Column(name = "PATENT_MAINTENANCE_YEARS")
    private String patentMaintenanceYears;

    @Override
    public String toString() {
        return "AuthorizedInventionPatentsTable{" +
                "id_=" + id_ +
                ", processInfo_=" + processInfo_ +
                ", applicationNumber='" + applicationNumber + '\'' +
                ", title='" + title + '\'' +
                ", patentType='" + patentType + '\'' +
                ", originalApplicant='" + originalApplicant + '\'' +
                ", applicationDate=" + applicationDate +
                ", abstracts='" + abstracts + '\'' +
                ", currentApplicant='" + currentApplicant + '\'' +
                ", inventor='" + inventor + '\'' +
                ", authorizationDate=" + authorizationDate +
                ", responsibleUnit='" + responsibleUnit + '\'' +
                ", isReviewed='" + isReviewed + '\'' +
                ", rightRequirementsNumber='" + rightRequirementsNumber + '\'' +
                ", similarPatentNumber='" + similarPatentNumber + '\'' +
                ", battleNewClassification='" + battleNewClassification + '\'' +
                ", referenceTimes='" + referenceTimes + '\'' +
                ", patentWidth='" + patentWidth + '\'' +
                ", ipcClassificationNumber='" + ipcClassificationNumber + '\'' +
                ", patentMaintenanceYears='" + patentMaintenanceYears + '\'' +
                ", awardDeadline=" + awardDeadline +
                '}';
    }

    /**
     * 报奖截止日期
     */
    @Column(name = "AWARD_DEADLINE")
    private Date awardDeadline;

    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public Long getProcessInfo_() {
        return processInfo_;
    }

    public void setProcessInfo_(Long processInfo_) {
        this.processInfo_ = processInfo_;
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

    public void setAwardDeadline(Date awardDeadline) {
        this.awardDeadline = awardDeadline;
    }


}
