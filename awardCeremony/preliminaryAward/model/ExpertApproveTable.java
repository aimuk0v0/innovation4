package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * 评奖初评流程创建表(ExpertReviewCollect)实体类
 *
 * @author lsl
 * @since 2025-03-31 09:21:13
 */

@Entity
@Table(name = "EXPERT_APPROVAL_TABLE")
public class ExpertApproveTable implements Serializable {
    private static final long serialVersionUID = -88482364012416819L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 流程ID
     */     
    @Column(name = "PROCESS_ID")
    private Long processId;

    @Column(name = "P_PROCESS_ID")
    private Long PProcessId;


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


    public Long getPProcessId() {
        return PProcessId;
    }

    public void setPProcessId(Long PProcessId) {
        this.PProcessId = PProcessId;
    }
}

