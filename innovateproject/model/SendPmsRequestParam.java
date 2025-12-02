package com.ultra.uflow.extend.innovatev4.innovateproject.model;

import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * Description:推送pms参数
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
public class SendPmsRequestParam {
    private String actionType;//操作类型
    private String requestId;//需求编号
    private String budgetCode;//编码
    private String budgetName;//预算名称
    private String isNew;//新增/结转(1新增)
    private String budgetYear;//预算/项目年份
    private String professionLine;//专业条线
    private String primaryType;//研发项目支出类型
    private String secondaryType;
    private String createUnit;//研发单位
    private String subjectNumber;
    private BigDecimal totalInvest;//项目总金额（元）
    private BigDecimal currentInvest;//本年预算总金额
    private BigDecimal laborCost;//其中：人工费用（元）
    private BigDecimal directInputCost;//其中：直接投入费用（元）
    private BigDecimal developmentCost;//其中：委托研发费用（元）
    private BigDecimal otherCost;//其中：其他费用（元）
    private BigDecimal uesdInvest;//往年已使用金额（元）
    private BigDecimal remainInvest;//剩余可用金额（元）
    private String remarks;//备注

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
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

    public String getProfessionLine() {
        return professionLine;
    }

    public void setProfessionLine(String professionLine) {
        this.professionLine = professionLine;
    }

    public String getPrimaryType() {
        return primaryType;
    }

    public void setPrimaryType(String primaryType) {
        this.primaryType = primaryType;
    }

    public String getSecondaryType() {
        return secondaryType;
    }

    public void setSecondaryType(String secondaryType) {
        this.secondaryType = secondaryType;
    }

    public String getCreateUnit() {
        return createUnit;
    }

    public void setCreateUnit(String createUnit) {
        this.createUnit = createUnit;
    }

    public String getSubjectNumber() {
        return subjectNumber;
    }

    public void setSubjectNumber(String subjectNumber) {
        this.subjectNumber = subjectNumber;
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

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
