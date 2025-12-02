package com.ultra.uflow.extend.innovatev4.achievementBase.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * 科技创新成果配置表(TecAchieveConfigTable)实体类
 *
 * @author lsl
 * @since 2025-10-31 09:34:26
 */

@Entity
@Table(name = "TEC_ACHIEVE_CONFIG_TABLE")
public class TecAchieveConfigTable implements Serializable {
    private static final long serialVersionUID = -23115780083585927L;
    /**
     * 主键ID
     */
    @Id
    @Column(name = "ID_")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id_;
    /**
     * 接口人/处理人/管理员 姓名
     */     
    @Column(name = "EXPERT_NAME")
    private String expertName;
    /**
     * 状态(0:正常,1:删除)
     */     
    @Column(name = "STATES")
    private String states;
    /**
     * 接口人/处理人/管理员 账号
     */     
    @Column(name = "EXPERT_CODE")
    private String expertCode;
    /**
     * 角色(科技创新接口人/总部业务部门配置人/科技管理员)
     */     
    @Column(name = "TYPE_")
    private String type_;
    /**
     * (研发单位/总部业务归口部门)名称
     */     
    @Column(name = "DEPT_NAME")
    private String deptName;
    /**
     * (研发单位/总部业务归口部门)id
     */     
    @Column(name = "DEPT_ID")
    private String deptId;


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

    public String getExpertCode() {
        return expertCode;
    }

    public void setExpertCode(String expertCode) {
        this.expertCode = expertCode;
    }

    public String getType_() {
        return type_;
    }

    public void setType_(String type_) {
        this.type_ = type_;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

    public String getDeptId() {
        return deptId;
    }

    public void setDeptId(String deptId) {
        this.deptId = deptId;
    }

}

