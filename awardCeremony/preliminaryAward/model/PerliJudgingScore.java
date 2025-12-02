package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model;

import java.util.Date;
import javax.persistence.*;
import java.io.Serializable;

/**
 * 评奖初评评审打分(PerliJudgingScore)实体类
 *
 * @author lsl
 * @since 2025-04-02 15:28:29
 */

@Entity
@Table(name = "PERLI_JUDGING_SCORE")
public class PerliJudgingScore implements Serializable {
    private static final long serialVersionUID = 207747380750777300L;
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
     * 排序
     */     
    @Column(name = "ORDER_NUMBER")
    private Long orderNumber;
    /**
     * 创建时间
     */     
    @Column(name = "CREATE_TIME")
    private Date createTime;
    /**
     * 评价维度
     */     
    @Column(name = "EVAL_DIMENSION")
    private String evalDimension;
    /**
     * 评价指标
     */     
    @Column(name = "EVAL_INDEX")
    private String evalIndex;
    /**
     * 指标权重
     */     
    @Column(name = "EVAL_WEIGHT")
    private String evalWeight;
    /**
     * 指标说明及评分标准
     */     
    @Column(name = "EVAL_EXPLAIN")
    private String evalExplain;
    /**
     * 指标认定
     */     
    @Column(name = "EXPERT_AFFIRM")
    private String expertAffirm;
    /**
     * 得分
     */     
    @Column(name = "SCORE_")
    private String score;
    /**
     * 表格标题
     */     
    @Column(name = "TITLE_")
    private String title;
    /**
     * 字段类型
     */     
    @Column(name = "TYPE_")
    private String type;

    /**
     * 指标认定数据组集合
     */
    @Column(name = "EXPERT_AFFIRM_LIST")
    private String expertAffirmList;

    @Column(name = "expert_Affirm_Type")
    private String expertAffirmType;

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

    public Long getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(Long orderNumber) {
        this.orderNumber = orderNumber;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getEvalDimension() {
        return evalDimension;
    }

    public void setEvalDimension(String evalDimension) {
        this.evalDimension = evalDimension;
    }

    public String getEvalIndex() {
        return evalIndex;
    }

    public void setEvalIndex(String evalIndex) {
        this.evalIndex = evalIndex;
    }

    public String getEvalWeight() {
        return evalWeight;
    }

    public void setEvalWeight(String evalWeight) {
        this.evalWeight = evalWeight;
    }

    public String getEvalExplain() {
        return evalExplain;
    }

    public void setEvalExplain(String evalExplain) {
        this.evalExplain = evalExplain;
    }

    public String getExpertAffirm() {
        return expertAffirm;
    }

    public void setExpertAffirm(String expertAffirm) {
        this.expertAffirm = expertAffirm;
    }

    public String getScore() {
        return score;
    }

    public void setScore(String score) {
        this.score = score;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getExpertAffirmList() {
        return expertAffirmList;
    }

    public void setExpertAffirmList(String expertAffirmList) {
        this.expertAffirmList = expertAffirmList;
    }

    public String getExpertAffirmType() {
        return expertAffirmType;
    }

    public void setExpertAffirmType(String expertAffirmType) {
        this.expertAffirmType = expertAffirmType;
    }
}

