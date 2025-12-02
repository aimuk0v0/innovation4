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
@Table(name = "EXPERT_REVIEW_COLLECT")
public class ExpertReviewCollect implements Serializable {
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

    @Column(name = "REVIEW_STATUS")
    private String reviewStatus;

    @Column(name = "REVIEW_TOTAL_SOCRE")
    private String reviewTotalSocre;

    @Column(name = "AWARD_PROCESS_ID_SON")
    private String awardProcessIdSon;

    /**
     * 评奖类型
     */
    @Column(name = "AWARD_TYPE")
    private String awardType;

    /**
     * 批注
     */
    @Column(name = "ANNOTATION")
    private String annotation;


    /**
     * 会签流程id
     */
    @Column(name = "COUNTERSIGN_PROCESS_ID")
    private Long countersignProcessId;

    /**
     * 会签结果
     */
    @Column(name = "COUNTERSIGN_RESULT")
    private String countersignResult;
    /**
     * 会签状态
     */
    @Column(name = "COUNTERSIGN_STATUS")
    private String countersignStatus;

    /**
     * 会签说明
     */
    @Column(name = "COUNTERSIGN_EXPLAIN")
    private String countersignExplain;

    @Column(name = "EXPERT_CODE")
    private String expertCode;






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



    public String getReviewStatus() {
        return reviewStatus;
    }

    public void setReviewStatus(String reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    public String getReviewTotalSocre() {
        return reviewTotalSocre;
    }

    public void setReviewTotalSocre(String reviewTotalSocre) {
        this.reviewTotalSocre = reviewTotalSocre;
    }

    public String getAwardProcessIdSon() {
        return awardProcessIdSon;
    }

    public void setAwardProcessIdSon(String awardProcessIdSon) {
        this.awardProcessIdSon = awardProcessIdSon;
    }

    public Long getPProcessId() {
        return PProcessId;
    }

    public void setPProcessId(Long PProcessId) {
        this.PProcessId = PProcessId;
    }

    public String getAwardType() {
        return awardType;
    }

    public void setAwardType(String awardType) {
        this.awardType = awardType;
    }

    public String getAnnotation() {
        return annotation;
    }

    public void setAnnotation(String annotation) {
        this.annotation = annotation;
    }

    public Long getCountersignProcessId() {
        return countersignProcessId;
    }

    public void setCountersignProcessId(Long countersignProcessId) {
        this.countersignProcessId = countersignProcessId;
    }

    public String getCountersignResult() {
        return countersignResult;
    }

    public void setCountersignResult(String countersignResult) {
        this.countersignResult = countersignResult;
    }

    public String getCountersignStatus() {
        return countersignStatus;
    }

    public void setCountersignStatus(String countersignStatus) {
        this.countersignStatus = countersignStatus;
    }

    public String getCountersignExplain() {
        return countersignExplain;
    }

    public void setCountersignExplain(String countersignExplain) {
        this.countersignExplain = countersignExplain;
    }

    public String getExpertCode() {
        return expertCode;
    }

    public void setExpertCode(String expertCode) {
        this.expertCode = expertCode;
    }
}

