package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * Description:总工库-获奖信息数据沉淀表
 * </p>
 *
 * @author liZhiRong
 */
@Entity
@Table(name = "SEDIMENT_AWARD_INFORMATION")
public class SedimentAwardInformation implements Serializable {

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
     * 单位名称
     */
    @Column(name = "UNIT_NAME")
    private String unitName;
    /**
     * 研发单位数据ID
     */
    @Column(name = "RESEARCH_UNIT_ID")
    private Long researchUnitId;
    /**
     * 所属类别
     */
    @Column(name = "CATEGORYS")
    private String categorys;
    /**
     * 项目名称
     */
    @Column(name = "PROJECT_NAME")
    private String projectName;
    /**
     * 奖项级别
     */
    @Column(name = "AWARD_LEVEL")
    private String awardLevel;
    /**
     * 奖项颁发部门
     */
    @Column(name = "AWARD_DEPARTMENT")
    private String awardDepartment;
    /**
     * 获奖时间
     */
    @Column(name = "AWARD_TIME")
    private Date awardTime;
    /**
     * 奖项名称
     */
    @Column(name = "AWARD_NAME")
    private String awardName;
    /**
     * 奖项等级
     */
    @Column(name = "AWARD_GRADE")
    private String awardGrade;
    /**
     * 获奖等级补充说明
     */
    @Column(name = "ADDITIONAL_REMARKS")
    private String additionalRemarks;
    /**
     * 获奖人
     */
    @Column(name = "AWARDEE")
    private String awardee;
    /**
     * 备注
     */
    @Column(name = "REMARK")
    private String remark;

    @Column(name = "FILE_LINK_ID")
    private String fileLinkId;
    /**
     * 排序
     */
    @Column(name = "SORT_ORDER")
    private Long sortOrder;

    /**
     * 获奖人排序
     */
    @Column(name = "AWARDEE_SORT")
    private String awardeeSort;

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

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public Long getResearchUnitId() {
        return researchUnitId;
    }

    public void setResearchUnitId(Long researchUnitId) {
        this.researchUnitId = researchUnitId;
    }

    public String getCategorys() {
        return categorys;
    }

    public void setCategorys(String categorys) {
        this.categorys = categorys;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getAwardLevel() {
        return awardLevel;
    }

    public void setAwardLevel(String awardLevel) {
        this.awardLevel = awardLevel;
    }

    public String getAwardDepartment() {
        return awardDepartment;
    }

    public void setAwardDepartment(String awardDepartment) {
        this.awardDepartment = awardDepartment;
    }

    public Date getAwardTime() {
        return awardTime;
    }

    public void setAwardTime(Date awardTime) {
        this.awardTime = awardTime;
    }

    public String getAwardName() {
        return awardName;
    }

    public void setAwardName(String awardName) {
        this.awardName = awardName;
    }

    public String getAwardGrade() {
        return awardGrade;
    }

    public void setAwardGrade(String awardGrade) {
        this.awardGrade = awardGrade;
    }

    public String getAdditionalRemarks() {
        return additionalRemarks;
    }

    public void setAdditionalRemarks(String additionalRemarks) {
        this.additionalRemarks = additionalRemarks;
    }

    public String getAwardee() {
        return awardee;
    }

    public void setAwardee(String awardee) {
        this.awardee = awardee;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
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

    public String getAwardeeSort() {
        return awardeeSort;
    }

    public void setAwardeeSort(String awardeeSort) {
        this.awardeeSort = awardeeSort;
    }
}
