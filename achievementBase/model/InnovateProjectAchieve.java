package com.ultra.uflow.extend.innovatev4.achievementBase.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * 成果基础信息创新项目数据(InnovateProjectAchieve)实体类
 *
 * @author lsl
 * @since 2025-11-03 10:47:08
 */

@Entity
@Table(name = "INNOVATE_PROJECT_ACHIEVE")
public class InnovateProjectAchieve implements Serializable {
    private static final long serialVersionUID = -40212901845878136L;
    /**
     * 主键ID
     */
    @Id
    @Column(name = "ID_")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id_;
    /**
     * 派发流程ID
     */     
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
     * 是否创新项目
     */     
    @Column(name = "IS_PROJECT")
    private String isProject;
    /**
     * 创新项目流程ID
     */     
    @Column(name = "CX_PROCESS_ID")
    private Long cxProcessId;
    /**
     * 关联编号
     */     
    @Column(name = "PROCESS_KEY")
    private String processKey;
    /**
     * 研发单位id
     */     
    @Column(name = "UNIT_ID")
    private String unitId;
    /**
     * 研发单位名称
     */     
    @Column(name = "UNIT_NAME")
    private String unitName;
    /**
     * 填报人账号
     */     
    @Column(name = "WRITE_PERSON")
    private String writePerson;
    /**
     * 填报人姓名
     */     
    @Column(name = "WRITE_PERSON_NAME")
    private String writePersonName;
    /**
     * 是否登记
     */     
    @Column(name = "IS_REGISTER")
    private String isRegister;

    /**
     * 项目名称
     */
    @Column(name = "PROJECT_NAME")
    private String projectName;

    /**
     * 接口人
     */
    @Column(name = "INTERFACE_PERSON")
    private String interfacePerson;

    /**
     * 填报人流程id
     */
    @Column(name = "WRITE_PROCESS_ID")
    private Long writeProcessId;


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

    public String getIsProject() {
        return isProject;
    }

    public void setIsProject(String isProject) {
        this.isProject = isProject;
    }

    public Long getCxProcessId() {
        return cxProcessId;
    }

    public void setCxProcessId(Long cxProcessId) {
        this.cxProcessId = cxProcessId;
    }

    public String getProcessKey() {
        return processKey;
    }

    public void setProcessKey(String processKey) {
        this.processKey = processKey;
    }

    public String getUnitId() {
        return unitId;
    }

    public void setUnitId(String unitId) {
        this.unitId = unitId;
    }

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public String getWritePerson() {
        return writePerson;
    }

    public void setWritePerson(String writePerson) {
        this.writePerson = writePerson;
    }

    public String getWritePersonName() {
        return writePersonName;
    }

    public void setWritePersonName(String writePersonName) {
        this.writePersonName = writePersonName;
    }

    public String getIsRegister() {
        return isRegister;
    }

    public void setIsRegister(String isRegister) {
        this.isRegister = isRegister;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getInterfacePerson() {
        return interfacePerson;
    }

    public void setInterfacePerson(String interfacePerson) {
        this.interfacePerson = interfacePerson;
    }

    public Long getWriteProcessId() {
        return writeProcessId;
    }

    public void setWriteProcessId(Long writeProcessId) {
        this.writeProcessId = writeProcessId;
    }
}

