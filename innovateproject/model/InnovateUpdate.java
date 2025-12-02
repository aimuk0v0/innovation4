package com.ultra.uflow.extend.innovatev4.innovateproject.model;

import java.util.Date;
import java.io.Serializable;
import javax.persistence.*;

/**
 * 创新项目变更流程记录(InnovateUpdate)实体类
 *
 * @author lsl
 * @since 2025-08-06 18:03:08
 */

@Entity
@Table(name = "INNOVATE_UPDATE")
public class InnovateUpdate implements Serializable {
    private static final long serialVersionUID = -84133121798526610L;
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
     * 创新项目流程ID
     */     
    @Column(name = "CX_PROCESS_ID")
    private Long cxProcessId;
    /**
     * 创建时间
     */     
    @Column(name = "CREATE_TIME")
    private Date createTime;
    /**
     * 是否为最新(1:最新 0:旧)
     */     
    @Column(name = "PROJECT_STATUS")
    private String projectStatus;

    /**
     * 研发单位
     */
    @Column(name = "RESEARCH_UNIT")
    private String  researchUnit;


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

    public Long getCxProcessId() {
        return cxProcessId;
    }

    public void setCxProcessId(Long cxProcessId) {
        this.cxProcessId = cxProcessId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getProjectStatus() {
        return projectStatus;
    }

    public void setProjectStatus(String projectStatus) {
        this.projectStatus = projectStatus;
    }

    public String getResearchUnit() {
        return researchUnit;
    }

    public void setResearchUnit(String researchUnit) {
        this.researchUnit = researchUnit;
    }
}

