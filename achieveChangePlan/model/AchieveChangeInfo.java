package com.ultra.uflow.extend.innovatev4.achieveChangePlan.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * (AchieveChangeInfo)实体类
 *
 * @author lsl
 * @since 2025-11-28 14:09:05
 */
@Entity
@Table(name = "ACHIEVE_CHANGE_INFO")
public class AchieveChangeInfo implements Serializable {
    private static final long serialVersionUID = 350838167157415428L;
    /**
    * 主键ID
    */
    @Id
    @Column(name = "ID_")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id_;
    /**
    * 成果转化计划登记流程id
    */
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
    * 成果主键ID
    */
    @Column(name = "ACHIEVE_ID")
    private Long achieveId;

    /**
    * 登记流程编码
    */
    @Column(name = "PROCESS_KEY")
    private String processKey;

    /**
     * 联系人账号
     */
    @Column(name = "LINK_USER")
    private String linkUser;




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

    public Long getAchieveId() {
        return achieveId;
    }

    public void setAchieveId(Long achieveId) {
        this.achieveId = achieveId;
    }

    public String getProcessKey() {
        return processKey;
    }

    public void setProcessKey(String processKey) {
        this.processKey = processKey;
    }

    public String getLinkUser() {
        return linkUser;
    }

    public void setLinkUser(String linkUser) {
        this.linkUser = linkUser;
    }
}