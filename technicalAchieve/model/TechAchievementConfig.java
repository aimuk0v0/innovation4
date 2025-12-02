package com.ultra.uflow.extend.innovatev4.technicalAchieve.model;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * 科技成果清单表-创新成果管理员配置表(TechAchievementConfig)实体类
 *
 * @author lsl
 * @since 2024-04-16 10:26:18
 */

@Entity
@Table(name = "TECH_ACHIEVEMENT_CONFIG")
public class TechAchievementConfig implements Serializable {
    private static final long serialVersionUID = 730605260983067892L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id;
    /**
     * 账号
     */     
    @Column(name = "CODE")
    private String code;
    /**
     * 姓名
     */     
    @Column(name = "NAME")
    private String name;
    /**
     * 配置人角色
     */     
    @Column(name = "TYPE_")
    private String type;


    public Long getId_() {
        return id;
    }

    public void setId_(Long id_) {
        this.id = id_;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType_() {
        return type;
    }

    public void setType_(String type_) {
        this.type = type_;
    }

}

