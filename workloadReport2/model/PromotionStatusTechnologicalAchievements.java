package com.ultra.uflow.extend.innovatev4.workloadReport2.model;

import com.ultra.uflow.extend.innovatev4.importExcel.annotation.Excel;

/**
 * @author lizhancheng
 * @date 2024 11 18 上午 09:17
 */
public class PromotionStatusTechnologicalAchievements {



    @Excel(columnName = "序号",columnIndex = 0)
    private String serialNumber;

    @Excel(columnName = "年份",columnIndex = 1)
    private String year;

    @Excel(columnName = "研发单位",columnIndex = 2)
    private String rdUnit;

    @Excel(columnName = "研发项目名称",columnIndex = 3)
    private String rdProjectName;

    @Excel(columnName = "成果大类",columnIndex = 4)
    private String achievementCategory;

    @Excel(columnName = "成果小类",columnIndex = 5)
    private String achievementSubcategory;

    @Excel(columnName = "成果名称",columnIndex = 6)
    private String achievementName;

    @Excel(columnName = "研发项目领域",columnIndex = 7)
    private String rdProjectDomain;

    @Excel(columnName = "成果简介",columnIndex = 8)
    private String achievementIntroduction;

    @Excel(columnName = "联系人",columnIndex = 9)
    private String contact;

    @Excel(columnName = "推广状态",columnIndex = 10)
    private String promotionStatus;
    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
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

    public void setAchievementCategory(String achievementCategory) {
        this.achievementCategory = achievementCategory;
    }

    public String getAchievementSubcategory() {
        return achievementSubcategory;
    }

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

    public void setPromotionStatus(String promotionStatus) {
        this.promotionStatus = promotionStatus;
    }



}
