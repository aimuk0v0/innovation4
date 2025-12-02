package com.ultra.uflow.extend.innovatev4.innovateproject.model;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "INNOVATE_STUDY_PERSON")
public class InnovateStudyPerson implements Serializable {
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 创新项目流程ID
     */
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
     * 员工姓名
     */
    @Column(name = "STAFF_NAME")
    private String staffName;
    /**
     * 员工账号
     */
    @Column(name = "STAFF_ACCOUNT")
    private String staffAccount;
    /**
     * 总部/省分
     */
    @Column(name = "PROVINCE_")
    private String province;
    /**
     * 从事专业
     */
    @Column(name = "MAJOR_")
    private String major;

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

    public String getStaffName() {
        return staffName;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }

    public String getStaffAccount() {
        return staffAccount;
    }

    public void setStaffAccount(String staffAccount) {
        this.staffAccount = staffAccount;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }
}
