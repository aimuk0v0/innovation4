package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * 评奖研发单位下拉框组件表(AwardDeptSelect)实体类
 *
 * @author makejava
 * @since 2024-11-15 11:15:35
 */

@Entity
@Table(name = "AWARD_DEPT_SELECT")
public class AwardDeptSelect implements Serializable {
    private static final long serialVersionUID = -91214304021744325L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 流程ID
     */     
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
     * 研发单位id
     */     
    @Column(name = "ORG_ID")
    private String orgId;
    /**
     * 研发单位
     */     
    @Column(name = "ORG_")
    private String org;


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

    public String getOrgId() {
        return orgId;
    }

    public void setOrgId(String orgId) {
        this.orgId = orgId;
    }

    public String getOrg() {
        return org;
    }

    public void setOrg(String org) {
        this.org = org;
    }

}

