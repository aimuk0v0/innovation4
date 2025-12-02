package com.ultra.uflow.extend.innovatev4.achieveChangePlan.model;

import java.io.Serializable;
import javax.persistence.*;

/**
 * 人员安排表：存储人员账号、姓名、单位、联系方式及工作职责等基础信息(TStaffArrangement)人员安排表：存储人员账号、姓名、单位、联系方式及工作职责等基础信息
 *
 * @author lsl
 * @since 2025-12-01 15:06:42
 */
@Entity
@Table(name = "T_STAFF_ARRANGEMENT")
public class TStaffArrangement implements Serializable {
    private static final long serialVersionUID = 398661617383634368L;
    /**
    * 主键ID
    */
    @Id
    @Column(name = "ID_")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id_;
    /**
    * 人员账号（系统内唯一标识，不可重复）
    */    
    @Column(name = "ACCOUNT")
    private String account;
    /**
    * 人员真实姓名
    */    
    @Column(name = "NAME")
    private String name;
    /**
    * 人员所属单位/部门全称
    */    
    @Column(name = "UNIT")
    private String unit;
    /**
    * 联系手机号（支持固话格式，如：010-12345678）
    */    
    @Column(name = "PHONE_NUM")
    private String phoneNum;
    /**
    * 具体工作职责描述（如：项目开发、客户对接等）
    */    
    @Column(name = "WORK_DUTY")
    private String workDuty;
    /**
    * 成果产品信息表主键ID
    */    
    @Column(name = "INNOVATIVE_PRODUCT_ID")
    private Long innovativeProductId;


    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getPhoneNum() {
        return phoneNum;
    }

    public void setPhoneNum(String phoneNum) {
        this.phoneNum = phoneNum;
    }

    public String getWorkDuty() {
        return workDuty;
    }

    public void setWorkDuty(String workDuty) {
        this.workDuty = workDuty;
    }

    public Long getInnovativeProductId() {
        return innovativeProductId;
    }

    public void setInnovativeProductId(Long innovativeProductId) {
        this.innovativeProductId = innovativeProductId;
    }

}