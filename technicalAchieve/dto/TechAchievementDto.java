package com.ultra.uflow.extend.innovatev4.technicalAchieve.dto;

import com.ultra.uflow.extend.innovatev4.technicalAchieve.model.TechAchievementChild;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 科技成果清单(TechAchievement)实体类
 *
 * @author lsl
 * @since 2024-04-16 10:26:16
 */


public class TechAchievementDto implements Serializable {
    private static final long serialVersionUID = -25600264904762791L;
    /**
     * 主键ID
     */
    private Long id;
    /**
     * 年份
     */
    private Long year;
    /**
     * 研发单位
     */
    private String resDeveUnit;
    /**
     * 研发项目名称
     */
    private String resDeveProjectName;
    /**
     * 成果大类
     */
    private String achiBroadHeading;
    /**
     * 成果小类
     */
    private String achiSubHeading;
    /**
     * 成果名称
     */
    private String achiName;
    /**
     * 研发项目领域
     */
    private String resDeveProjectFeild;
    /**
     * 成果简介
     */
    private String resSynopsis;
    /**
     * 创建时间
     */
    private Date createTime;

    private List<TechAchievementChild> child;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getYear() {
        return year;
    }

    public void setYear(Long year) {
        this.year = year;
    }

    public String getResDeveUnit() {
        return resDeveUnit;
    }

    public void setResDeveUnit(String resDeveUnit) {
        this.resDeveUnit = resDeveUnit;
    }

    public String getResDeveProjectName() {
        return resDeveProjectName;
    }

    public void setResDeveProjectName(String resDeveProjectName) {
        this.resDeveProjectName = resDeveProjectName;
    }

    public String getAchiBroadHeading() {
        return achiBroadHeading;
    }

    public void setAchiBroadHeading(String achiBroadHeading) {
        this.achiBroadHeading = achiBroadHeading;
    }

    public String getAchiSubHeading() {
        return achiSubHeading;
    }

    public void setAchiSubHeading(String achiSubHeading) {
        this.achiSubHeading = achiSubHeading;
    }

    public String getAchiName() {
        return achiName;
    }

    public void setAchiName(String achiName) {
        this.achiName = achiName;
    }

    public String getResDeveProjectFeild() {
        return resDeveProjectFeild;
    }

    public void setResDeveProjectFeild(String resDeveProjectFeild) {
        this.resDeveProjectFeild = resDeveProjectFeild;
    }

    public String getResSynopsis() {
        return resSynopsis;
    }

    public void setResSynopsis(String resSynopsis) {
        this.resSynopsis = resSynopsis;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public List<TechAchievementChild> getChild() {
        return child;
    }

    public void setChild(List<TechAchievementChild> child) {
        this.child = child;
    }
}

