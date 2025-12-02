package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.io.Serializable;
import javax.persistence.*;

/**
 * 成果产出-组件表(AchieveOutput)实体类
 *
 * @author makejava
 * @since 2024-11-16 17:42:19
 */

@Entity
@Table(name = "ACHIEVE_OUTPUT")
public class AchieveOutput implements Serializable {
    private static final long serialVersionUID = 738083665595987041L;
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
     * 成果来源
     */     
    @Column(name = "PROJECT_NAME")
    private String projectName;

    /**
     * 成果名称
     */
    @Column(name = "ACHIEV_ENAME")
    private String achieveName;

    /**
     * 文件管理id
     */
    @Column(name = "FILE_LINK_ID")
    private String fileLinkId;
    /**
     * 1:手动
     */     
    @Column(name = "CX_PROCESS_ID")
    private String cxProcessId;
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
     * 清单内外
     */     
    @Column(name = "LIST_INPUT_OUT")
    private String listInputOut;
    /**
     * 推广状态
     */     
    @Column(name = "PUT_STATUS")
    private String putStatus;
    /**
     * 成果产出得分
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

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getFileLinkId() {
        return fileLinkId;
    }

    public void setFileLinkId(String fileLinkId) {
        this.fileLinkId = fileLinkId;
    }

    public String getCxProcessId() {
        return cxProcessId;
    }

    public void setCxProcessId(String cxProcessId) {
        this.cxProcessId = cxProcessId;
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

    public String getListInputOut() {
        return listInputOut;
    }

    public void setListInputOut(String listInputOut) {
        this.listInputOut = listInputOut;
    }

    public String getPutStatus() {
        return putStatus;
    }

    public void setPutStatus(String putStatus) {
        this.putStatus = putStatus;
    }

    public String getAchieveScore() {
        return achieveScore;
    }

    public void setAchieveScore(String achieveScore) {
        this.achieveScore = achieveScore;
    }

    public String getAchieveName() {
        return achieveName;
    }

    public void setAchieveName(String achieveName) {
        this.achieveName = achieveName;
    }
}

