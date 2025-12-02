package com.ultra.uflow.extend.innovatev4.achieveChangePlan.model;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * (InnovativeProductInfo)
 *
 * @author lsl
 * @since 2025-12-01 14:56:03
 */
@Entity
@Table(name = "INNOVATIVE_PRODUCT_INFO")
public class InnovativeProductInfo implements Serializable {
    private static final long serialVersionUID = 110148381637896032L;
    /**
    * 主键ID
    */
    @Id
    @Column(name = "ID_")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id_;
    /**
    * 创新产品编码
    */    
    @Column(name = "INNOVATIVE_PRODUCT_CODE")
    private String innovativeProductCode;
    /**
    * 推广状态
    */    
    @Column(name = "PROMOTION_STATUS")
    private String promotionStatus;
    /**
    * 四库分类
    */    
    @Column(name = "FOUR_CATEGORY_CLASSIFICATION")
    private String fourCategoryClassification;
    /**
    * 市场成熟度
    */    
    @Column(name = "MARKET_MATURITY")
    private String marketMaturity;
    /**
    * 成果转化牵头单位
    */    
    @Column(name = "LEADING_UNIT")
    private String leadingUnit;
    /**
    * 科技创新接口人账号
    */    
    @Column(name = "TECH_CONTACT_ACCOUNT")
    private String techContactAccount;
    /**
    * 科技创新接口人姓名
    */    
    @Column(name = "TECH_CONTACT_NAME")
    private String techContactName;
    /**
    * 暂具备推广条件（大类）
    */    
    @Column(name = "HAS_PROMOTION_CONDITION")
    private String hasPromotionCondition;
    /**
    * 暂不具备推广条件（小类）
    */    
    @Column(name = "NO_PROMOTION_CONDITION")
    private String noPromotionCondition;
    /**
    * 具体原因
    */    
    @Column(name = "SPECIFIC_REASON")
    private String specificReason;
    /**
    * 协同推广方式
    */    
    @Column(name = "COLLABORATIVE_PROMOTION_WAY")
    private String collaborativePromotionWay;
    /**
    * 推广等级
    */    
    @Column(name = "PROMOTION_LEVEL")
    private String promotionLevel;
    /**
    * 科技成果转化效益主要产生场景
    */    
    @Column(name = "BENEFIT_GENERATION_SCENE")
    private String benefitGenerationScene;
    /**
    * 科技成果转化效益产生类型
    */    
    @Column(name = "BENEFIT_GENERATION_TYPE")
    private String benefitGenerationType;
    /**
    * 转化效益计算公式
    */    
    @Column(name = "BENEFIT_CALCULATION_FORMULA")
    private String benefitCalculationFormula;
    /**
    * 总部业务归口部门ID
    */    
    @Column(name = "HEADQUARTERS_DEPT_ID")
    private Long headquartersDeptId;
    /**
    * 总部业务归口部门
    */    
    @Column(name = "HEADQUARTERS_DEPT_NAME")
    private String headquartersDeptName;
    /**
    * 转化方案概述
    */    
    @Column(name = "TRANSFORMATION_PLAN_OVERVIEW")
    private String transformationPlanOverview;
    /**
    * 是否涉及技术成熟度提升目标
    */    
    @Column(name = "INVOLVE_TECH_MATURITY_GOAL")
    private String involveTechMaturityGoal;
    /**
    * 是否涉及市场成熟度提升目标
    */    
    @Column(name = "INVOLVE_MARKET_MATURITY_GOAL")
    private String involveMarketMaturityGoal;
    /**
    * 省级区域推广数量目标
    */    
    @Column(name = "PROVINCIAL_PROMOTION_TARGET")
    private Long provincialPromotionTarget;
    /**
    * 地市级区域推广数量目标
    */    
    @Column(name = "MUNICIPAL_PROMOTION_TARGET")
    private Long municipalPromotionTarget;
    /**
    * 推广规模统计维度
    */    
    @Column(name = "PROMOTION_SCALE_DIMENSION")
    private String promotionScaleDimension;
    /**
    * 推广规模计量单位
    */    
    @Column(name = "PROMOTION_SCALE_UNIT")
    private String promotionScaleUnit;
    /**
    * 推广规模目标
    */    
    @Column(name = "PROMOTION_SCALE_TARGET")
    private String promotionScaleTarget;
    /**
    * 推广效益目标（万元）
    */    
    @Column(name = "PROMOTION_BENEFIT_TARGET")
    private BigDecimal promotionBenefitTarget;
    /**
    * 转化措施
    */    
    @Column(name = "TRANSFORMATION_MEASURES")
    private String transformationMeasures;
    /**
    * 成果主键ID
    */
    @Column(name = "ACHIEVE_ID")
    private String achieveId;


    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public String getInnovativeProductCode() {
        return innovativeProductCode;
    }

    public void setInnovativeProductCode(String innovativeProductCode) {
        this.innovativeProductCode = innovativeProductCode;
    }

    public String getPromotionStatus() {
        return promotionStatus;
    }

    public void setPromotionStatus(String promotionStatus) {
        this.promotionStatus = promotionStatus;
    }

    public String getFourCategoryClassification() {
        return fourCategoryClassification;
    }

    public void setFourCategoryClassification(String fourCategoryClassification) {
        this.fourCategoryClassification = fourCategoryClassification;
    }

    public String getMarketMaturity() {
        return marketMaturity;
    }

    public void setMarketMaturity(String marketMaturity) {
        this.marketMaturity = marketMaturity;
    }

    public String getLeadingUnit() {
        return leadingUnit;
    }

    public void setLeadingUnit(String leadingUnit) {
        this.leadingUnit = leadingUnit;
    }

    public String getTechContactAccount() {
        return techContactAccount;
    }

    public void setTechContactAccount(String techContactAccount) {
        this.techContactAccount = techContactAccount;
    }

    public String getTechContactName() {
        return techContactName;
    }

    public void setTechContactName(String techContactName) {
        this.techContactName = techContactName;
    }

    public String getHasPromotionCondition() {
        return hasPromotionCondition;
    }

    public void setHasPromotionCondition(String hasPromotionCondition) {
        this.hasPromotionCondition = hasPromotionCondition;
    }

    public String getNoPromotionCondition() {
        return noPromotionCondition;
    }

    public void setNoPromotionCondition(String noPromotionCondition) {
        this.noPromotionCondition = noPromotionCondition;
    }

    public String getSpecificReason() {
        return specificReason;
    }

    public void setSpecificReason(String specificReason) {
        this.specificReason = specificReason;
    }

    public String getCollaborativePromotionWay() {
        return collaborativePromotionWay;
    }

    public void setCollaborativePromotionWay(String collaborativePromotionWay) {
        this.collaborativePromotionWay = collaborativePromotionWay;
    }

    public String getPromotionLevel() {
        return promotionLevel;
    }

    public void setPromotionLevel(String promotionLevel) {
        this.promotionLevel = promotionLevel;
    }

    public String getBenefitGenerationScene() {
        return benefitGenerationScene;
    }

    public void setBenefitGenerationScene(String benefitGenerationScene) {
        this.benefitGenerationScene = benefitGenerationScene;
    }

    public String getBenefitGenerationType() {
        return benefitGenerationType;
    }

    public void setBenefitGenerationType(String benefitGenerationType) {
        this.benefitGenerationType = benefitGenerationType;
    }

    public String getBenefitCalculationFormula() {
        return benefitCalculationFormula;
    }

    public void setBenefitCalculationFormula(String benefitCalculationFormula) {
        this.benefitCalculationFormula = benefitCalculationFormula;
    }

    public Long getHeadquartersDeptId() {
        return headquartersDeptId;
    }

    public void setHeadquartersDeptId(Long headquartersDeptId) {
        this.headquartersDeptId = headquartersDeptId;
    }

    public String getHeadquartersDeptName() {
        return headquartersDeptName;
    }

    public void setHeadquartersDeptName(String headquartersDeptName) {
        this.headquartersDeptName = headquartersDeptName;
    }

    public String getTransformationPlanOverview() {
        return transformationPlanOverview;
    }

    public void setTransformationPlanOverview(String transformationPlanOverview) {
        this.transformationPlanOverview = transformationPlanOverview;
    }

    public String getInvolveTechMaturityGoal() {
        return involveTechMaturityGoal;
    }

    public void setInvolveTechMaturityGoal(String involveTechMaturityGoal) {
        this.involveTechMaturityGoal = involveTechMaturityGoal;
    }

    public String getInvolveMarketMaturityGoal() {
        return involveMarketMaturityGoal;
    }

    public void setInvolveMarketMaturityGoal(String involveMarketMaturityGoal) {
        this.involveMarketMaturityGoal = involveMarketMaturityGoal;
    }

    public Long getProvincialPromotionTarget() {
        return provincialPromotionTarget;
    }

    public void setProvincialPromotionTarget(Long provincialPromotionTarget) {
        this.provincialPromotionTarget = provincialPromotionTarget;
    }

    public Long getMunicipalPromotionTarget() {
        return municipalPromotionTarget;
    }

    public void setMunicipalPromotionTarget(Long municipalPromotionTarget) {
        this.municipalPromotionTarget = municipalPromotionTarget;
    }

    public String getPromotionScaleDimension() {
        return promotionScaleDimension;
    }

    public void setPromotionScaleDimension(String promotionScaleDimension) {
        this.promotionScaleDimension = promotionScaleDimension;
    }

    public String getPromotionScaleUnit() {
        return promotionScaleUnit;
    }

    public void setPromotionScaleUnit(String promotionScaleUnit) {
        this.promotionScaleUnit = promotionScaleUnit;
    }

    public String getPromotionScaleTarget() {
        return promotionScaleTarget;
    }

    public void setPromotionScaleTarget(String promotionScaleTarget) {
        this.promotionScaleTarget = promotionScaleTarget;
    }

    public BigDecimal getPromotionBenefitTarget() {
        return promotionBenefitTarget;
    }

    public void setPromotionBenefitTarget(BigDecimal promotionBenefitTarget) {
        this.promotionBenefitTarget = promotionBenefitTarget;
    }

    public String getTransformationMeasures() {
        return transformationMeasures;
    }

    public void setTransformationMeasures(String transformationMeasures) {
        this.transformationMeasures = transformationMeasures;
    }

    public String getAchieveId() {
        return achieveId;
    }

    public void setAchieveId(String achieveId) {
        this.achieveId = achieveId;
    }
}