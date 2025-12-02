package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.util.Date;
import java.io.Serializable;

/**
 * (DataCompareAttach)实体类 --数据对比附件管理表
 *
 * @author makejava
 * @since 2024-11-07 16:12:39
 */

@Entity
@Table(name = "DATA_COMPARE_ATTACH")
public class DataCompareAttach implements Serializable {
    private static final long serialVersionUID = -83801973132388878L;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 流程ID
     */     
    @Column(name = "PROCESS_INFO_")
    private Long processInfo_;
    /**
     * 附件字段名
     */     
    @Column(name = "FILE_NAME_")
    private String fileName_;
    /**
     * 附件ID
     */     
    @Column(name = "ATTACH_ID_")
    private Long attachId_;
    /**
     * 备注
     */     
    @Column(name = "CREATE_TIME_")
    private Date createTime_;
    /**
     * 状态1为正常，2为删除
     */     
    @Column(name = "STATES_")
    private String states_;


    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public Long getProcessInfo_() {
        return processInfo_;
    }

    public void setProcessInfo_(Long processInfo_) {
        this.processInfo_ = processInfo_;
    }

    public String getFileName_() {
        return fileName_;
    }

    public void setFileName_(String fileName_) {
        this.fileName_ = fileName_;
    }

    public Long getAttachId_() {
        return attachId_;
    }

    public void setAttachId_(Long attachId_) {
        this.attachId_ = attachId_;
    }

    public Date getCreateTime_() {
        return createTime_;
    }

    public void setCreateTime_(Date createTime_) {
        this.createTime_ = createTime_;
    }

    public String getStates_() {
        return states_;
    }

    public void setStates_(String states_) {
        this.states_ = states_;
    }
}

