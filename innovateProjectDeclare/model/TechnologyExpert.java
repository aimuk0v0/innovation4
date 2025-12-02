package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model;

import javax.persistence.*;
import java.util.Date;
import java.io.Serializable;
/**
 * 科技委专家配置表(TechnologyExpert)实体类
 *
 * @author lsl
 * @since 2025-10-26 15:29:14
 */

@Entity
@Table(name = "TECHNOLOGY_EXPERT")
public class TechnologyExpert implements Serializable {
    private static final long serialVersionUID = 207936509849032468L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 专家姓名
     */     
    @Column(name = "EXPERT_NAME")
    private String expertName;
    /**
     * 状态
     */     
    @Column(name = "STATES")
    private String states;
    /**
     * 排序
     */     
    @Column(name = "SORT_ORDER")
    private Long sortOrder;
    /**
     * 创建时间
     */     
    @Column(name = "CREATE_TIME")
    private Date createTime;
    /**
     * 专业
     */     
    @Column(name = "MAJOR_")
    private String major_;
    /**
     * 单位
     */     
    @Column(name = "UNIT_NAME")
    private String unitName;

    /**
     * 单位id
     */
    @Column(name = "UNIT_ID")
    private String unitId;

    /**
     * 专家账号
     */
    @Column(name = "EXPERT_CODE")
    private String expertCode;

    /**
     * 外部专家/内部专家
     */
    @Column(name = "type_")
    private String type;


    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public String getExpertName() {
        return expertName;
    }

    public void setExpertName(String expertName) {
        this.expertName = expertName;
    }

    public String getStates() {
        return states;
    }

    public void setStates(String states) {
        this.states = states;
    }

    public Long getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Long sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getMajor_() {
        return major_;
    }

    public void setMajor_(String major_) {
        this.major_ = major_;
    }

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public String getUnitId() {
        return unitId;
    }

    public void setUnitId(String unitId) {
        this.unitId = unitId;
    }

    public String getExpertCode() {
        return expertCode;
    }

    public void setExpertCode(String expertCode) {
        this.expertCode = expertCode;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}

