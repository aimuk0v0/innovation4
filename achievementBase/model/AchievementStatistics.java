package com.ultra.uflow.extend.innovatev4.achievementBase.model;

import java.math.BigDecimal;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * 成果统计表(AchievementStatistics)实体类
 *
 * @author lsl
 * @since 2025-11-08 17:56:16
 */

@Entity
@Table(name = "ACHIEVEMENT_STATISTICS")
public class AchievementStatistics implements Serializable {
    private static final long serialVersionUID = -22864459114650169L;
    /**
     * 主键ID
     */
    @Id
    @Column(name = "ID_")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id_;

    @Column(name = "PROCESS_ID")
    private Long processId;

    /**
     * 成果基础信息登记确认流程id
     */
    @Column(name = "ACHIEVE_PROCESS_ID")
    private Long achieveProcessId;
    /**
     * 成果编码
     */
    @Column(name = "PROCESS_KEY")
    private String processKey;
    /**
     * 创新项目id(非:主键ID)
     */
    @Column(name = "CX_PROCESS_ID")
    private Long cxProcessId;
    /**
     * 成果状态(已完成,未完成)
     */
    @Column(name = "ACHIEVE_STATUS")
    private String achieveStatus;
    /**
     * 填报状态
     */
    @Column(name = "ACHIEVE_WRITE_STATUS")
    private String achieveWriteStatus;
    /**
     * 成果统计年份
     */     
    @Column(name = "STATISTIC_YEAR")
    private String statisticYear;
    /**
     * 是否来源创新平台
     */     
    @Column(name = "FROM_INNOV_PLATFORM")
    private String fromInnovPlatform;
    /**
     * 课题名称（研发项目名称）
     */     
    @Column(name = "PROJECT_NAME")
    private String projectName;
    /**
     * 关联项目编号
     */     
    @Column(name = "RELATED_PROJECT_NO")
    private String relatedProjectNo;
    /**
     * 项目形式
     */     
    @Column(name = "PROJECT_FORM")
    private String projectForm;
    /**
     * 项目研发投入（万元）
     */     
    @Column(name = "PROJECT_RD_INVEST")
    private BigDecimal projectRdInvest;
    /**
     * 成果研发投入占比（%）
     */     
    @Column(name = "ACHIEVEMENT_RD_RATIO")
    private BigDecimal achievementRdRatio;
    /**
     * 成果研发投入
     */     
    @Column(name = "ACHIEVEMENT_RD_INVEST")
    private BigDecimal achievementRdInvest;
    /**
     * 成果完成单位（研发单位）
     */     
    @Column(name = "ACHIEVEMENT_UNIT")
    private String achievementUnit;

    @Column(name = "ACHIEVEMENT_UNIT_NAME")
    private String achievementUnitName;
    /**
     * 归属省份/总部部门
     */     
    @Column(name = "BELONG_PROVINCE_DEPT")
    private String belongProvinceDept;

    @Column(name = "BELONG_PROVINCE_NAME")
    private String belongProvinceName;
    /**
     * 项目负责人（成果联系人）
     */     
    @Column(name = "PROJECT_LEADER")
    private String projectLeader;
    /**
     * 科技创新接口人
     */     
    @Column(name = "TECH_INNOV_CONTACT")
    private String techInnovContact;
    /**
     * 成果名称
     */     
    @Column(name = "ACHIEVEMENT_NAME")
    private String achievementName;
    /**
     * 成果形式
     */     
    @Column(name = "ACHIEVEMENT_FORM")
    private String achievementForm;
    /**
     * 成果形态
     */     
    @Column(name = "ACHIEVEMENT_TYPE")
    private String achievementType;
    /**
     * 成果标识
     */     
    @Column(name = "ACHIEVEMENT_IDENT")
    private String achievementIdent;
    /**
     * 成果所属领域
     */     
    @Column(name = "ACHIEVEMENT_DOMAIN")
    private String achievementDomain;
    /**
     * 成果主要适用的业务类型
     */     
    @Column(name = "APPLICABLE_BIZ_TYPE")
    private String applicableBizType;
    /**
     * 成果技术内容简介
     */     
    @Column(name = "TECH_CONTENT_INTRO")
    private String techContentIntro;
    /**
     * 成果主要创新点
     */     
    @Column(name = "MAIN_INNOVATION")
    private String mainInnovation;
    /**
     * 成果解决的主要问题
     */     
    @Column(name = "MAIN_PROBLEMS")
    private String mainProblems;
    /**
     * 成果主要适用场景
     */     
    @Column(name = "APPLICABLE_SCENES")
    private String applicableScenes;
    /**
     * 科学技术价值
     */     
    @Column(name = "SCI_TECH_VALUE")
    private String sciTechValue;
    /**
     * 经济价值
     */     
    @Column(name = "ECONOMIC_VALUE")
    private String economicValue;
    /**
     * 社会价值
     */     
    @Column(name = "SOCIAL_VALUE")
    private String socialValue;
    /**
     * 战略价值
     */     
    @Column(name = "STRATEGIC_VALUE")
    private String strategicValue;
    /**
     * 成果转化牵头单位
     */     
    @Column(name = "TRANSFER_LEAD_UNIT")
    private String transferLeadUnit;
    /**
     * 总部业务归口部门
     */     
    @Column(name = "BIZ_DEPARTMENT")
    private String bizDepartment;
    /**
     * 备注
     */     
    @Column(name = "REMARKS")
    private String remarks;
    /**
     * 成果推广联系人
     */     
    @Column(name = "PROMOTION_CONTACT")
    private String promotionContact;
    /**
     * 技术成熟度
     */     
    @Column(name = "TECH_MATURITY")
    private String techMaturity;
    /**
     * 创建时间
     */     
    @Column(name = "CREATED_DATE")
    private Date createdDate;
    /**
     * 更新时间
     */     
    @Column(name = "UPDATED_DATE")
    private Date updatedDate;


    /**
     * 科技创新接口人审核结果
     */
    @Column(name = "TECH_INTERFACE_RESULT")
    private String techInterfaceResult;

    /**
     * 科技创新接口人不通过原因
     */
    @Column(name = "TECH_INTERFACE_REASON")
    private String techInterfaceReason;

    /**
     * 科技创新管理员审核结果
     */
    @Column(name = "TECH_LEADER_RESULT")
    private String techLeaderResult;

    /**
     * 科技创新管理员不通过原因
     */
    @Column(name = "TECH_LEADER_REASON")
    private String techLeaderReason;

    /**
     * 业务部门审核人
     */
    @Column(name = "TECH_LEADER_PEOPLE")
    private String techLeaderPeople;


    /**
     * 成果基础信息登记总部业务部门审核流程id
     */
    @Column(name = "ACHIEVE_LEADER_PROCESS_ID")
    private Long achieveLeaderProcessId;

    /**
     * 总部业务归口部门-修改后
     */
    @Column(name = "BIZ_DEPARTMENT_UPDATE")
    private String bizDepartmentUpdate;




    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public String getStatisticYear() {
        return statisticYear;
    }

    public void setStatisticYear(String statisticYear) {
        this.statisticYear = statisticYear;
    }

    public String getFromInnovPlatform() {
        return fromInnovPlatform;
    }

    public void setFromInnovPlatform(String fromInnovPlatform) {
        this.fromInnovPlatform = fromInnovPlatform;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getRelatedProjectNo() {
        return relatedProjectNo;
    }

    public void setRelatedProjectNo(String relatedProjectNo) {
        this.relatedProjectNo = relatedProjectNo;
    }

    public String getProjectForm() {
        return projectForm;
    }

    public void setProjectForm(String projectForm) {
        this.projectForm = projectForm;
    }

    public BigDecimal getProjectRdInvest() {
        return projectRdInvest;
    }

    public void setProjectRdInvest(BigDecimal projectRdInvest) {
        this.projectRdInvest = projectRdInvest;
    }

    public BigDecimal getAchievementRdRatio() {
        return achievementRdRatio;
    }

    public void setAchievementRdRatio(BigDecimal achievementRdRatio) {
        this.achievementRdRatio = achievementRdRatio;
    }

    public BigDecimal getAchievementRdInvest() {
        return achievementRdInvest;
    }

    public void setAchievementRdInvest(BigDecimal achievementRdInvest) {
        this.achievementRdInvest = achievementRdInvest;
    }

    public String getAchievementUnit() {
        return achievementUnit;
    }

    public void setAchievementUnit(String achievementUnit) {
        this.achievementUnit = achievementUnit;
    }

    public String getBelongProvinceDept() {
        return belongProvinceDept;
    }

    public void setBelongProvinceDept(String belongProvinceDept) {
        this.belongProvinceDept = belongProvinceDept;
    }

    public String getProjectLeader() {
        return projectLeader;
    }

    public void setProjectLeader(String projectLeader) {
        this.projectLeader = projectLeader;
    }

    public String getTechInnovContact() {
        return techInnovContact;
    }

    public void setTechInnovContact(String techInnovContact) {
        this.techInnovContact = techInnovContact;
    }

    public String getAchievementName() {
        return achievementName;
    }

    public void setAchievementName(String achievementName) {
        this.achievementName = achievementName;
    }

    public String getAchievementForm() {
        return achievementForm;
    }

    public void setAchievementForm(String achievementForm) {
        this.achievementForm = achievementForm;
    }

    public String getAchievementType() {
        return achievementType;
    }

    public void setAchievementType(String achievementType) {
        this.achievementType = achievementType;
    }

    public String getAchievementIdent() {
        return achievementIdent;
    }

    public void setAchievementIdent(String achievementIdent) {
        this.achievementIdent = achievementIdent;
    }

    public String getAchievementDomain() {
        return achievementDomain;
    }

    public void setAchievementDomain(String achievementDomain) {
        this.achievementDomain = achievementDomain;
    }

    public String getApplicableBizType() {
        return applicableBizType;
    }

    public void setApplicableBizType(String applicableBizType) {
        this.applicableBizType = applicableBizType;
    }

    public String getTechContentIntro() {
        return techContentIntro;
    }

    public void setTechContentIntro(String techContentIntro) {
        this.techContentIntro = techContentIntro;
    }

    public String getMainInnovation() {
        return mainInnovation;
    }

    public void setMainInnovation(String mainInnovation) {
        this.mainInnovation = mainInnovation;
    }

    public String getMainProblems() {
        return mainProblems;
    }

    public void setMainProblems(String mainProblems) {
        this.mainProblems = mainProblems;
    }

    public String getApplicableScenes() {
        return applicableScenes;
    }

    public void setApplicableScenes(String applicableScenes) {
        this.applicableScenes = applicableScenes;
    }

    public String getSciTechValue() {
        return sciTechValue;
    }

    public void setSciTechValue(String sciTechValue) {
        this.sciTechValue = sciTechValue;
    }

    public String getEconomicValue() {
        return economicValue;
    }

    public void setEconomicValue(String economicValue) {
        this.economicValue = economicValue;
    }

    public String getSocialValue() {
        return socialValue;
    }

    public void setSocialValue(String socialValue) {
        this.socialValue = socialValue;
    }

    public String getStrategicValue() {
        return strategicValue;
    }

    public void setStrategicValue(String strategicValue) {
        this.strategicValue = strategicValue;
    }

    public String getTransferLeadUnit() {
        return transferLeadUnit;
    }

    public void setTransferLeadUnit(String transferLeadUnit) {
        this.transferLeadUnit = transferLeadUnit;
    }

    public String getBizDepartment() {
        return bizDepartment;
    }

    public void setBizDepartment(String bizDepartment) {
        this.bizDepartment = bizDepartment;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getPromotionContact() {
        return promotionContact;
    }

    public void setPromotionContact(String promotionContact) {
        this.promotionContact = promotionContact;
    }

    public String getTechMaturity() {
        return techMaturity;
    }

    public void setTechMaturity(String techMaturity) {
        this.techMaturity = techMaturity;
    }

    public Date getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    public Date getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(Date updatedDate) {
        this.updatedDate = updatedDate;
    }

    public String getProcessKey() {
        return processKey;
    }

    public void setProcessKey(String processKey) {
        this.processKey = processKey;
    }

    public Long getCxProcessId() {
        return cxProcessId;
    }

    public void setCxProcessId(Long cxProcessId) {
        this.cxProcessId = cxProcessId;
    }

    public String getAchieveStatus() {
        return achieveStatus;
    }

    public void setAchieveStatus(String achieveStatus) {
        this.achieveStatus = achieveStatus;
    }

    public String getAchieveWriteStatus() {
        return achieveWriteStatus;
    }

    public void setAchieveWriteStatus(String achieveWriteStatus) {
        this.achieveWriteStatus = achieveWriteStatus;
    }

    public Long getProcessId() {
        return processId;
    }

    public void setProcessId(Long processId) {
        this.processId = processId;
    }

    public String getAchievementUnitName() {
        return achievementUnitName;
    }

    public void setAchievementUnitName(String achievementUnitName) {
        this.achievementUnitName = achievementUnitName;
    }

    public String getBelongProvinceName() {
        return belongProvinceName;
    }

    public void setBelongProvinceName(String belongProvinceName) {
        this.belongProvinceName = belongProvinceName;
    }

    public Long getAchieveProcessId() {
        return achieveProcessId;
    }

    public void setAchieveProcessId(Long achieveProcessId) {
        this.achieveProcessId = achieveProcessId;
    }

    public String getTechInterfaceResult() {
        return techInterfaceResult;
    }

    public void setTechInterfaceResult(String techInterfaceResult) {
        this.techInterfaceResult = techInterfaceResult;
    }

    public String getTechInterfaceReason() {
        return techInterfaceReason;
    }

    public void setTechInterfaceReason(String techInterfaceReason) {
        this.techInterfaceReason = techInterfaceReason;
    }

    public String getTechLeaderResult() {
        return techLeaderResult;
    }

    public void setTechLeaderResult(String techLeaderResult) {
        this.techLeaderResult = techLeaderResult;
    }

    public String getTechLeaderReason() {
        return techLeaderReason;
    }

    public void setTechLeaderReason(String techLeaderReason) {
        this.techLeaderReason = techLeaderReason;
    }


    public Long getAchieveLeaderProcessId() {
        return achieveLeaderProcessId;
    }

    public void setAchieveLeaderProcessId(Long achieveLeaderProcessId) {
        this.achieveLeaderProcessId = achieveLeaderProcessId;
    }

    public String getTechLeaderPeople() {
        return techLeaderPeople;
    }

    public void setTechLeaderPeople(String techLeaderPeople) {
        this.techLeaderPeople = techLeaderPeople;
    }

    public String getBizDepartmentUpdate() {
        return bizDepartmentUpdate;
    }

    public void setBizDepartmentUpdate(String bizDepartmentUpdate) {
        this.bizDepartmentUpdate = bizDepartmentUpdate;
    }
}

