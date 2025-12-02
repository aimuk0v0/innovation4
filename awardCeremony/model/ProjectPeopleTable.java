package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.util.Date;
import java.io.Serializable;

/**
 * (ProjectPeopleTable)实体类
 *
 * @author makejava
 * @since 2024-11-19 09:21:00
 */

@Entity
@Table(name = "PROJECT_PEOPLE_TABLE")
public class ProjectPeopleTable implements Serializable {
    private static final long serialVersionUID = 846597463829342618L;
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
     * 研发项目参与人员出生年月
     */     
    @Column(name = "STAFF_DATE")
    private Date staffDate;
    /**
     * 员工账号
     */     
    @Column(name = "STAFF_ACCOUNT")
    private String staffAccount;
    /**
     * 性别
     */     
    @Column(name = "STAFF_SEX")
    private String staffSex;
    /**
     * 是否在职
     */     
    @Column(name = "STAFF_POST")
    private String staffPost;
    /**
     * 备注
     */     
    @Column(name = "MARKS")
    private String marks;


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

    public Date getStaffDate() {
        return staffDate;
    }

    public void setStaffDate(Date staffDate) {
        this.staffDate = staffDate;
    }

    public String getStaffAccount() {
        return staffAccount;
    }

    public void setStaffAccount(String staffAccount) {
        this.staffAccount = staffAccount;
    }

    public String getStaffSex() {
        return staffSex;
    }

    public void setStaffSex(String staffSex) {
        this.staffSex = staffSex;
    }

    public String getStaffPost() {
        return staffPost;
    }

    public void setStaffPost(String staffPost) {
        this.staffPost = staffPost;
    }

    public String getMarks() {
        return marks;
    }

    public void setMarks(String marks) {
        this.marks = marks;
    }

}

