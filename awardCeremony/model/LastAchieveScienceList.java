package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * (LastAchieveScienceList)实体类
 *
 * @author makejava
 * @since 2024-11-19 09:21:00
 */

@Entity
@Table(name = "LAST_ACHIEVE_SCIENCE_LIST")
public class LastAchieveScienceList implements Serializable {
    private static final long serialVersionUID = 130082573243237721L;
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
     * 成果大类
     */     
    @Column(name = "ACHIEVE_BIG")
    private String achieveBig;
    /**
     * 成果小类
     */     
    @Column(name = "ACHIEVE_SMALL")
    private String achieveSmall;
    /**
     * 成果名称
     */     
    @Column(name = "ACHIEVE_NAME")
    private String achieveName;
    /**
     * 得分
     */     
    @Column(name = "ACHIEVE_SCORE")
    private String achieveScore;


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

    public String getAchieveBig() {
        return achieveBig;
    }

    public void setAchieveBig(String achieveBig) {
        this.achieveBig = achieveBig;
    }

    public String getAchieveSmall() {
        return achieveSmall;
    }

    public void setAchieveSmall(String achieveSmall) {
        this.achieveSmall = achieveSmall;
    }

    public String getAchieveName() {
        return achieveName;
    }

    public void setAchieveName(String achieveName) {
        this.achieveName = achieveName;
    }

    public String getAchieveScore() {
        return achieveScore;
    }

    public void setAchieveScore(String achieveScore) {
        this.achieveScore = achieveScore;
    }
}

