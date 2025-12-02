package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * 评奖初评专家存储数据(AwardScoringExperts)实体类
 *
 * @author lsl
 * @since 2025-03-31 09:21:13
 */

@Entity
@Table(name = "AWARD_SCORING_EXPERTS")
public class AwardScoringExperts implements Serializable {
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
    /**
     * 专家id
     */
    @Column(name = "EXPERT_ID")
    private Long expertId;
    /**
     * 创建时间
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


    public Long getExpertId() {
        return expertId;
    }

    public void setExpertId(Long expertId) {
        this.expertId = expertId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}

