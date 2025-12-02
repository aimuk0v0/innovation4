package com.ultra.uflow.extend.innovatev4.technicalAchieve.model;

import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * 科技成果清单子表-联系人信息(TechAchievementChild)实体类
 *
 * @author lsl
 * @since 2024-04-16 10:26:18
 */

@Entity
@Table(name = "TECH_ACHIEVEMENT_CHILD")
public class TechAchievementChild implements Serializable {
    private static final long serialVersionUID = 932490200223937835L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id;
    /**
     * 科技成果清单表主键ID
     */     
    @Column(name = "TEC_ID")
    private Long tecId;
    /**
     * 联系人姓名
     */     
    @Column(name = "NAME")
    private String name;
    /**
     * 联系人账号
     */     
    @Column(name = "CODE")
    private String code;
    /**
     * 联系人电话
     */     
    @Column(name = "TELPHONE")
    private String telphone;
    /**
     * 联系人邮箱
     */     
    @Column(name = "EMAIL")
    private String email;
    /**
     * 排序
     */     
    @Column(name = "NUMBER_ORDER")
    private Long numberOrder;
    /**
     * 删除状态(0:已经删除 1:无删除-默认1)
     */     
    @Column(name = "DELETE_STATUS")
    private Long deleteStatus;
    /**
     * 创建时间
     */
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Column(name = "CREATE_TIME")
    private Date createTime;



    public Long getTecId() {
        return tecId;
    }

    public void setTecId(Long tecId) {
        this.tecId = tecId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTelphone() {
        return telphone;
    }

    public void setTelphone(String telphone) {
        this.telphone = telphone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getNumberOrder() {
        return numberOrder;
    }

    public void setNumberOrder(Long numberOrder) {
        this.numberOrder = numberOrder;
    }

    public Long getDeleteStatus() {
        return deleteStatus;
    }

    public void setDeleteStatus(Long deleteStatus) {
        this.deleteStatus = deleteStatus;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}

