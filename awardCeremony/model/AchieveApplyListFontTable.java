package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @author lizhancheng
 * @date 2024 11 19 下午 04:07
 */
@Entity
@Table(name = "ACHIEVE_APPLY_LIST")
public class AchieveApplyListFontTable implements Serializable {

    private Long id;



    private Long processId;  //流程ID
    private String applicationUnit;  //组织
    private String title;
    private String applicationUnitText;  //应用单位
    private String applicationSituation;   //应用情况
    private Date creatTime;  //创建时间

    @Override
    public String toString() {
        return "AchieveApplyListFontTable{" +
                "id=" + id +
                ", processId=" + processId +
                ", applicationUnit='" + applicationUnit + '\'' +
                ", title='" + title + '\'' +
                ", applicationUnitText='" + applicationUnitText + '\'' +
                ", applicationSituation='" + applicationSituation + '\'' +
                ", creatTime=" + creatTime +
                '}';
    }


    @Id
    @Column(name = "ID_")
    @GeneratedValue(strategy = GenerationType.AUTO)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    @Column(name = "PROCESS_ID")
    public Long getProcessId() {
        return processId;
    }

    public void setProcessId(Long processId) {
        this.processId = processId;
    }
    @Column(name = "APPLICATION_UNIT")
    public String getApplicationUnit() {
        return applicationUnit;
    }

    public void setApplicationUnit(String applicationUnit) {
        this.applicationUnit = applicationUnit;
    }
    @Column(name = "TITLE")
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
    @Column(name = "APPLICATION_UNIT_TEXT")
    public String getApplicationUnitText() {
        return applicationUnitText;
    }

    public void setApplicationUnitText(String applicationUnitText) {
        this.applicationUnitText = applicationUnitText;
    }
    @Column(name = "APPLICATION_SITUATION")
    public String getApplicationSituation() {
        return applicationSituation;
    }

    public void setApplicationSituation(String applicationSituation) {
        this.applicationSituation = applicationSituation;
    }
    @Column(name = "CREAT_TIME")
    public Date getCreatTime() {
        return creatTime;
    }

    public void setCreatTime(Date creatTime) {
        this.creatTime = creatTime;
    }



}
