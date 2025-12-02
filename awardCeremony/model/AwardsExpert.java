package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import java.util.Date;
import java.io.Serializable;
import javax.persistence.*;

/**
 * 评奖专家表(AwardsExpert)实体类
 *
 * @author ksk
 * @since 2024-10-22 10:12:49
 */

@Entity
@Table(name = "AWARDS_EXPERT")
public class AwardsExpert implements Serializable {
    private static final long serialVersionUID = -19213341971757240L;
    /**
     * 主键ID
     */
    @Id
    @Column(name = "ID_")
    private Long id_;
    /**
     * 专家账号
     */     
    @Column(name = "EXPERT_ACCOUNT")
    private String expertAccount;
    /**
     * 姓名
     */     
    @Column(name = "EXPERT_NAME")
    private String expertName;
    /**
     * 年份
     */     
    @Column(name = "YEAR_")
    private String year_;
    /**
     * 联系电话
     */     
    @Column(name = "PHONE_")
    private String phone_;
    /**
     * 邮件地址
     */     
    @Column(name = "EMAIL_")
    private String email_;
    /**
     * 部门
     */     
    @Column(name = "DEPT_NAME")
    private String deptName;
    /**
     * 备注说明
     */     
    @Column(name = "REMARK_")
    private String remark_;
    /**
     * 更新时间
     */     
    @Column(name = "UPDATE_TIME")
    private Date updateTime;
    /**
     * 是否可用 0:不可用，1可用
     */     
    @Column(name = "IS_AVAIL")
    private Long isAvail;
    /**
     * 奖项类别
     */     
    @Column(name = "AWARDS_TYPE")
    private String awardsType;
    /**
     * 业务领域
     */     
    @Column(name = "BUSINESS_DOMAIN")
    private String businessDomain;
    /**
     * 专家组角色
     */     
    @Column(name = "EXPERT_ROLE")
    private String expertRole;


    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public String getExpertAccount() {
        return expertAccount;
    }

    public void setExpertAccount(String expertAccount) {
        this.expertAccount = expertAccount;
    }

    public String getExpertName() {
        return expertName;
    }

    public void setExpertName(String expertName) {
        this.expertName = expertName;
    }

    public String getYear_() {
        return year_;
    }

    public void setYear_(String year_) {
        this.year_ = year_;
    }

    public String getPhone_() {
        return phone_;
    }

    public void setPhone_(String phone_) {
        this.phone_ = phone_;
    }

    public String getEmail_() {
        return email_;
    }

    public void setEmail_(String email_) {
        this.email_ = email_;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

    public String getRemark_() {
        return remark_;
    }

    public void setRemark_(String remark_) {
        this.remark_ = remark_;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Long getIsAvail() {
        return isAvail;
    }

    public void setIsAvail(Long isAvail) {
        this.isAvail = isAvail;
    }

    public String getAwardsType() {
        return awardsType;
    }

    public void setAwardsType(String awardsType) {
        this.awardsType = awardsType;
    }

    public String getBusinessDomain() {
        return businessDomain;
    }

    public void setBusinessDomain(String businessDomain) {
        this.businessDomain = businessDomain;
    }

    public String getExpertRole() {
        return expertRole;
    }

    public void setExpertRole(String expertRole) {
        this.expertRole = expertRole;
    }

}

