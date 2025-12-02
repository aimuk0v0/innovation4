package com.ultra.uflow.extend.innovatev4.awardCeremony.model;


import com.ultra.uflow.extend.innovatev4.importExcel.annotation.SelectValueCheck;

import javax.persistence.*;
import java.io.Serializable;

/**
 * @author lizhancheng
 * @date 2024 11 18 上午 10:42
 */
@Entity
@Table(name = "PROMOTION_STATUS_ACHIEVEMENTS")
public class PromotionStatusTechnologicalAchievementsTable implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;

    /**
     * 流程ID
     */
    @Column(name = "PROCESS_INFO_")
    private Long processInfo_;
    /**
     * 年份
     */
    @Column(name = "YEAR")
    private String year;
    /**
     * 研发单位
     */
    @Column(name = "RD_UNIT")
    private String rdUnit;
    /**
     * 研发项目名称
     */
    @Column(name = "RD_PROJECT_NAME")
    private String rdProjectName;
    /**
     * 成果大类
     */
    @Column(name = "ACHIEVEMENT_CATEGORY")
    private String achievementCategory;
    /**
     * 成果小类
     */
    @Column(name = "ACHIEVEMENT_SUBCATEGORY")
    private String achievementSubcategory;
    /**
     * 成果名称
     */
    @Column(name = "ACHIEVEMENT_NAME")
    private String achievementName;
    /**
     * 研发项目领域
     */
    @Column(name = "RD_PROJECT_DOMAIN")
    private String rdProjectDomain;
    /**
     * 成果简介
     */
    @Column(name = "ACHIEVEMENT_INTRODUCTION")
    private String achievementIntroduction;
    /**
     * 联系人
     */
    @Column(name = "CONTACT")
    private String contact;
    /**
     * 推广状态
     */
    @Column(name = "PROMOTION_STATUS")
    private String promotionStatus;



    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public Long getProcessInfo_() {
        return processInfo_;
    }

    public void setProcessInfo_(Long processInfo_) {
        this.processInfo_ = processInfo_;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public String getRdUnit() {
        return rdUnit;
    }

    public void setRdUnit(String rdUnit) {
        this.rdUnit = rdUnit;
    }

    public String getRdProjectName() {
        return rdProjectName;
    }

    public void setRdProjectName(String rdProjectName) {
        this.rdProjectName = rdProjectName;
    }

    public String getAchievementCategory() {
        return achievementCategory;
    }
    @SelectValueCheck(selectValue = AccountPermissionsConstant.ACHIEVEBIG)
    public void setAchievementCategory(String achievementCategory) {
        this.achievementCategory = achievementCategory;
    }

    public String getAchievementSubcategory() {
        return achievementSubcategory;
    }
    @SelectValueCheck(selectValue = AccountPermissionsConstant.ACHIEVESMALL)
    public void setAchievementSubcategory(String achievementSubcategory) {
        this.achievementSubcategory = achievementSubcategory;
    }

    public String getAchievementName() {
        return achievementName;
    }

    public void setAchievementName(String achievementName) {
        this.achievementName = achievementName;
    }

    public String getRdProjectDomain() {
        return rdProjectDomain;
    }

    public void setRdProjectDomain(String rdProjectDomain) {
        this.rdProjectDomain = rdProjectDomain;
    }

    public String getAchievementIntroduction() {
        return achievementIntroduction;
    }

    public void setAchievementIntroduction(String achievementIntroduction) {
        this.achievementIntroduction = achievementIntroduction;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getPromotionStatus() {
        return promotionStatus;
    }
    @SelectValueCheck(selectValue = AccountPermissionsConstant.PUTSTATUS)
    public void setPromotionStatus(String promotionStatus) {
        this.promotionStatus = promotionStatus;
    }


}
