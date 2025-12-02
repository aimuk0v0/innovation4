package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * 合同信息(ScienceContactTable)实体类
 *
 * @author makejava
 * @since 2024-11-19 09:21:00
 */

@Entity
@Table(name = "SCIENCE_CONTACT_TABLE")
public class ScienceContactTable implements Serializable {
    private static final long serialVersionUID = -41772844329971693L;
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
     * 是否完成备案
     */     
    @Column(name = "RECORD_FINISH")
    private String recordFinish;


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

    public String getRecordFinish() {
        return recordFinish;
    }

    public void setRecordFinish(String recordFinish) {
        this.recordFinish = recordFinish;
    }

}

