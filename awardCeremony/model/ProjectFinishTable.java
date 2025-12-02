package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * 项目完成人-组件表(ProjectFinishTable)实体类
 *
 * @author makejava
 * @since 2024-11-15 15:03:57
 */

@Entity
@Table(name = "PROJECT_FINISH_TABLE")
public class ProjectFinishTable implements Serializable {
    private static final long serialVersionUID = -70985739858531095L;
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
     * 人员账号
     */     
    @Column(name = "STAFF_CODE")
    private String staffCode;
    /**
     * 单位
     */     
    @Column(name = "DEPT_NAME")
    private String deptName;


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

    public String getStaffCode() {
        return staffCode;
    }

    public void setStaffCode(String staffCode) {
        this.staffCode = staffCode;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

}

