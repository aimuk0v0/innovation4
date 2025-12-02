package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model;

import javax.persistence.*;
import java.util.Date;
import java.io.Serializable;

/**
 * 评审项目记录表(ExpertReviewProject)实体类
 *
 * @author makejava
 * @since 2025-10-27 20:07:36
 */

@Entity
@Table(name = "EXPERT_REVIEW_PROJECT")
public class ExpertReviewProject implements Serializable {
    private static final long serialVersionUID = -54487216435768953L;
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
    /**
     * 项目评审流程ID
     */     
    @Column(name = "PROJECT_PROCESS_ID")
    private Long projectProcessId;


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

    public Long getProjectProcessId() {
        return projectProcessId;
    }

    public void setProjectProcessId(Long projectProcessId) {
        this.projectProcessId = projectProcessId;
    }

}

