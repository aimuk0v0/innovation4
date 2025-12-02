package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.util.Date;
import java.io.Serializable;

/**
 * (OrgPatentList)实体类
 *
 * @author makejava
 * @since 2024-11-19 09:21:00
 */

@Entity
@Table(name = "ORG_PATENT_LIST")
public class OrgPatentList implements Serializable {
    private static final long serialVersionUID = 133389755194550617L;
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
     * 申请号
     */     
    @Column(name = "APPLY_NUMBER")
    private String applyNumber;
    /**
     * 标题
     */     
    @Column(name = "TITLE_")
    private String title;
    /**
     * 专利类型
     */
    @Column(name = "PATENT_TYPE")
    private String patentType;

    /**
     * 申请日
     */     
    @Column(name = "PATENT_APPLY_TIME")
    private Date patentApplyTime;
    /**
     * 当前申请人账号
     */     
    @Column(name = "APPLY_PEOPLE")
    private String applyPeople;
    /**
     * 发明人账号
     */     
    @Column(name = "INVENTOR")
    private String inventor;
    /**
     * 授权日
     */     
    @Column(name = "GRANT_DATE")
    private Date grantDate;
    /**
     * 简单法律状态
     */     
    @Column(name = "LAW_STATUS")
    private String lawStatus;
    /**
     * 排名第一员工账号
     */     
    @Column(name = "FIRST_STAFF")
    private String firstStaff;
    /**
     * 排名第一员工单位
     */     
    @Column(name = "FIRST_STAFF_DEPT")
    private String firstStaffDept;
    /**
     * 负责单位
     */     
    @Column(name = "PROVINCE_NAME")
    private String provinceName;
    /**
     * 申请途径
     */     
    @Column(name = "APPLY_WAY")
    private String applyWay;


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

    public String getApplyNumber() {
        return applyNumber;
    }

    public void setApplyNumber(String applyNumber) {
        this.applyNumber = applyNumber;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Date getPatentApplyTime() {
        return patentApplyTime;
    }

    public void setPatentApplyTime(Date patentApplyTime) {
        this.patentApplyTime = patentApplyTime;
    }

    public String getApplyPeople() {
        return applyPeople;
    }

    public void setApplyPeople(String applyPeople) {
        this.applyPeople = applyPeople;
    }

    public String getInventor() {
        return inventor;
    }

    public void setInventor(String inventor) {
        this.inventor = inventor;
    }

    public Date getGrantDate() {
        return grantDate;
    }

    public void setGrantDate(Date grantDate) {
        this.grantDate = grantDate;
    }

    public String getLawStatus() {
        return lawStatus;
    }

    public void setLawStatus(String lawStatus) {
        this.lawStatus = lawStatus;
    }

    public String getFirstStaff() {
        return firstStaff;
    }

    public void setFirstStaff(String firstStaff) {
        this.firstStaff = firstStaff;
    }

    public String getFirstStaffDept() {
        return firstStaffDept;
    }

    public void setFirstStaffDept(String firstStaffDept) {
        this.firstStaffDept = firstStaffDept;
    }

    public String getProvinceName() {
        return provinceName;
    }

    public void setProvinceName(String provinceName) {
        this.provinceName = provinceName;
    }

    public String getApplyWay() {
        return applyWay;
    }

    public void setApplyWay(String applyWay) {
        this.applyWay = applyWay;
    }

    public String getPatentType() {
        return patentType;
    }

    public void setPatentType(String patentType) {
        this.patentType = patentType;
    }
}

