package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * Description:总工项目信息沉淀表(初始化客户提供的数据如表，后续流程走向-科创部审核通过的数据入此库)
 * </p>
 *
 * @author liZhiRong
 */
@Entity
@Table(name = "SEDIMENT_PROJECT_INFORMATION")
public class SedimentProjectInformation implements Serializable {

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
     * 项目名称
     */
    @Column(name = "PROJECT_NAME")
    private String projectName;
    /**
     * 是否属于公司项目(是、否)
     */
    @Column(name = "COMPANY_PROJECT")
    private String companyProject;
    /**
     * 研发单位数据ID
     */
    @Column(name = "RESEARCH_UNIT_ID")
    private Long researchUnitId;
    /**
     * 项目立项计划日期
     */
    @Column(name = "PROJECT_PLAN_DATE")
    private Date projectPlanDate;
    /**
     * 项目立项完成日期
     */
    @Column(name = "PROJECT_COMPLETE_DATE")
    private Date projectCompleteDate;
    /**
     * 项目结项计划日期
     */
    @Column(name = "CONCLUSION_PLAN_DATE")
    private Date conclusionPlanDate;
    /**
     * 项目结项完成日期
     */
    @Column(name = "CONCLUSION_COMPLETE_DATE")
    private Date conclusionCompleteDate;
    /**
     * 项目负责人
     */
    @Column(name = "PROJECT_LEADER")
    private String projectLeader;
    /**
     * 子课题负责人
     */
    @Column(name = "SUB_PROJECT_LEADER")
    private String subProjectLeader;
    /**
     * 攻关领域
     */
    @Column(name = "KEY_AREAS")
    private String keyAreas;
    /**
     * 项目类型
     */
    @Column(name = "PROJECT_TYPE")
    private String projectType;
    /**
     * 项目归属业务
     */
    @Column(name = "PROJECT_BUSINESS")
    private String projectBusiness;

    @Column(name = "FILE_LINK_ID")
    private String fileLinkId;
    /**
     * 排序
     */
    @Column(name = "SORT_ORDER")
    private Long sortOrder;
    /**
     * 研发项目编号
     */
    @Column(name = "PROJECT_KEY")
    private String projectKey;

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

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getCompanyProject() {
        return companyProject;
    }

    public void setCompanyProject(String companyProject) {
        this.companyProject = companyProject;
    }

    public Long getResearchUnitId() {
        return researchUnitId;
    }

    public void setResearchUnitId(Long researchUnitId) {
        this.researchUnitId = researchUnitId;
    }

    public Date getProjectPlanDate() {
        return projectPlanDate;
    }

    public void setProjectPlanDate(Date projectPlanDate) {
        this.projectPlanDate = projectPlanDate;
    }

    public Date getProjectCompleteDate() {
        return projectCompleteDate;
    }

    public void setProjectCompleteDate(Date projectCompleteDate) {
        this.projectCompleteDate = projectCompleteDate;
    }

    public Date getConclusionPlanDate() {
        return conclusionPlanDate;
    }

    public void setConclusionPlanDate(Date conclusionPlanDate) {
        this.conclusionPlanDate = conclusionPlanDate;
    }

    public Date getConclusionCompleteDate() {
        return conclusionCompleteDate;
    }

    public void setConclusionCompleteDate(Date conclusionCompleteDate) {
        this.conclusionCompleteDate = conclusionCompleteDate;
    }

    public String getProjectLeader() {
        return projectLeader;
    }

    public void setProjectLeader(String projectLeader) {
        this.projectLeader = projectLeader;
    }

    public String getSubProjectLeader() {
        return subProjectLeader;
    }

    public void setSubProjectLeader(String subProjectLeader) {
        this.subProjectLeader = subProjectLeader;
    }

    public String getKeyAreas() {
        return keyAreas;
    }

    public void setKeyAreas(String keyAreas) {
        this.keyAreas = keyAreas;
    }

    public String getProjectType() {
        return projectType;
    }

    public void setProjectType(String projectType) {
        this.projectType = projectType;
    }

    public String getProjectBusiness() {
        return projectBusiness;
    }

    public void setProjectBusiness(String projectBusiness) {
        this.projectBusiness = projectBusiness;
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

    public String getProjectKey() {
        return projectKey;
    }

    public void setProjectKey(String projectKey) {
        this.projectKey = projectKey;
    }
}
