package com.ultra.uflow.extend.innovatev4.achievementBase.model;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * (InnovateAchievTable)实体类
 *
 * @author lsl
 * @since 2025-11-07 14:30:06
 */

@Entity
@Table(name = "INNOVATE_ACHIEVE_TABLE")
public class InnovateAchieveTable implements Serializable {
    private static final long serialVersionUID = -71796200864213667L;
    /**
     * 主键id
     */
    @Id
    @Column(name = "ID_")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id_;
    /**
     * 研发项目名称
     */     
    @Column(name = "PROJECTNAME")
    private String projectname;
    /**
     * 研发单位
     */     
    @Column(name = "RESEARCHANDDEUNIT")
    private String researchanddeunit;
    /**
     * 研发项目形式
     */     
    @Column(name = "PROJECTFORM")
    private String projectform;
    /**
     * 项目负责人
     */     
    @Column(name = "PROJECTMANAGER")
    private String projectmanager;
    /**
     * 研发项目编号
     */     
    @Column(name = "KEY_")
    private String key_;
    /**
     * 项目总金额
     */     
    @Column(name = "TOTAL_INVEST")
    private BigDecimal totalInvest;

    /**
     * 来源(客户提供,新增)
     */
    @Column(name = "COME_IN")
    private String comeIn;

    /**
     *
     */
    @Column(name = "STATUS_")
    private String status;

    @Column(name = "CX_PROCESS_ID")
    private Long cxProcessId;


    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public String getProjectname() {
        return projectname;
    }

    public void setProjectname(String projectname) {
        this.projectname = projectname;
    }

    public String getResearchanddeunit() {
        return researchanddeunit;
    }

    public void setResearchanddeunit(String researchanddeunit) {
        this.researchanddeunit = researchanddeunit;
    }

    public String getProjectform() {
        return projectform;
    }

    public void setProjectform(String projectform) {
        this.projectform = projectform;
    }

    public String getProjectmanager() {
        return projectmanager;
    }

    public void setProjectmanager(String projectmanager) {
        this.projectmanager = projectmanager;
    }

    public String getKey_() {
        return key_;
    }

    public void setKey_(String key_) {
        this.key_ = key_;
    }

    public BigDecimal getTotalInvest() {
        return totalInvest;
    }

    public void setTotalInvest(BigDecimal totalInvest) {
        this.totalInvest = totalInvest;
    }

    public String getComeIn() {
        return comeIn;
    }

    public void setComeIn(String comeIn) {
        this.comeIn = comeIn;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getCxProcessId() {
        return cxProcessId;
    }

    public void setCxProcessId(Long cxProcessId) {
        this.cxProcessId = cxProcessId;
    }
}

