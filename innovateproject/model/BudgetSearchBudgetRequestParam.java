package com.ultra.uflow.extend.innovatev4.innovateproject.model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * Description: 预算_研发类预算项目预算信息同步接受参数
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
 * 2022年 05 月 20日   16:50         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
public class BudgetSearchBudgetRequestParam {
    /**
     *  操作类型
     */
    private String actionType;
    /**
     * 预算编码
     */
    private String budgetCode;
    /**
     * 预算名称
     */
    private String budgetName;
    /**
     * 新增/结转(1新增)
     */
    private String isNew;
    /**
     * 预算,项目年份
     */
    private String budgetYear;
    /**
     * 研发项目支出类型
     */
    private String primaryType;
    /**
     * 研发单位
     */
    private String createUnit;
    /**
     * 项目归属业务
     */
    private String vestingBusiness;
    /**
     * 专业领域
     */
    private String professional;
    /**
     * 总预算:人工费用（元）
     */
    private BigDecimal laborCostAll;
    /**
     * 总预算：直接投入费用-资本类（元）
     */
    private BigDecimal directInputCostCapitalAll;
    /**
     * 总预算：直接投入费用-成本类（元）
     */
    private BigDecimal directInputCostAll;
    /**
     * 总预算：直接投入费用小计（元）
     */
    private BigDecimal directInputCostSubAll;
    /**
     * 总预算：委托研发费用-资本类（元）
     */
    private BigDecimal developmentCostCapitalAll;
    /**
     * 总预算：委托研发费用-成本类（元）
     */
    private BigDecimal developmentCostAll;
    /**
     * 总预算：委托研发费用小计（元）
     */
    private BigDecimal developmentCostSubAll;
    /**
     * 总预算：其他费用（元）
     */
    private BigDecimal otherCostAll;
    /**
     * 总预算:项目总预算（元）
     */
    private BigDecimal totalInvest;
    /**
     * 本年度预算:人工费用（元）
     */
    private BigDecimal laborCostYear;
    /**
     * 本年度预算：直接投入费用-资本类（元）
     */
    private BigDecimal directInputCostCapitalYear;
    /**
     * 本年度预算：直接投入费用-成本类（元）
     */
    private BigDecimal directInputCostYear;
    /**
     * 本年度预算：直接投入费用小计（元）
     */
    private BigDecimal directInputCostSubYear;
    /**
     *本年度预算：委托研发费用-资本类（元）
     */
    private BigDecimal developmentCostCapitalYear;
    /**
     * 本年度预算：委托研发费用-成本类（元）
     */
    private BigDecimal developmentCostYear;
    /**
     * 本年度预算：委托研发费用小计（元）
     */
    private BigDecimal developmentCostSubYear;
    /**
     * 本年度预算：其他费用（元）
     */
    private BigDecimal otherCostYear;
    /**
     * 本年度预算:项目本年度预算（元）
     */
    private BigDecimal currentInvest;
    /**
     * 备注
     */
    private String remarks;
    /**
     * 计划开始日期
     */
    private Date planStartTime;
    /**
     * 计划结束日期
     */
    private Date planEndTime;

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getBudgetCode() {
        return budgetCode;
    }

    public void setBudgetCode(String budgetCode) {
        this.budgetCode = budgetCode;
    }

    public String getBudgetName() {
        return budgetName;
    }

    public void setBudgetName(String budgetName) {
        this.budgetName = budgetName;
    }

    public String getIsNew() {
        return isNew;
    }

    public void setIsNew(String isNew) {
        this.isNew = isNew;
    }

    public String getBudgetYear() {
        return budgetYear;
    }

    public void setBudgetYear(String budgetYear) {
        this.budgetYear = budgetYear;
    }

    public String getPrimaryType() {
        return primaryType;
    }

    public void setPrimaryType(String primaryType) {
        this.primaryType = primaryType;
    }

    public String getCreateUnit() {
        return createUnit;
    }

    public void setCreateUnit(String createUnit) {
        this.createUnit = createUnit;
    }

    public String getVestingBusiness() {
        return vestingBusiness;
    }

    public void setVestingBusiness(String vestingBusiness) {
        this.vestingBusiness = vestingBusiness;
    }

    public String getProfessional() {
        return professional;
    }

    public void setProfessional(String professional) {
        this.professional = professional;
    }

    public BigDecimal getLaborCostAll() {
        return laborCostAll;
    }

    public void setLaborCostAll(BigDecimal laborCostAll) {
        this.laborCostAll = laborCostAll;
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



    public BigDecimal getDevelopmentCostCapitalAll() {
        return developmentCostCapitalAll;
    }

    public void setDevelopmentCostCapitalAll(BigDecimal developmentCostCapitalAll) {
        this.developmentCostCapitalAll = developmentCostCapitalAll;
    }

    public BigDecimal getDevelopmentCostAll() {
        return developmentCostAll;
    }

    public void setDevelopmentCostAll(BigDecimal developmentCostAll) {
        this.developmentCostAll = developmentCostAll;
    }

    public BigDecimal getDirectInputCostSubAll() {
        return directInputCostSubAll;
    }

    public void setDirectInputCostSubAll(BigDecimal directInputCostSubAll) {
        this.directInputCostSubAll = directInputCostSubAll;
    }

    public BigDecimal getDevelopmentCostSubAll() {
        return developmentCostSubAll;
    }

    public void setDevelopmentCostSubAll(BigDecimal developmentCostSubAll) {
        this.developmentCostSubAll = developmentCostSubAll;
    }

    public BigDecimal getOtherCostAll() {
        return otherCostAll;
    }

    public void setOtherCostAll(BigDecimal otherCostAll) {
        this.otherCostAll = otherCostAll;
    }

    public BigDecimal getTotalInvest() {
        return totalInvest;
    }

    public void setTotalInvest(BigDecimal totalInvest) {
        this.totalInvest = totalInvest;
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

    public BigDecimal getCurrentInvest() {
        return currentInvest;
    }

    public void setCurrentInvest(BigDecimal currentInvest) {
        this.currentInvest = currentInvest;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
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
}
