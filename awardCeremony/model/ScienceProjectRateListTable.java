package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @author lizhancheng
 * @date 2024 11 19 下午 04:07
 */
@Entity
@Table(name = "SCIENCE_PROJECT_RATE")
public class ScienceProjectRateListTable implements Serializable {

    private Long id;
    private Long processId;  //流程ID
    private String applicationUnit;  //组织
    private String title;    //应用成果名称
    private String fileLinKId;  //文件关联id
    private String applicationUnitText;  //应用单位
    private String type ; //zb  省分  地市
    private String applicationSituation;   //应用情况
    private Date creatTime;  //创建时间




    @Column(name = "TYPE_")
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }




    @Column(name = "FILELINK_ID")
    public String getFileLinKId() {
        return fileLinKId;
    }

    public void setFileLinKId(String fileLinKId) {
        this.fileLinKId = fileLinKId;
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


    @Override
    public String toString() {
        return "ScienceProjectRateListTable{" +
                "id=" + id +
                ", processId=" + processId +
                ", applicationUnit='" + applicationUnit + '\'' +
                ", title='" + title + '\'' +
                ", fileLinKId='" + fileLinKId + '\'' +
                ", applicationUnitText='" + applicationUnitText + '\'' +
                ", applicationSituation='" + applicationSituation + '\'' +
                ", creatTime=" + creatTime +
                ", type='" + type + '\'' +
                '}';
    }
}
