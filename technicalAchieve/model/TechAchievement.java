package com.ultra.uflow.extend.innovatev4.technicalAchieve.model;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
/**
 * 科技成果清单(TechAchievement)实体类
 *
 * @author lsl
 * @since 2024-04-16 10:26:16
 */

@Entity
@Table(name = "TECH_ACHIEVEMENT")
public class TechAchievement implements Serializable {
    private static final long serialVersionUID = -25600264904762791L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id;
    /**
     * 年份
     */     
    @Column(name = "YEAR_")
    private Long year;
    /**
     * 研发单位
     */     
    @Column(name = "RES_DEVE_UNIT")
    private String resDeveUnit;
    /**
     * 研发项目名称
     */     
    @Column(name = "RES_DEVE_PROJECT_NAME")
    private String resDeveProjectName;
    /**
     * 成果大类
     */     
    @Column(name = "ACHI_BROAD_HEADING")
    private String achiBroadHeading;
    /**
     * 成果小类
     */     
    @Column(name = "ACHI_SUB_HEADING")
    private String achiSubHeading;
    /**
     * 成果名称
     */     
    @Column(name = "ACHI_NAME")
    private String achiName;
    /**
     * 研发项目领域
     */     
    @Column(name = "RES_DEVE_PROJECT_FEILD")
    private String resDeveProjectFeild;
    /**
     * 成果简介
     */     
    @Column(name = "RES_SYNOPSIS")
    private String resSynopsis;
    /**
     * 创建时间
     */     
    @Column(name = "CREATE_TIME")
    private Date createTime;
    /**
     * 预留字段2
     */     
    @Column(name = "FIELD2")
    private String field2;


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

    public String getField2() {
        return field2;
    }

    public void setField2(String field2) {
        this.field2 = field2;
    }

}

