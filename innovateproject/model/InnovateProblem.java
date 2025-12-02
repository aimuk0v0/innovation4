package com.ultra.uflow.extend.innovatev4.innovateproject.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * 创新项目子课题(InnovateProblem)实体类
 *
 * @author makejava
 * @since 2025-01-23 10:49:03
 */

@Entity
@Table(name = "INNOVATE_PROBLEM")
public class InnovateProblem implements Serializable {
    private static final long serialVersionUID = -97880151765806653L;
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
     * 课题人账号
     */     
    @Column(name = "STAFF_ACCOUNT")
    private String staffAccount;
    /**
     * 课题人姓名
     */     
    @Column(name = "STAFF_NAME")
    private String staffName;
    /**
     * 课题名称
     */     
    @Column(name = "PROBLEM_NAME")
    private String problemName;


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

    public String getStaffAccount() {
        return staffAccount;
    }

    public void setStaffAccount(String staffAccount) {
        this.staffAccount = staffAccount;
    }

    public String getStaffName() {
        return staffName;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }

    public String getProblemName() {
        return problemName;
    }

    public void setProblemName(String problemName) {
        this.problemName = problemName;
    }

}

