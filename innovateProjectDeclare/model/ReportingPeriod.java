package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model;

import javax.persistence.*;
import java.util.Date;
import java.io.Serializable;

/**
 * 项目申报周期管理(ReportingPeriod)实体类
 *
 * @author makejava
 * @since 2025-10-22 14:28:06
 */

@Entity
@Table(name = "REPORTING_PERIOD")
public class ReportingPeriod implements Serializable {
    private static final long serialVersionUID = -63523592642945980L;
    @Id

    @Column(name = "ID_")
    /**
     * 主键id
     */
    private Long id_;
    /**
     * 项目申报周期标题
     */     
    @Column(name = "PROJECT_TITLE")
    private String projectTitle;
    /**
     * 申报开始时间
     */     
    @Column(name = "DECLARE_START_TIME")
    private Date declareStartTime;
    /**
     * 申报结束时间
     */     
    @Column(name = "DECLARE_END_TIME")
    private Date declareEndTime;
    /**
     * 周期类型
     */     
    @Column(name = "PROJECT_CYCLE")
    private String projectCycle;
    /**
     * 备注
     */     
    @Column(name = "REMARK_")
    private String remark_;
    /**
     * 状态
     */     
    @Column(name = "STATUS_")
    private String status_;


    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public Date getDeclareStartTime() {
        return declareStartTime;
    }

    public void setDeclareStartTime(Date declareStartTime) {
        this.declareStartTime = declareStartTime;
    }

    public Date getDeclareEndTime() {
        return declareEndTime;
    }

    public void setDeclareEndTime(Date declareEndTime) {
        this.declareEndTime = declareEndTime;
    }

    public String getProjectCycle() {
        return projectCycle;
    }

    public void setProjectCycle(String projectCycle) {
        this.projectCycle = projectCycle;
    }

    public String getRemark_() {
        return remark_;
    }

    public void setRemark_(String remark_) {
        this.remark_ = remark_;
    }

    public String getStatus_() {
        return status_;
    }

    public void setStatus_(String status_) {
        this.status_ = status_;
    }

}

