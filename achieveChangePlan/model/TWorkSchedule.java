package com.ultra.uflow.extend.innovatev4.achieveChangePlan.model;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

/**
 * 时间安排表：存储工作/活动的时间规划及内容描述(TWorkSchedule)时间安排表：存储工作/活动的时间规划及内容描述
 *
 * @author lsl
 * @since 2025-12-01 15:06:42
 */
@Entity
@Table(name = "T_WORK_SCHEDULE")
public class TWorkSchedule implements Serializable {
    private static final long serialVersionUID = 731581262618464196L;
    /**
    * 主键ID
    */
    @Id
    @Column(name = "ID_")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id_;
    /**
    * 开始时间（格式：YYYY-MM-DD HH24:MI:SS）
    */    
    @Column(name = "START_TIME")
    private Date startTime;
    /**
    * 结束时间（格式：YYYY-MM-DD HH24:MI:SS）
    */    
    @Column(name = "END_TIME")
    private Date endTime;
    /**
    * 具体工作/活动内容描述
    */    
    @Column(name = "WORK_CONTENT")
    private String workContent;
    /**
    * 成果产品信息表主键ID
    */    
    @Column(name = "INNOVATIVE_PRODUCT_ID")
    private Long innovativeProductId;


    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public String getWorkContent() {
        return workContent;
    }

    public void setWorkContent(String workContent) {
        this.workContent = workContent;
    }

    public Long getInnovativeProductId() {
        return innovativeProductId;
    }

    public void setInnovativeProductId(Long innovativeProductId) {
        this.innovativeProductId = innovativeProductId;
    }

}