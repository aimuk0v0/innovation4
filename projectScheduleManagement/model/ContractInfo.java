package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model;

import javax.persistence.*;
import java.util.Date;
import java.io.Serializable;

/**
 * 合同签订组件表(ContractInfo)实体类
 *
 * @author lsl
 * @since 2024-09-24 16:20:10
 */

@Entity
@Table(name = "CONTRACT_INFO")
public class ContractInfo implements Serializable {
    private static final long serialVersionUID = -57513899191743092L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 合同流程ID
     */
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
     * 合同编号
     */
    @Column(name = "CONTRACT_NUMBER")
    private String contractNumber;

    @Column(name = "CONTRACT_ID")
    private String contractId;
    /**
     * 创建时间
     */
    @Column(name = "CREATE_TIME")
    private Date createTime;

    public ContractInfo(long processId, String contractNumber) {
        this.processId = processId;
        this.contractNumber = contractNumber;
        this.createTime = new Date();
    }

    public ContractInfo() {
    }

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

    public String getContractNumber() {
        return contractNumber;
    }

    public void setContractNumber(String contractNumber) {
        this.contractNumber = contractNumber;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }


    public String getContractId() {
        return contractId;
    }

    public void setContractId(String contractId) {
        this.contractId = contractId;
    }
}

