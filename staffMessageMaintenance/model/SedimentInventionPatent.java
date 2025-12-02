package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * Description:总工库-授权发明专利信息沉淀表(初始化客户提供的数据如表，后续流程走向-科创部审核通过的数据入此库)
 * </p>
 *
 * @author liZhiRong
 */
@Entity
@Table(name = "SEDIMENT_INVENTION_PATENT")
public class SedimentInventionPatent implements Serializable {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID")
    private Long id;
    /**
     * 总工账号
     */
    @Column(name = "STAFF_CODE")
    private String staffCode;
    /**
     * 申请号
     */
    @Column(name = "APPLICATION_NUMBER")
    private String applicationNumber;
    /**
     * 标题
     */
    @Column(name = "PROJECT_TITLE")
    private String projectTitle;
    /**
     * 原始申请(专利权)人
     */
    @Column(name = "ORIGINAL_APPLICANT")
    private String originalApplicant;
    /**
     * 申请日
     */
    @Column(name = "FILING_DATE")
    private Date filingDate;
    /**
     * 当前第一申请(专利权)人
     */
    @Column(name = "FIRST_APPLICANT")
    private String firstApplicant;
    /**
     * 发明人
     */
    @Column(name = "INVENTOR")
    private String inventor;
    /**
     * 发明人排序
     */
    @Column(name = "INVENTOR_RANKING")
    private String inventorRanking;
    /**
     * 授权日
     */
    @Column(name = "GRANT_DATE")
    private Date grantDate;
    /**
     * 简单法律状态
     */
    @Column(name = "SIMPLE_LEGAL_STATUS")
    private String simpleLegalStatus;

    @Column(name = "FILE_LINK_ID")
    private String fileLinkId;
    /**
     * 排序
     */
    @Column(name = "SORT_ORDER")
    private Long sortOrder;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStaffCode() {
        return staffCode;
    }

    public void setStaffCode(String staffCode) {
        this.staffCode = staffCode;
    }

    public String getApplicationNumber() {
        return applicationNumber;
    }

    public void setApplicationNumber(String applicationNumber) {
        this.applicationNumber = applicationNumber;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getOriginalApplicant() {
        return originalApplicant;
    }

    public void setOriginalApplicant(String originalApplicant) {
        this.originalApplicant = originalApplicant;
    }

    public Date getFilingDate() {
        return filingDate;
    }

    public void setFilingDate(Date filingDate) {
        this.filingDate = filingDate;
    }

    public String getFirstApplicant() {
        return firstApplicant;
    }

    public void setFirstApplicant(String firstApplicant) {
        this.firstApplicant = firstApplicant;
    }

    public String getInventor() {
        return inventor;
    }

    public void setInventor(String inventor) {
        this.inventor = inventor;
    }

    public String getInventorRanking() {
        return inventorRanking;
    }

    public void setInventorRanking(String inventorRanking) {
        this.inventorRanking = inventorRanking;
    }

    public Date getGrantDate() {
        return grantDate;
    }

    public void setGrantDate(Date grantDate) {
        this.grantDate = grantDate;
    }

    public String getSimpleLegalStatus() {
        return simpleLegalStatus;
    }

    public void setSimpleLegalStatus(String simpleLegalStatus) {
        this.simpleLegalStatus = simpleLegalStatus;
    }

    public String getFileLinkId() {
        return fileLinkId;
    }

    public void setFileLinkId(String fileLinkId) {
        this.fileLinkId = fileLinkId;
    }

    public Long getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Long sortOrder) {
        this.sortOrder = sortOrder;
    }
}
