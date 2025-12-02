package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
import java.io.Serializable;

/**
 * 组织创新研发投入项目信息(OrganizationProjectMessage)实体类
 *
 * @author makejava
 * @since 2024-11-19 09:21:00
 */

@Entity
@Table(name = "ORGANIZATION_PROJECT_MESSAGE")
public class OrganizationProjectMessage implements Serializable {
    private static final long serialVersionUID = -22222366264301809L;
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
     * 项目名称
     */     
    @Column(name = "PROJECT_NAME")
    private String projectName;
    /**
     * 是否通过
     */     
    @Column(name = "IS_ZB_CREATE")
    private String isZbCreate;
    /**
     * 是否中选揭榜挂帅及赛马项目
     */     
    @Column(name = "CHOOSE_PROJECT")
    private String chooseProject;
    /**
     * 项目实际完成日期
     */     
    @Column(name = "PROJECT_REL_TIME")
    private Date projectRelTime;
    /**
     * 上年实际研发投入
     */     
    @Column(name = "LAST_YEAR_REAL_COST")
    private BigDecimal lastYearRealCost;
    /**
     * 创新项目流程id
     */     
    @Column(name = "CX_PROCESS_ID")
    private Long cxProcessId;

    @Column(name = "PROJECT_TYPE")
    private String projectType;

    /**
     * 附件ID--申报
     */
    @Column(name = "FILE_LINK_ID_SB")
    private String fileLinkIdSB;

    /**
     * 附件ID--立项
     */
    @Column(name = "FILE_LINK_ID_LX")
    private String fileLinkIdLX;


    /**
     * 附件ID--结项
     */
    @Column(name = "FILE_LINK_ID_JX")
    private String fileLinkIdJX;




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

    public String getIsZbCreate() {
        return isZbCreate;
    }

    public void setIsZbCreate(String isZbCreate) {
        this.isZbCreate = isZbCreate;
    }

    public String getChooseProject() {
        return chooseProject;
    }

    public void setChooseProject(String chooseProject) {
        this.chooseProject = chooseProject;
    }

    public Date getProjectRelTime() {
        return projectRelTime;
    }

    public void setProjectRelTime(Date projectRelTime) {
        this.projectRelTime = projectRelTime;
    }

    public BigDecimal getLastYearRealCost() {
        return lastYearRealCost;
    }

    public void setLastYearRealCost(BigDecimal lastYearRealCost) {
        this.lastYearRealCost = lastYearRealCost;
    }

    public Long getCxProcessId() {
        return cxProcessId;
    }

    public void setCxProcessId(Long cxProcessId) {
        this.cxProcessId = cxProcessId;
    }

    public String getProjectType() {
        return projectType;
    }

    public void setProjectType(String projectType) {
        this.projectType = projectType;
    }

    public String getFileLinkIdSB() {
        return fileLinkIdSB;
    }

    public void setFileLinkIdSB(String fileLinkIdSB) {
        this.fileLinkIdSB = fileLinkIdSB;
    }

    public String getFileLinkIdLX() {
        return fileLinkIdLX;
    }

    public void setFileLinkIdLX(String fileLinkIdLX) {
        this.fileLinkIdLX = fileLinkIdLX;
    }

    public String getFileLinkIdJX() {
        return fileLinkIdJX;
    }

    public void setFileLinkIdJX(String fileLinkIdJX) {
        this.fileLinkIdJX = fileLinkIdJX;
    }
}

