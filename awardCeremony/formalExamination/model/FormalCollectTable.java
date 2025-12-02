package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model;

import javax.persistence.*;
import java.util.Date;
import java.io.Serializable;

/**
 * 评奖形式审查审核汇总表(FormalCollectTable)实体类
 *
 * @author lsl
 * @since 2025-01-03 18:00:30
 */

@Entity
@Table(name = "FORMAL_COLLECT_TABLE")
public class FormalCollectTable implements Serializable {
    private static final long serialVersionUID = -15769243708243455L;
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
     * 父流程ID
     */     
    @Column(name = "P_PROCESS_ID")
    private Long pProcessId;
    /**
     * 专家账号
     */     
    @Column(name = "EXPERT_CODE")
    private String expertCode;
    /**
     * 奖项类别
     */     
    @Column(name = "AWARD_TYPE")
    private String awardType;
    /**
     * 工单编号
     */     
    @Column(name = "PROCESS_KEY")
    private String processKey;
    /**
     * 专家形式审查状态
     */     
    @Column(name = "EXPERT_AUDIT_STATUS")
    private String expertAuditStatus;
    /**
     * 奖项形式审查状态
     */     
    @Column(name = "AWARD_AUDIT_STATUS")
    private String awardAuditStatus;
    /**
     * 专家形审审核结果
     */     
    @Column(name = "EXPERT_AUDIT_RESULT")
    private String expertAuditResult;
    /**
     * 专家姓名
     */     
    @Column(name = "EXPERT_NAME")
    private String expertName;
    /**
     * 任务派发时间
     */     
    @Column(name = "CREATE_TIME")
    private Date createTime;
    /**
     * 专家形式审查说明
     */     
    @Column(name = "EXPERT_AUDIT_EXPLAIN")
    private String expertAuditExplain;
    /**
     * 评奖主流程id
     */     
    @Column(name = "AWARD_PROCESS_ID")
    private Long awardProcessId;
    /**
     * 流程名称
     */     
    @Column(name = "FLOW_NAME")
    private String flowName;
    /**
     * 评奖流程子流程流程id
     */     
    @Column(name = "AWARD_PROCESS_ID_SON")
    private Long awardProcessIdSon;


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

    public Long getpProcessId() {
        return pProcessId;
    }

    public void setpProcessId(Long pProcessId) {
        this.pProcessId = pProcessId;
    }

    public String getExpertCode() {
        return expertCode;
    }

    public void setExpertCode(String expertCode) {
        this.expertCode = expertCode;
    }

    public String getAwardType() {
        return awardType;
    }

    public void setAwardType(String awardType) {
        this.awardType = awardType;
    }

    public String getProcessKey() {
        return processKey;
    }

    public void setProcessKey(String processKey) {
        this.processKey = processKey;
    }

    public String getExpertAuditStatus() {
        return expertAuditStatus;
    }

    public void setExpertAuditStatus(String expertAuditStatus) {
        this.expertAuditStatus = expertAuditStatus;
    }

    public String getAwardAuditStatus() {
        return awardAuditStatus;
    }

    public void setAwardAuditStatus(String awardAuditStatus) {
        this.awardAuditStatus = awardAuditStatus;
    }

    public String getExpertAuditResult() {
        return expertAuditResult;
    }

    public void setExpertAuditResult(String expertAuditResult) {
        this.expertAuditResult = expertAuditResult;
    }

    public String getExpertName() {
        return expertName;
    }

    public void setExpertName(String expertName) {
        this.expertName = expertName;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getExpertAuditExplain() {
        return expertAuditExplain;
    }

    public void setExpertAuditExplain(String expertAuditExplain) {
        this.expertAuditExplain = expertAuditExplain;
    }

    public Long getAwardProcessId() {
        return awardProcessId;
    }

    public void setAwardProcessId(Long awardProcessId) {
        this.awardProcessId = awardProcessId;
    }

    public String getFlowName() {
        return flowName;
    }

    public void setFlowName(String flowName) {
        this.flowName = flowName;
    }

    public Long getAwardProcessIdSon() {
        return awardProcessIdSon;
    }

    public void setAwardProcessIdSon(Long awardProcessIdSon) {
        this.awardProcessIdSon = awardProcessIdSon;
    }
}

