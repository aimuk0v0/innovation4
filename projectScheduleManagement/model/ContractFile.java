package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model;

import java.util.Date;
import java.io.Serializable;
import javax.persistence.*;


/**
 * 合同组件上传附件关联表(ContractFile)实体类
 *
 * @author lsl
 * @since 2024-09-24 16:20:25
 */

@Entity
@Table(name = "CONTRACT_FILE")
public class ContractFile implements Serializable {
    private static final long serialVersionUID = 661732463870278323L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 合同主键ID
     */
    @Column(name = "CONTRACT_ID")
    private Long contractId;
    /**
     * 创建时间
     */
    @Column(name = "CREATE_TIME")
    private Date createTime;
    /**
     * 附件ID
     */
    @Column(name = "ATTACH_ID")
    private Long attachId;

    /**
     * 附件名称
     */
    @Column(name = "FILE_NAME_")
    private String fileName;
    /**
     * 状态1为正常，2为删除
     */
    @Column(name = "STATES_")
    private String states;


    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Long getAttachId() {
        return attachId;
    }

    public void setAttachId(Long attachId) {
        this.attachId = attachId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getStates() {
        return states;
    }

    public void setStates(String states) {
        this.states = states;
    }
}

