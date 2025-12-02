package com.ultra.uflow.extend.innovatev4.innovateproject.model;

import java.math.BigDecimal;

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
public class SendPmsRequestParamNew {

    private String sysFlg="CHNTZCP";//系统标识
    private String actionType;//操作类型
    private String requestId;//需求编号
    private String isNew;//新增/结转(1新增)
    private String budgetCode;//编码
    private String budgetName;//预算名称
    private String budgetYear;//预算/项目年份
    private String professionLine;//专业条线
    private String primaryType;//研发项目支出类型
    private String busiType="06";//业务专业
    private String orderType="Y";//项目类型
    private String builtType="01";//建设方式
    private String researchType;//研发形式
    private String createUnit;//研发单位
    private String subjectNumber;//创新平台研发项目编号

    private BigDecimal totalInvest;//项目总金额（元）

    private BigDecimal laborCost;//其中：人工费用（元）
    private BigDecimal directInputCost;//其中：直接投入费用（元）
    private BigDecimal developmentCost;//其中：委托研发费用（元）
    private BigDecimal otherCost;//其中：其他费用（元）
    private String constructionContent;//主要内容
    private String remarks;//备注

    private BigDecimal directInputCostK;//其中：直接投入费用-资本性（元）
    private BigDecimal directInputCostC;//其中：直接投入费用-成本性（元）
    private BigDecimal developmentCostK;//其中：委托研发费用-资本性（元）
    private BigDecimal developmentCostC;//其中：委托研发费用-成本性（元）

    private String secondaryType="15";//预算类型（小类）

    private BigDecimal currentInvest;//本年预算金额（元）
    private BigDecimal uesdInvest;//往年已使用金额（元）
    private BigDecimal remainInvest;//剩余可用金额（元）

    private String siteId;//站址编码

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



    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getSysFlg() {
        return sysFlg;
    }

    public void setSysFlg(String sysFlg) {
        this.sysFlg = sysFlg;
    }

    public String getBusiType() {
        return busiType;
    }

    public void setBusiType(String busiType) {
        this.busiType = busiType;
    }

    public String getOrderType() {
        return orderType;
    }

    public void setOrderType(String orderType) {
        this.orderType = orderType;
    }

    public String getBuiltType() {
        return builtType;
    }

    public void setBuiltType(String builtType) {
        this.builtType = builtType;
    }

    public String getConstructionContent() {
        return constructionContent;
    }

    public void setConstructionContent(String constructionContent) {
        this.constructionContent = constructionContent;
    }

    public String getResearchType() {
        return researchType;
    }

    public void setResearchType(String researchType) {
        this.researchType = researchType;
    }

    public BigDecimal getDirectInputCostK() {
        return directInputCostK;
    }

    public void setDirectInputCostK(BigDecimal directInputCostK) {
        this.directInputCostK = directInputCostK;
    }

    public BigDecimal getDirectInputCostC() {
        return directInputCostC;
    }

    public void setDirectInputCostC(BigDecimal directInputCostC) {
        this.directInputCostC = directInputCostC;
    }

    public BigDecimal getDevelopmentCostK() {
        return developmentCostK;
    }

    public void setDevelopmentCostK(BigDecimal developmentCostK) {
        this.developmentCostK = developmentCostK;
    }

    public BigDecimal getDevelopmentCostC() {
        return developmentCostC;
    }

    public void setDevelopmentCostC(BigDecimal developmentCostC) {
        this.developmentCostC = developmentCostC;
    }

    public String getSecondaryType() {
        return secondaryType;
    }

    public void setSecondaryType(String secondaryType) {
        this.secondaryType = secondaryType;
    }

    public BigDecimal getCurrentInvest() {
        return currentInvest;
    }

    public void setCurrentInvest(BigDecimal currentInvest) {
        this.currentInvest = currentInvest;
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

    public String getSiteId() {
        return siteId;
    }

    public void setSiteId(String siteId) {
        this.siteId = siteId;
    }
}
