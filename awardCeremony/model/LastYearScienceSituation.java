package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * 本单位上年科技创新设置情况组件表(LastYearScienceSituation)实体类
 *
 * @author makejava
 * @since 2024-11-19 09:20:58
 */

@Entity
@Table(name = "LAST_YEAR_SCIENCE_SITUATION")
public class LastYearScienceSituation implements Serializable {
    private static final long serialVersionUID = -72843717259817881L;
    /**
     * id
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
     * 岗位名称
     */     
    @Column(name = "POST_NAME")
    private String postName;
    /**
     * 负责人姓名
     */     
    @Column(name = "POST_PRINCIPAL_NAME")
    private String postPrincipalName;
    /**
     * 职称
     */     
    @Column(name = "POSITION_NAME")
    private String positionName;
    /**
     * 职责
     */     
    @Column(name = "DUTY")
    private String duty;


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

    public String getPostName() {
        return postName;
    }

    public void setPostName(String postName) {
        this.postName = postName;
    }

    public String getPostPrincipalName() {
        return postPrincipalName;
    }

    public void setPostPrincipalName(String postPrincipalName) {
        this.postPrincipalName = postPrincipalName;
    }

    public String getPositionName() {
        return positionName;
    }

    public void setPositionName(String positionName) {
        this.positionName = positionName;
    }

    public String getDuty() {
        return duty;
    }

    public void setDuty(String duty) {
        this.duty = duty;
    }

}

