package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * 本单位上年省部级课题清单(ProvinceTaskList)实体类
 *
 * @author makejava
 * @since 2024-11-19 09:21:00
 */

@Entity
@Table(name = "PROVINCE_TASK_LIST")
public class ProvinceTaskList implements Serializable {
    private static final long serialVersionUID = 925232908753804750L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 流程id
     */     
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
     * 课题名称
     */     
    @Column(name = "TASK_NAME")
    private String taskName;
    /**
     * 课题类型
     */     
    @Column(name = "TASK_TYPE")
    private String taskType;
    /**
     * 课题发布单位
     */     
    @Column(name = "TASK_DEPT")
    private String taskDept;

    /**
     * 立项时间
     */
    @Column(name = "CREATE_TIME")
    private Date createTime;


    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public Long getProcessId() {
        return processId;
    }

    public void setProcessId(Long processId) {
        this.processId = processId;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public String getTaskDept() {
        return taskDept;
    }

    public void setTaskDept(String taskDept) {
        this.taskDept = taskDept;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}

