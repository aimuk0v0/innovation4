package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.util.Date;
import java.io.*;

/**
 * 对外转化取得的经济收益一览表 组件(OutbeneFitslistTable)实体类
 *
 * @author lsl
 * @since 2024-11-11 13:57:18
 */

@Entity
@Table(name = "OUTBENE_FITSLIST_TABLE")
public class OutbeneFitslistTable implements Serializable {
    private static final long serialVersionUID = -78454669127954813L;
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
     * 合同ID
     */     
    @Column(name = "CONTRACT_ID")
    private String contractId;
    /**
     * 附件管理ID
     */     
    @Column(name = "FILE_LINK_ID")
    private String fileLinkId;
    /**
     * 转化类型
     */     
    @Column(name = "TRANSFORMATION_TYPE")
    private String transformationType;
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

    public String getContractId() {
        return contractId;
    }

    public void setContractId(String contractId) {
        this.contractId = contractId;
    }

    public String getFileLinkId() {
        return fileLinkId;
    }

    public void setFileLinkId(String fileLinkId) {
        this.fileLinkId = fileLinkId;
    }

    public String getTransformationType() {
        return transformationType;
    }

    public void setTransformationType(String transformationType) {
        this.transformationType = transformationType;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

}

