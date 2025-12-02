package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 专利获奖情况-组件表(AwardSituationTable)实体类
 *
 * @author makejava
 * @since 2024-11-08 17:09:07
 */

@Entity
@Table(name = "AWARD_SITUATION_TABLE")
public class AwardSituationTable implements Serializable {
    private static final long serialVersionUID = -82959583740589567L;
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
     * 获奖名称
     */     
    @Column(name = "AWARD_NAME")
    private String awardName;
    /**
     * 获奖部门
     */     
    @Column(name = "AWARD_DEPT")
    private String awardDept;
    /**
     * 获奖等级
     */     
    @Column(name = "AWARD_LEVEL")
    private String awardLevel;
    /**
     * 获奖时间
     */     
    @Column(name = "AWARD_TIME")
    private Date awardTime;
    /**
     * 是否第一单位
     */     
    @Column(name = "AWARD_WHETHER_FIRST")
    private String awardWhetherFirst;
    /**
     * 专利获奖得分
     */     
    @Column(name = "AWARD_SCORE")
    private BigDecimal awardScore;
    /**
     * 创建时间
     */     
    @Column(name = "CREATE_TIME")
    private Date createTime;

    /**
     * 证明材料附件ID关联
     */
    @Column(name = "FILE_LINK_ID")
    private String fileLinkId;

    /**
     * 类型1:优秀专利流程专利获奖情况
     * 类型2:组织创新流程   本单位上年获得国家及省部级奖项的情况
     * 类型3:组织创新流程    本单位上年获得公司奖项的情况
     */
    @Column(name = "TYPE_")
    private String type;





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

    public String getAwardName() {
        return awardName;
    }

    public void setAwardName(String awardName) {
        this.awardName = awardName;
    }

    public String getAwardDept() {
        return awardDept;
    }

    public void setAwardDept(String awardDept) {
        this.awardDept = awardDept;
    }

    public String getAwardLevel() {
        return awardLevel;
    }

    public void setAwardLevel(String awardLevel) {
        this.awardLevel = awardLevel;
    }

    public Date getAwardTime() {
        return awardTime;
    }

    public void setAwardTime(Date awardTime) {
        this.awardTime = awardTime;
    }

    public String getAwardWhetherFirst() {
        return awardWhetherFirst;
    }

    public void setAwardWhetherFirst(String awardWhetherFirst) {
        this.awardWhetherFirst = awardWhetherFirst;
    }

    public BigDecimal getAwardScore() {
        return awardScore;
    }

    public void setAwardScore(BigDecimal awardScore) {
        this.awardScore = awardScore;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getFileLinkId() {
        return fileLinkId;
    }

    public void setFileLinkId(String fileLinkId) {
        this.fileLinkId = fileLinkId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}

