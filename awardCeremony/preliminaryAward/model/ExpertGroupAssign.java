package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * 专家组长任务分配汇总表-科学(ExpertGroupAssign)实体类
 *
 * @author lsl
 * @since 2025-03-27 17:33:58
 */

@Entity
@Table(name = "EXPERT_GROUP_ASSIGN")
public class ExpertGroupAssign implements Serializable {
    private static final long serialVersionUID = -19293480268621112L;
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
     * 评奖流程id
     */     
    @Column(name = "AWARD_PROCESS_ID")
    private String awardProcessId;
    /**
     * 子评奖流程id/接口人补充流程id/申报人补充流程id
     */     
    @Column(name = "NEW_PROCESS_ID")
    private String newProcessId;
    /**
     * 申报方向
     */     
    @Column(name = "APPLICATION_AREA")
    private String applicationArea;
    /**
     * 次申报方向说明
     */     
    @Column(name = "SUB_AREA")
    private String subArea;

    /**
     * 评奖子流程id
     */
    @Column(name = "AWARD_PROCESS_ID_SON")
    private String awardProcessIdSon;

    /**
     * 专家账号
     */
    @Column(name = "EXPERT_CODE")
    private String expertCode;

    /**
     * 评奖初评流程id
     */
    @Column(name = "PARENT_PROCESS_ID")
    private Long parentProcessId;

    /**
     * 主申报方向-科学
     */
    @Column(name = "DOMIN_CALDIRECTION")
    private String dominicaldirection;

    /**
     * 次申报方向-科学
     */
    @Column(name = "SUBAL_TERNDIRECTION")
    private String subalTerndirection;

    @Column(name = "year_")
    private String year;

    /**
     * 父级ID-针对科学进步奖
     */
    @Column(name = "PARENT_ID")
    private Long parentId;



    /**
     * 平均分
     */
    @Column(name = "AVG_SCORE")
    private String avgScore;
    /**
     * 专家评审状态
     */
    @Column(name = "EXPERT_REVIEW_STATUS")
    private String expertReviewStatus;

    /**
     * 是否获奖
     */
    @Column(name = "IS_AWARD")
    private String isAward;

    /**
     * 奖项名称
     */
    @Column(name = "AWARD_NAME")
    private String awardName;

    /**
     * 获奖理由
     */
    @Column(name = "AWARD_REASON")
    private String awardReason;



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

    public String getAwardProcessId() {
        return awardProcessId;
    }

    public void setAwardProcessId(String awardProcessId) {
        this.awardProcessId = awardProcessId;
    }

    public String getNewProcessId() {
        return newProcessId;
    }

    public void setNewProcessId(String newProcessId) {
        this.newProcessId = newProcessId;
    }

    public String getApplicationArea() {
        return applicationArea;
    }

    public void setApplicationArea(String applicationArea) {
        this.applicationArea = applicationArea;
    }

    public String getSubArea() {
        return subArea;
    }

    public void setSubArea(String subArea) {
        this.subArea = subArea;
    }

    public String getAwardProcessIdSon() {
        return awardProcessIdSon;
    }

    public void setAwardProcessIdSon(String awardProcessIdSon) {
        this.awardProcessIdSon = awardProcessIdSon;
    }

    public String getExpertCode() {
        return expertCode;
    }

    public void setExpertCode(String expertCode) {
        this.expertCode = expertCode;
    }

    public Long getParentProcessId() {
        return parentProcessId;
    }

    public void setParentProcessId(Long parentProcessId) {
        this.parentProcessId = parentProcessId;
    }

    public String getDominicaldirection() {
        return dominicaldirection;
    }

    public void setDominicaldirection(String dominicaldirection) {
        this.dominicaldirection = dominicaldirection;
    }

    public String getSubalTerndirection() {
        return subalTerndirection;
    }

    public void setSubalTerndirection(String subalTerndirection) {
        this.subalTerndirection = subalTerndirection;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getAvgScore() {
        return avgScore;
    }

    public void setAvgScore(String avgScore) {
        this.avgScore = avgScore;
    }

    public String getExpertReviewStatus() {
        return expertReviewStatus;
    }

    public void setExpertReviewStatus(String expertReviewStatus) {
        this.expertReviewStatus = expertReviewStatus;
    }

    public String getIsAward() {
        return isAward;
    }

    public void setIsAward(String isAward) {
        this.isAward = isAward;
    }

    public String getAwardName() {
        return awardName;
    }

    public void setAwardName(String awardName) {
        this.awardName = awardName;
    }

    public String getAwardReason() {
        return awardReason;
    }

    public void setAwardReason(String awardReason) {
        this.awardReason = awardReason;
    }
}

