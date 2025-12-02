package com.ultra.uflow.extend.innovatev4.innovateproject.model;


import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * (Innovativeproject)表实体类
 *
 * @author makejava
 * @since 2022-06-02 15:48:16
 */
@SuppressWarnings("serial")
@Entity
@Table(name = "INNOVATIVBUDGET_INFO")
public class InnovativeInfo implements Serializable {
    private static final long serialVersionUID = -23699579064028878L;
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    //主键id
    private Long id_;

    @Column(name = "PROCESS_ID")
    private Long processId;

    @Column(name = "FORMTEMPLATE_")
    private String formtemplate_;
    //是否本人发起
    @Column(name = "SELFIF")
    private String selfif;
    //创新项目管理员
    @Column(name = "CXPROJECTMANAGER")
    private String cxprojectmanager;
    //牵头部门
    @Column(name = "INITIATORDEPART")
    private String initiatordepart;
    //联系人电话
    @Column(name = "FILTERTEL")
    private String filtertel;
    //联系人邮箱
    @Column(name = "FILTEREMAIL")
    private String filteremail;
    //项目预算是否来自财务系统
    @Column(name = "IFCOMEFINANCE")
    private String ifcomefinance;
    //研发项目名称
    @Column(name = "PROJECTNAME")
    private String projectname;
    //研发项目名称
    @Column(name = "PROJECTNAMEBUDGET")
    private String projectnamebudget;
    //预算编码
    @Column(name = "BUDGETCODING")
    private String budgetcoding;
    //研发单位
    @Column(name = "RESEARCHANDDEUNIT")
    private String researchanddeunit;
    //新增结转
    @Column(name = "INSERTRESERVE")
    private String insertreserve;
    //项目情况
    @Column(name = "PROJECTCONDITION")
    private String projectcondition;
    //技术创新性
    @Column(name = "TECHNOLOGICALINNOVATION")
    private String technologicalinnovation;
    //预期结果
    @Column(name = "EXPECTEDRESULTS")
    private String expectedresults;
    //专业条线
    @Column(name = "PROFESSIONALLINE")
    private String professionalline;
    //专业
    @Column(name = "PROFESSION")
    private String profession;
    //研发活动类型
    @Column(name = "ACTIVITYTYPE")
    private String activitytype;
    //研发项目形式
    @Column(name = "PROJECTFORM")
    private String projectform;
    //计划开始日期
    @Column(name = "PLANSTARTTIME")
    private Date planstarttime;
    //计划结束日期
    @Column(name = "PLANENDTIME")
    private Date planendtime;
    //研发预算
    @Column(name = "COSTBUDGET")
    private String costbudget;
    //研发项目支出类型
    @Column(name = "EXPENDTYPE")
    private String expendtype;
    //本年总预算
    @Column(name = "FIELDSUMBUDGET")
    private BigDecimal fieldsumbudget;
    //研发项目经理
    @Column(name = "PROJECTMANAGER")
    private String projectmanager;
    //备注
    @Column(name = "REMARK")
    private String remark;
    //审批人
    @Column(name = "HQKJMAN")
    private String hqkjman;
    //审批时间
    @Column(name = "HQJKTIME")
    private Date hqjktime;
    //处理方式
    @Column(name = "DEALTYPE")
    private String dealtype;
    //审批意见
    @Column(name = "HQJKIDEA")
    private String hqjkidea;
    //部门领导审批
    @Column(name = "APPOVER")
    private String appover;
    //审批时间
    @Column(name = "APPROVERTIME")
    private Date approvertime;
    //是否同意
    @Column(name = "ISPASS")
    private String ispass;
    //审批意见
    @Column(name = "APPROVEROPINION")
    private String approveropinion;
    //确认意见
    @Column(name = "AFFIRMIDEA")
    private String affirmidea;
    //结题人
    @Column(name = "OVERMAN")
    private String overman;
    //结题时间
    @Column(name = "OVERTIME")
    private Date overtime;
    //结题备注
    @Column(name = "REMARKTEXT")
    private String remarktext;
    //省份
    @Column(name = "PROVINCE")
    private String province;
    //地市
    @Column(name = "CITY")
    private String city;
    //当前环节
    @Column(name = "CURRENT_LINK")
    private String currentLink;
    //当前任务
    @Column(name = "CURRENT_TASK")
    private String currenTask;
    //当前处理人
    @Column(name = "CURRENT_HANDLER")
    private String currenHandler;
    //创建人
    @Column(name = "CREATOR")
    private String creator;
    //创建人姓名
    @Column(name = "CREAT_NAME")
    private String creatName;//创建人姓名

    //创建时间
    @Column(name = "CREATE_DATE")
    private Date createDate;
    //标题
    @Column(name = "KEY_")
    private String key;
    //流程结束时间
    @Column(name = "END_DATE")
    private Date endDate;
    @Column(name = "TOTAL_INVEST")
    private BigDecimal totalInvest;
    @Column(name = "CURRENT_INVEST")
    private BigDecimal currentInvest;
    @Column(name = "LABOR_COST")
    private BigDecimal laborCost;
    @Column(name = "DIRECT_INPUT_COST")
    private BigDecimal directInputCost;
    @Column(name = "DEVELOPMENT_COST")
    private BigDecimal developmentCost;
    @Column(name = "OTHER_COST")
    private BigDecimal otherCost;
    @Column(name = "USED_INVEST")
    private BigDecimal uesdInvest;
    @Column(name = "REMAININVEST")
    private BigDecimal remainInvest;
    @Column(name="REQUEST_ID")
    private String requestId;
    @Column(name="IS_NEW")
    private String isNew;


    //新增字段
    //立项总预算
    @Column(name = "LX_FIELDSUMBUDGET")
    private BigDecimal lxFieldsumbudget;
    //立项人工费用
    @Column(name = "LX_LABOR_COST")
    private BigDecimal lxLaborCost;
    //立项直接投入费用
    @Column(name = "LX_DIRECT_INPUT_COST")
    private BigDecimal lxDirectInputCost;
    //立项委托研发费用
    @Column(name = "LX_DEVELOPMENT_COST")
    private BigDecimal lxDevelopmentCost;
    //立项其它费用
    @Column(name = "LX_OTHER_COST")
    private BigDecimal lxOtherCost;

    /**
     * 2024-2.28添加
    /**
     * 立项批复日期
     */
    @Column(name="PROJECT_APPROVAL_DATE")
    private Date projectApprovalDate;
    /**
     * 拟合作伙伴数量
     */
    @Column(name="COOPERATION_NUMBER")
    private Long cooperationNumber;
    /**
     * 项目类型
     */
    @Column(name="PROJECT_TYPE")
    private String projectType;
    /**
     * 项目归属业务
     */
        @Column(name="VESTING_BUSINESS")
    private String vestingBusiness;
    /**
     * 项目立项计划完成日期
     */
    @Column(name="PROJECT_SET_END_DATE")
    private Date projectSetEndDate;
    /**
     * 实施方案制定计划完成日期
     */
    @Column(name="IMPLEMENT_PLAN_DATE")
    private Date implementPlanDate;
    /**
     * 合作伙伴合同签订计划完成日期
     */
    @Column(name="COOPERATION_SIGN_DATE")
    private Date cooperationSignDate;
    /**
     * 方案设计计划完成日期
     */
    @Column(name="PLAN_DESIGN_DATE")
    private Date planDesignDate;
    /**
     * 研究开发计划完成日期
     */
    @Column(name="STUDY_DEVELOP_DATE")
    private Date studyDevelopDate;
    /**
     * 验证测试计划完成日期
     */
    @Column(name="VERIFICATION_TEST_DATE")
    private Date verificationTestDate;
    /**
     * 项目结项计划完成日期
     */
    @Column(name="PROJECT_END_DATE")
    private Date projectEndDate;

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


    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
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

    public BigDecimal getUesdInvest() {
        return uesdInvest;
    }

    public void setUesdInvest(BigDecimal uesdInvest) {
        this.uesdInvest = uesdInvest;
    }

    public BigDecimal getRemainInvest() {
        return remainInvest;
    }

    public void setRemainInvest(BigDecimal remainInvest) {
        this.remainInvest = remainInvest;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }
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

    public String getFormtemplate_() {
        return formtemplate_;
    }

    public void setFormtemplate_(String formtemplate_) {
        this.formtemplate_ = formtemplate_;
    }

    public String getSelfif() {
        return selfif;
    }

    public void setSelfif(String selfif) {
        this.selfif = selfif;
    }

    public String getCxprojectmanager() {
        return cxprojectmanager;
    }

    public void setCxprojectmanager(String cxprojectmanager) {
        this.cxprojectmanager = cxprojectmanager;
    }

    public String getInitiatordepart() {
        return initiatordepart;
    }

    public void setInitiatordepart(String initiatordepart) {
        this.initiatordepart = initiatordepart;
    }

    public String getFiltertel() {
        return filtertel;
    }

    public void setFiltertel(String filtertel) {
        this.filtertel = filtertel;
    }

    public String getFilteremail() {
        return filteremail;
    }

    public void setFilteremail(String filteremail) {
        this.filteremail = filteremail;
    }

    public String getIfcomefinance() {
        return ifcomefinance;
    }

    public void setIfcomefinance(String ifcomefinance) {
        this.ifcomefinance = ifcomefinance;
    }

    public String getProjectname() {
        return projectname;
    }

    public void setProjectname(String projectname) {
        this.projectname = projectname;
    }

    public String getProjectnamebudget() {
        return projectnamebudget;
    }

    public void setProjectnamebudget(String projectnamebudget) {
        this.projectnamebudget = projectnamebudget;
    }

    public String getBudgetcoding() {
        return budgetcoding;
    }

    public void setBudgetcoding(String budgetcoding) {
        this.budgetcoding = budgetcoding;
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

    public String getProfessionalline() {
        return professionalline;
    }

    public void setProfessionalline(String professionalline) {
        this.professionalline = professionalline;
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

    public Date getPlanstarttime() {
        return planstarttime;
    }

    public void setPlanstarttime(Date planstarttime) {
        this.planstarttime = planstarttime;
    }

    public Date getPlanendtime() {
        return planendtime;
    }

    public void setPlanendtime(Date planendtime) {
        this.planendtime = planendtime;
    }

    public String getCostbudget() {
        return costbudget;
    }

    public void setCostbudget(String costbudget) {
        this.costbudget = costbudget;
    }

    public String getExpendtype() {
        return expendtype;
    }

    public void setExpendtype(String expendtype) {
        this.expendtype = expendtype;
    }

    public BigDecimal getFieldsumbudget() {
        return fieldsumbudget;
    }

    public void setFieldsumbudget(BigDecimal fieldsumbudget) {
        this.fieldsumbudget = fieldsumbudget;
    }

    public String getProjectmanager() {
        return projectmanager;
    }

    public void setProjectmanager(String projectmanager) {
        this.projectmanager = projectmanager;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getHqkjman() {
        return hqkjman;
    }

    public void setHqkjman(String hqkjman) {
        this.hqkjman = hqkjman;
    }

    public Date getHqjktime() {
        return hqjktime;
    }

    public void setHqjktime(Date hqjktime) {
        this.hqjktime = hqjktime;
    }

    public String getDealtype() {
        return dealtype;
    }

    public void setDealtype(String dealtype) {
        this.dealtype = dealtype;
    }

    public String getHqjkidea() {
        return hqjkidea;
    }

    public void setHqjkidea(String hqjkidea) {
        this.hqjkidea = hqjkidea;
    }

    public String getAppover() {
        return appover;
    }

    public void setAppover(String appover) {
        this.appover = appover;
    }

    public Date getApprovertime() {
        return approvertime;
    }

    public void setApprovertime(Date approvertime) {
        this.approvertime = approvertime;
    }

    public String getIspass() {
        return ispass;
    }

    public void setIspass(String ispass) {
        this.ispass = ispass;
    }

    public String getApproveropinion() {
        return approveropinion;
    }

    public void setApproveropinion(String approveropinion) {
        this.approveropinion = approveropinion;
    }

    public String getAffirmidea() {
        return affirmidea;
    }

    public void setAffirmidea(String affirmidea) {
        this.affirmidea = affirmidea;
    }

    public String getOverman() {
        return overman;
    }

    public void setOverman(String overman) {
        this.overman = overman;
    }

    public Date getOvertime() {
        return overtime;
    }

    public void setOvertime(Date overtime) {
        this.overtime = overtime;
    }

    public String getRemarktext() {
        return remarktext;
    }

    public void setRemarktext(String remarktext) {
        this.remarktext = remarktext;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCurrentLink() {
        return currentLink;
    }

    public void setCurrentLink(String currentLink) {
        this.currentLink = currentLink;
    }

    public String getCurrenTask() {
        return currenTask;
    }

    public void setCurrenTask(String currenTask) {
        this.currenTask = currenTask;
    }

    public String getCurrenHandler() {
        return currenHandler;
    }

    public void setCurrenHandler(String currenHandler) {
        this.currenHandler = currenHandler;
    }

    public String getCreator() {
        return creator;
    }

    public void setCreator(String creator) {
        this.creator = creator;
    }

    public String getCreatName() {
        return creatName;
    }

    public void setCreatName(String creatName) {
        this.creatName = creatName;
    }

    public String getIsNew() {
        return isNew;
    }

    public void setIsNew(String isNew) {
        this.isNew = isNew;
    }

    public BigDecimal getLxFieldsumbudget() {
        return lxFieldsumbudget;
    }

    public void setLxFieldsumbudget(BigDecimal lxFieldsumbudget) {
        this.lxFieldsumbudget = lxFieldsumbudget;
    }

    public BigDecimal getLxLaborCost() {
        return lxLaborCost;
    }

    public void setLxLaborCost(BigDecimal lxLaborCost) {
        this.lxLaborCost = lxLaborCost;
    }

    public BigDecimal getLxDirectInputCost() {
        return lxDirectInputCost;
    }

    public void setLxDirectInputCost(BigDecimal lxDirectInputCost) {
        this.lxDirectInputCost = lxDirectInputCost;
    }

    public BigDecimal getLxDevelopmentCost() {
        return lxDevelopmentCost;
    }

    public void setLxDevelopmentCost(BigDecimal lxDevelopmentCost) {
        this.lxDevelopmentCost = lxDevelopmentCost;
    }

    public BigDecimal getLxOtherCost() {
        return lxOtherCost;
    }

    public void setLxOtherCost(BigDecimal lxOtherCost) {
        this.lxOtherCost = lxOtherCost;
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
}
