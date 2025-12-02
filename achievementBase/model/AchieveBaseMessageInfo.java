package com.ultra.uflow.extend.innovatev4.achievementBase.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * 成果基础表派发流程业务表(AchieveBasemessageInfo)实体类
 *
 * @author lsl
 * @since 2025-11-03 10:38:33
 */

@Entity
@Table(name = "ACHIEVE_BASEMESSAGE_INFO")
public class AchieveBaseMessageInfo implements Serializable {
    private static final long serialVersionUID = -94221662056000249L;
    /**
     * 主键ID
     */
    @Id
    @Column(name = "ID_")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id_;
    /**
     * 流程ID
     */     
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
     * 流程编号
     */     
    @Column(name = "PROCESS_KEY")
    private String processKey;
    /**
     * 创建时间
     */     
    @Column(name = "CREATE_TIME")
    private Date createTime;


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

    public String getProcessKey() {
        return processKey;
    }

    public void setProcessKey(String processKey) {
        this.processKey = processKey;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

}

