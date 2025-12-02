package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model;
import javax.persistence.*;
import java.util.Date;
import java.io.Serializable;

/**
 * 评审专家流程评审专家记录表(ExpertReview)实体类
 *
 * @author makejava
 * @since 2025-10-27 20:07:36
 */

@Entity
@Table(name = "EXPERT_REVIEW")
public class ExpertReview implements Serializable {
    private static final long serialVersionUID = 898336372743001386L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 专家评审流程ID
     */     
    @Column(name = "PROCESS_ID")
    private Long processId;

    @Column(name = "PROJECT_PROCESS_ID")
    private Long projectProcessId;
    /**
     * 专家ID
     */     
    @Column(name = "EXPERT_ID")
    private String expertId;

    @Column(name = "MEETING_STATUS")
    private String meetingStatus;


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

    public String getExpertId() {
        return expertId;
    }

    public void setExpertId(String expertId) {
        this.expertId = expertId;
    }

    public String getMeetingStatus() {
        return meetingStatus;
    }

    public void setMeetingStatus(String meetingStatus) {
        this.meetingStatus = meetingStatus;
    }

    public Long getProjectProcessId() {
        return projectProcessId;
    }

    public void setProjectProcessId(Long projectProcessId) {
        this.projectProcessId = projectProcessId;
    }
}

