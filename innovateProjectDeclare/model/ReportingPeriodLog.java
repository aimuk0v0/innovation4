package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model;

import javax.persistence.*;
import java.util.Date;
import java.io.Serializable;

/**
 * 申报周期日志(ReportingPeriodLog)实体类
 *
 * @author makejava
 * @since 2025-10-23 16:46:34
 */

@Entity
@Table(name = "REPORTING_PERIOD_LOG")
public class ReportingPeriodLog implements Serializable {
    private static final long serialVersionUID = -96571657793831053L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 创建时间
     */     
    @Column(name = "CREATE_TIME_")
    private Date createTime;
    /**
     * 创建人
     */     
    @Column(name = "CREATOR_")
    private String creator_;
    /**
     * 信息
     */     
    @Column(name = "MESSAGE_")
    private String message_;

    @Column(name = "PROCESS_ID")
    private Long processId;



    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getCreator_() {
        return creator_;
    }

    public void setCreator_(String creator_) {
        this.creator_ = creator_;
    }

    public String getMessage_() {
        return message_;
    }

    public void setMessage_(String message_) {
        this.message_ = message_;
    }

    public Long getProcessId() {
        return processId;
    }

    public void setProcessId(Long processId) {
        this.processId = processId;
    }
}

