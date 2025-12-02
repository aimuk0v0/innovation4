package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import java.io.Serializable;
import javax.persistence.*;

/**
 * (PatentInventorTable)实体类---专利发明人
 *
 * @author lsl
 * @since 2024-11-06 14:59:40
 */

@Entity
@Table(name = "PATENT_INVENTOR_TABLE")
public class PatentInventorTable implements Serializable {
    private static final long serialVersionUID = 702712364218350037L;
    /**
     * 主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 工单id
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
     * 主要贡献
     */     
    @Column(name = "CONTRIBUTION")
    private String contribution;
    /**
     * 部门
     */     
    @Column(name = "DEPT_")
    private String dept_;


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

    public String getContribution() {
        return contribution;
    }

    public void setContribution(String contribution) {
        this.contribution = contribution;
    }

    public String getDept_() {
        return dept_;
    }

    public void setDept_(String dept_) {
        this.dept_ = dept_;
    }

}

