package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
import java.io.Serializable;

/**
 * 创新项目申报流程业务数据表(InnovateDeclareInfo)实体类
 *
 * @author lsl
 * @since 2025-10-17 10:46:00
 */

@Entity
@Table(name = "INNOVATE_DECLARE_INFO")
public class InnovateDeclareInfo implements Serializable {
    private static final long serialVersionUID = -54624880067144394L;
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    //主键id
    private Long id_;
    /**
     * 流程
     */     
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
     * 是否本人发起 
     */     
    @Column(name = "SELFIF")
    private String selfif;
    /**
     * 研发项目名称
     */     
    @Column(name = "PROJECT_NAME")
    private String projectname;
    /**
     * 研发单位
     */     
    @Column(name = "RESEARCHANDDEUNIT")
    private String researchanddeunit;
    /**
     * 新增/结转
     */     
    @Column(name = "INSERTRESERVE")
    private String insertreserve;
    /**
     * 项目情况
     */     
    @Column(name = "PROJECTCONDITION")
    private String projectcondition;
    /**
     * 技术创新性
     */     
    @Column(name = "TECHNOLOGICALINNOVATION")
    private String technologicalinnovation;
    /**
     * 预期结果
     */     
    @Column(name = "EXPECTEDRESULTS")
    private String expectedresults;
    /**
     * 专业
     */     
    @Column(name = "PROFESSION")
    private String profession;
    /**
     * 研发活动类型
     */     
    @Column(name = "ACTIVITYTYPE")
    private String activitytype;
    /**
     * 研发项目形式
     */     
    @Column(name = "PROJECTFORM")
    private String projectform;
    /**
     * 研发项目支出类型
     */     
    @Column(name = "EXPENDTYPE")
    private String expendtype;
    /**
     * 备注
     */     
    @Column(name = "REMARK")
    private String remark;
    /**
     * 预算年份
     */     
    @Column(name = "AFFIRMIDEA")
    private String affirmidea;
    /**
     * 当前任务
     */     
    @Column(name = "CURRENT_TASK")
    private String currentTask;
    /**
     * 创建人
     */     
    @Column(name = "CREATOR")
    private String creator;
    /**
     * 研发项目编号
     */     
    @Column(name = "KEY_")
    private String key_;
    /**
     * 项目总预算
     */     
    @Column(name = "TOTAL_INVEST")
    private BigDecimal totalInvest;
    /**
     * 本年总预算金额
     */     
    @Column(name = "CURRENT_INVEST")
    private BigDecimal currentInvest;
    /**
     * 人工费用
     */     
    @Column(name = "LABOR_COST")
    private BigDecimal laborCost;
    /**
     * 直接投入费用
     */     
    @Column(name = "DIRECT_INPUT_COST")
    private BigDecimal directInputCost;
    /**
     * 委托研发费用
     */     
    @Column(name = "DEVELOPMENT_COST")
    private BigDecimal developmentCost;
    /**
     * 其他费用
     */     
    @Column(name = "OTHER_COST")
    private BigDecimal otherCost;
    /**
     * 需求编号
     */     
    @Column(name = "REQUEST_ID")
    private String requestId;
    /**
     * 立项批复日期
     */     
    @Column(name = "PROJECT_APPROVAL_DATE")
    private Date projectApprovalDate;
    /**
     * 拟合作伙伴数量
     */     
    @Column(name = "COOPERATION_NUMBER")
    private Long cooperationNumber;
    /**
     * 项目类型
     */     
    @Column(name = "PROJECT_TYPE")
    private String projectType;
    /**
     * 项目归属业务
     */     
    @Column(name = "VESTING_BUSINESS")
    private String vestingBusiness;
    /**
     * 项目立项计划完成日期
     */     
    @Column(name = "PROJECT_SET_END_DATE")
    private Date projectSetEndDate;
    /**
     * 实施方案制定计划完成日期
     */     
    @Column(name = "IMPLEMENT_PLAN_DATE")
    private Date implementPlanDate;
    /**
     * 合作伙伴合同签订计划完成日期
     */     
    @Column(name = "COOPERATION_SIGN_DATE")
    private Date cooperationSignDate;
    /**
     * 方案设计计划完成日期
     */     
    @Column(name = "PLAN_DESIGN_DATE")
    private Date planDesignDate;
    /**
     * 研究开发计划完成日期
     */     
    @Column(name = "STUDY_DEVELOP_DATE")
    private Date studyDevelopDate;
    /**
     * 验证测试计划完成日期
     */     
    @Column(name = "VERIFICATION_TEST_DATE")
    private Date verificationTestDate;
    /**
     * 项目结项计划完成日期
     */     
    @Column(name = "PROJECT_END_DATE")
    private Date projectEndDate;
    /**
     * 本年度预算:人工费用（元）
     */     
    @Column(name = "LABOR_COST_YEAR")
    private BigDecimal laborCostYear;
    /**
     * 本年度预算：直接投入费用小计（元）
     */     
    @Column(name = "DIRECT_INPUT_COST_SUB_YEAR")
    private BigDecimal directInputCostSubYear;
    /**
     * 本年度预算：委托研发费用小计（元）
     */     
    @Column(name = "DEVELOPMENT_COST_SUB_YEAR")
    private BigDecimal developmentCostSubYear;
    /**
     * 本年度预算：其他费用（元）
     */     
    @Column(name = "OTHER_COST_YEAR")
    private BigDecimal otherCostYear;
    /**
     * 项目总工
     */     
    @Column(name = "PROJECT_MANAGER")
    private String projectManager;


    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public Long getProcessId() {
        return processId;
    }

    public void setProcessId(Long processId) {
        this.processId = processId;
    }

    public String getSelfif() {
        return selfif;
    }

    public void setSelfif(String selfif) {
        this.selfif = selfif;
    }

    public String getProjectname() {
        return projectname;
    }

    public void setProjectname(String projectname) {
        this.projectname = projectname;
    }


    public String getResearchanddeunit() {
        return researchanddeunit;
    }

    public void setResearchanddeunit(String researchanddeunit) {
        this.researchanddeunit = researchanddeunit;
    }

    public String getInsertreserve() {
        return insertreserve;
    }

    public void setInsertreserve(String insertreserve) {
        this.insertreserve = insertreserve;
    }

    public String getProjectcondition() {
        return projectcondition;
    }

    public void setProjectcondition(String projectcondition) {
        this.projectcondition = projectcondition;
    }

    public String getTechnologicalinnovation() {
        return technologicalinnovation;
    }

    public void setTechnologicalinnovation(String technologicalinnovation) {
        this.technologicalinnovation = technologicalinnovation;
    }

    public String getExpectedresults() {
        return expectedresults;
    }

    public void setExpectedresults(String expectedresults) {
        this.expectedresults = expectedresults;
    }

    public String getProfession() {
        return profession;
    }

    public void setProfession(String profession) {
        this.profession = profession;
    }

    public String getActivitytype() {
        return activitytype;
    }

    public void setActivitytype(String activitytype) {
        this.activitytype = activitytype;
    }

    public String getProjectform() {
        return projectform;
    }

    public void setProjectform(String projectform) {
        this.projectform = projectform;
    }

    public String getExpendtype() {
        return expendtype;
    }

    public void setExpendtype(String expendtype) {
        this.expendtype = expendtype;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getAffirmidea() {
        return affirmidea;
    }

    public void setAffirmidea(String affirmidea) {
        this.affirmidea = affirmidea;
    }

    public String getCurrentTask() {
        return currentTask;
    }

    public void setCurrentTask(String currentTask) {
        this.currentTask = currentTask;
    }

    public String getCreator() {
        return creator;
    }

    public void setCreator(String creator) {
        this.creator = creator;
    }

    public String getKey_() {
        return key_;
    }

    public void setKey_(String key_) {
        this.key_ = key_;
    }

    public BigDecimal getTotalInvest() {
        return totalInvest;
    }

    public void setTotalInvest(BigDecimal totalInvest) {
        this.totalInvest = totalInvest;
    }

    public BigDecimal getCurrentInvest() {
        return currentInvest;
    }

    public void setCurrentInvest(BigDecimal currentInvest) {
        this.currentInvest = currentInvest;
    }

    public BigDecimal getLaborCost() {
        return laborCost;
    }

    public void setLaborCost(BigDecimal laborCost) {
        this.laborCost = laborCost;
    }

    public BigDecimal getDirectInputCost() {
        return directInputCost;
    }

    public void setDirectInputCost(BigDecimal directInputCost) {
        this.directInputCost = directInputCost;
    }

    public BigDecimal getDevelopmentCost() {
        return developmentCost;
    }

    public void setDevelopmentCost(BigDecimal developmentCost) {
        this.developmentCost = developmentCost;
    }

    public BigDecimal getOtherCost() {
        return otherCost;
    }

    public void setOtherCost(BigDecimal otherCost) {
        this.otherCost = otherCost;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public Date getProjectApprovalDate() {
        return projectApprovalDate;
    }

    public void setProjectApprovalDate(Date projectApprovalDate) {
        this.projectApprovalDate = projectApprovalDate;
    }

    public Long getCooperationNumber() {
        return cooperationNumber;
    }

    public void setCooperationNumber(Long cooperationNumber) {
        this.cooperationNumber = cooperationNumber;
    }

    public String getProjectType() {
        return projectType;
    }

    public void setProjectType(String projectType) {
        this.projectType = projectType;
    }

    public String getVestingBusiness() {
        return vestingBusiness;
    }

    public void setVestingBusiness(String vestingBusiness) {
        this.vestingBusiness = vestingBusiness;
    }

    public Date getProjectSetEndDate() {
        return projectSetEndDate;
    }

    public void setProjectSetEndDate(Date projectSetEndDate) {
        this.projectSetEndDate = projectSetEndDate;
    }

    public Date getImplementPlanDate() {
        return implementPlanDate;
    }

    public void setImplementPlanDate(Date implementPlanDate) {
        this.implementPlanDate = implementPlanDate;
    }

    public Date getCooperationSignDate() {
        return cooperationSignDate;
    }

    public void setCooperationSignDate(Date cooperationSignDate) {
        this.cooperationSignDate = cooperationSignDate;
    }

    public Date getPlanDesignDate() {
        return planDesignDate;
    }

    public void setPlanDesignDate(Date planDesignDate) {
        this.planDesignDate = planDesignDate;
    }

    public Date getStudyDevelopDate() {
        return studyDevelopDate;
    }

    public void setStudyDevelopDate(Date studyDevelopDate) {
        this.studyDevelopDate = studyDevelopDate;
    }

    public Date getVerificationTestDate() {
        return verificationTestDate;
    }

    public void setVerificationTestDate(Date verificationTestDate) {
        this.verificationTestDate = verificationTestDate;
    }

    public Date getProjectEndDate() {
        return projectEndDate;
    }

    public void setProjectEndDate(Date projectEndDate) {
        this.projectEndDate = projectEndDate;
    }

    public BigDecimal getLaborCostYear() {
        return laborCostYear;
    }

    public void setLaborCostYear(BigDecimal laborCostYear) {
        this.laborCostYear = laborCostYear;
    }

    public BigDecimal getDirectInputCostSubYear() {
        return directInputCostSubYear;
    }

    public void setDirectInputCostSubYear(BigDecimal directInputCostSubYear) {
        this.directInputCostSubYear = directInputCostSubYear;
    }

    public BigDecimal getDevelopmentCostSubYear() {
        return developmentCostSubYear;
    }

    public void setDevelopmentCostSubYear(BigDecimal developmentCostSubYear) {
        this.developmentCostSubYear = developmentCostSubYear;
    }

    public BigDecimal getOtherCostYear() {
        return otherCostYear;
    }

    public void setOtherCostYear(BigDecimal otherCostYear) {
        this.otherCostYear = otherCostYear;
    }

    public String getProjectManager() {
        return projectManager;
    }

    public void setProjectManager(String projectManager) {
        this.projectManager = projectManager;
    }
}

