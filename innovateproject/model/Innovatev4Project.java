package com.ultra.uflow.extend.innovatev4.innovateproject.model;

import org.springframework.format.annotation.DateTimeFormat;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * (Innovatev4Project)实体类
 *
 * @author lsl
 * @since 2022-05-20 22:15:01
 */
@SuppressWarnings("squid:S00116")
@Entity
@Table(name = "INNOVATEV4_PROJECT")
public class Innovatev4Project implements Serializable {
    private static final long serialVersionUID = -23699579064028878L;
    /**
    * 主键ID
    */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Integer id_;
    /**
    * 流程ID
    */
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
    * 是否本人发起
    */
    @Column(name = "SELFIF")
    private String selfif;
    /**
    * 创新项目管理员
    */
    @Column(name = "CXPROJECT_MANAGER")
    private String cxprojectManager;
    /**
    * 牵头部门
    */
    @Column(name = "INIT_DEPT")
    private String initDept;
    /**
    * 联系人电话
    */
    @Column(name = "FILTER_TEL")
    private String filterTel;
    /**
    * 联系人邮箱
    */
    @Column(name = "FILTER_EMAIL")
    private String filterEmail;
    /**
    * 课题名称
    */
    @Column(name = "TITLE")
    private String title;
    /**
    * 研发项目名称
    */
    @Column(name = "PROJECT_NAME")
    private String projectName;
    /**
    * 预算编码
    */
    @Column(name = "BUDGET_CODING")
    private String budgetCoding;
    /**
    * 项目预算是否来自财务预算系统
    */
    @Column(name = "IF_COME_FINACE")
    private String ifComeFinace;
    /**
    * 研发单位
    */
    @Column(name = "RESEARCH_UNIT")
    private String researchUnit;
    /**
    * 新增或者结转
    */
    @Column(name = "INSERT_RESERVE")
    private String insertReserve;
    /**
    * 项目情况
    */
    @Column(name = "PEOJECT_CODITION")
    private String peojectCodition;
    /**
    * 技术创新性
    */
    @Column(name = "TEC_INNOVATION")
    private String tecInnovation;
    /**
    * 预算结果
    */
    @Column(name = "EXPECTE_RESULTS")
    private String expecteResults;
    /**
    * 专业条线
    */
    @Column(name = "PROFESSIONAL_LINE")
    private String professionalLine;
    /**
    * 专业
    */
    @Column(name = "PROFESSION")
    private String profession;
    /**
    * 研发活动类型
    */
    @Column(name = "ACTIVITY_TYPE")
    private String activityType;
    /**
    * 研发项目形式
    */
    @Column(name = "PROJECT_FORM")
    private String projectForm;
    /**
    * 计划开始日期
    */
    @Column(name = "PLAN_START_TIME")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date planStartTime;
    /**
    * 计划结束日期
    */
    @Column(name = "PLAN_END_TIME")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date planEndTime;
    /**
    * 本年总预算(元)
    */
    @Column(name = "FIELD_SUM_BUDGET")
    private BigDecimal fieldSumBudget;
    /**
    * 研发项目经理
    */
    @Column(name = "PROJECT_MANAGER")
    private String projectManager;
    /**
    * 备注
    */
    @Column(name = "REMARS")
    private String remars;
    /**
     * 研发预算
     */
    @Column(name = "RESEARCH_BUDGET")
    private String researchBudget;
    /**
     * 研发项目支出类型
     */
    @Column(name = "EXPEND_TYPE")
    private String expendType;
    /**
     * 项目总金额（元）--总预算
     */
    @Column(name = "TOTALINVEST")
    private BigDecimal totalinvest;
    /**
     * 其中：人工费用（元）--总预算
     */
    @Column(name = "LABOR_COST")
    private BigDecimal laborCost;
    /**
     * 其中：直接投入费用小计（元）--总预算
     */
    @Column(name = "DIRECTINPUT_COST")
    private BigDecimal directinputCost;
    /**
     * 其中：委托研发费用小计（元）--总预算
     */
    @Column(name = "DEVELOPMENT_COST")
    private BigDecimal developmentCost;
    /**
     * 其中：其他费用（元）--总预算
     */
    @Column(name = "OTHER_COST")
    private BigDecimal otherCost;
    /**
     * 往年已使用金额（元）
     */
    @Column(name = "USED_INVEST")
    private BigDecimal usedInvest;
    /**
     * 剩余可用金额（元）
     */
    @Column(name = "REMAIN_INVEST")
    private BigDecimal remainInvest;
    /**
     * 预算/项目年份
     */
    @Column(name = "BUDGET_YEAR")
    private String budgetYear;

    /**
     * 总预算：直接投入费用-资本类（元）
     */
    @Column(name = "DIRECT_INPUT_COST_CAPITAL_ALL")
    private BigDecimal directInputCostCapitalAll;
    /**
     * 总预算：直接投入费用-成本类（元）
     */
    @Column(name = "DIRECT_INPUT_COST_ALL")
    private BigDecimal directInputCostAll;
    /**
     * 总预算：委托研发费用-成本类（元）
     */
    @Column(name = "DEVELOPMENT_COST_ALL")
    private BigDecimal developmentCostAll;
    /**
     * 总预算：委托研发费用-资本类（元）
     */
    @Column(name = "DEVELOPMENT_COST_CAPITAL_ALL")
    private BigDecimal developmentCostCapitalAll;
    /**
     * 本年度预算:人工费用（元）
     */
    @Column(name = "LABOR_COST_YEAR")
    private BigDecimal laborCostYear;
    /**
     * 本年度预算：直接投入费用-资本类（元）
     */
    @Column(name = "DIRECT_INPUT_COST_CAPITAL_YEAR")
    private BigDecimal directInputCostCapitalYear;
    /**
     * 本年度预算：直接投入费用-成本类（元）
     */
    @Column(name = "DIRECT_INPUT_COST_YEAR")
    private BigDecimal directInputCostYear;
    /**
     * 本年度预算：直接投入费用小计（元）
     */
    @Column(name = "DIRECT_INPUT_COST_SUB_YEAR")
    private BigDecimal directInputCostSubYear;
    /**
     * 本年度预算：委托研发费用-资本类（元）
     */
    @Column(name = "DEVELOPMENT_COST_CAPITAL_YEAR")
    private BigDecimal developmentCostCapitalYear;
    /**
     * 本年度预算：委托研发费用-成本类（元）
     */
    @Column(name = "DEVELOPMENT_COST_YEAR")
    private BigDecimal developmentCostYear;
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
     * 新旧区别
     */
    @Column(name = "TYPE_")
    private String type;

    /**
     * 项目归属业务
     */
    @Column(name = "VESTING_BUSINESS")
    private String vestingBusiness;


    public BigDecimal getTotalinvest() {
        return totalinvest;
    }

    public void setTotalinvest(BigDecimal totalinvest) {
        this.totalinvest = totalinvest;
    }

    public BigDecimal getLaborCost() {
        return laborCost;
    }

    public void setLaborCost(BigDecimal laborCost) {
        this.laborCost = laborCost;
    }

    public BigDecimal getDirectinputCost() {
        return directinputCost;
    }

    public void setDirectinputCost(BigDecimal directinputCost) {
        this.directinputCost = directinputCost;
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

    public BigDecimal getUsedInvest() {
        return usedInvest;
    }

    public void setUsedInvest(BigDecimal usedInvest) {
        this.usedInvest = usedInvest;
    }

    public BigDecimal getRemainInvest() {
        return remainInvest;
    }

    public void setRemainInvest(BigDecimal remainInvest) {
        this.remainInvest = remainInvest;
    }

    public Integer getId_() {
        return id_;
    }

    public void setId_(Integer id_) {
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

    public String getCxprojectManager() {
        return cxprojectManager;
    }

    public void setCxprojectManager(String cxprojectManager) {
        this.cxprojectManager = cxprojectManager;
    }

    public String getInitDept() {
        return initDept;
    }

    public void setInitDept(String initDept) {
        this.initDept = initDept;
    }

    public String getFilterTel() {
        return filterTel;
    }

    public String getResearchBudget() {
        return researchBudget;
    }

    public void setResearchBudget(String researchBudget) {
        this.researchBudget = researchBudget;
    }

    public String getExpendType() {
        return expendType;
    }

    public void setExpendType(String expendType) {
        this.expendType = expendType;
    }

    public void setFilterTel(String filterTel) {
        this.filterTel = filterTel;
    }

    public String getFilterEmail() {
        return filterEmail;
    }

    public void setFilterEmail(String filterEmail) {
        this.filterEmail = filterEmail;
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

    public String getBudgetCoding() {
        return budgetCoding;
    }

    public void setBudgetCoding(String budgetCoding) {
        this.budgetCoding = budgetCoding;
    }

    public String getIfComeFinace() {
        return ifComeFinace;
    }

    public void setIfComeFinace(String ifComeFinace) {
        this.ifComeFinace = ifComeFinace;
    }

    public String getResearchUnit() {
        return researchUnit;
    }

    public void setResearchUnit(String researchUnit) {
        this.researchUnit = researchUnit;
    }

    public String getInsertReserve() {
        return insertReserve;
    }

    public void setInsertReserve(String insertReserve) {
        this.insertReserve = insertReserve;
    }

    public String getPeojectCodition() {
        return peojectCodition;
    }

    public void setPeojectCodition(String peojectCodition) {
        this.peojectCodition = peojectCodition;
    }

    public String getTecInnovation() {
        return tecInnovation;
    }

    public void setTecInnovation(String tecInnovation) {
        this.tecInnovation = tecInnovation;
    }

    public String getExpecteResults() {
        return expecteResults;
    }

    public void setExpecteResults(String expecteResults) {
        this.expecteResults = expecteResults;
    }

    public String getProfessionalLine() {
        return professionalLine;
    }

    public void setProfessionalLine(String professionalLine) {
        this.professionalLine = professionalLine;
    }

    public String getProfession() {
        return profession;
    }

    public void setProfession(String profession) {
        this.profession = profession;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public String getProjectForm() {
        return projectForm;
    }

    public void setProjectForm(String projectForm) {
        this.projectForm = projectForm;
    }

    public Date getPlanStartTime() {
        return planStartTime;
    }

    public void setPlanStartTime(Date planStartTime) {
        this.planStartTime = planStartTime;
    }

    public Date getPlanEndTime() {
        return planEndTime;
    }

    public void setPlanEndTime(Date planEndTime) {
        this.planEndTime = planEndTime;
    }

    public BigDecimal getFieldSumBudget() {
        return fieldSumBudget;
    }

    public void setFieldSumBudget(BigDecimal fieldSumBudget) {
        this.fieldSumBudget = fieldSumBudget;
    }

    public String getProjectManager() {
        return projectManager;
    }

    public void setProjectManager(String projectManager) {
        this.projectManager = projectManager;
    }

    public String getRemars() {
        return remars;
    }

    public void setRemars(String remars) {
        this.remars = remars;
    }

    public String getBudgetYear() {
        return budgetYear;
    }

    public void setBudgetYear(String budgetYear) {
        this.budgetYear = budgetYear;
    }

    public BigDecimal getDirectInputCostCapitalAll() {
        return directInputCostCapitalAll;
    }

    public void setDirectInputCostCapitalAll(BigDecimal directInputCostCapitalAll) {
        this.directInputCostCapitalAll = directInputCostCapitalAll;
    }

    public BigDecimal getDirectInputCostAll() {
        return directInputCostAll;
    }

    public void setDirectInputCostAll(BigDecimal directInputCostAll) {
        this.directInputCostAll = directInputCostAll;
    }

    public BigDecimal getDevelopmentCostAll() {
        return developmentCostAll;
    }

    public void setDevelopmentCostAll(BigDecimal developmentCostAll) {
        this.developmentCostAll = developmentCostAll;
    }

    public BigDecimal getDevelopmentCostCapitalAll() {
        return developmentCostCapitalAll;
    }

    public void setDevelopmentCostCapitalAll(BigDecimal developmentCostCapitalAll) {
        this.developmentCostCapitalAll = developmentCostCapitalAll;
    }

    public BigDecimal getLaborCostYear() {
        return laborCostYear;
    }

    public void setLaborCostYear(BigDecimal laborCostYear) {
        this.laborCostYear = laborCostYear;
    }

    public BigDecimal getDirectInputCostCapitalYear() {
        return directInputCostCapitalYear;
    }

    public void setDirectInputCostCapitalYear(BigDecimal directInputCostCapitalYear) {
        this.directInputCostCapitalYear = directInputCostCapitalYear;
    }

    public BigDecimal getDirectInputCostYear() {
        return directInputCostYear;
    }

    public void setDirectInputCostYear(BigDecimal directInputCostYear) {
        this.directInputCostYear = directInputCostYear;
    }

    public BigDecimal getDirectInputCostSubYear() {
        return directInputCostSubYear;
    }

    public void setDirectInputCostSubYear(BigDecimal directInputCostSubYear) {
        this.directInputCostSubYear = directInputCostSubYear;
    }

    public BigDecimal getDevelopmentCostCapitalYear() {
        return developmentCostCapitalYear;
    }

    public void setDevelopmentCostCapitalYear(BigDecimal developmentCostCapitalYear) {
        this.developmentCostCapitalYear = developmentCostCapitalYear;
    }

    public BigDecimal getDevelopmentCostYear() {
        return developmentCostYear;
    }

    public void setDevelopmentCostYear(BigDecimal developmentCostYear) {
        this.developmentCostYear = developmentCostYear;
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getVestingBusiness() {
        return vestingBusiness;
    }

    public void setVestingBusiness(String vestingBusiness) {
        this.vestingBusiness = vestingBusiness;
    }
}
