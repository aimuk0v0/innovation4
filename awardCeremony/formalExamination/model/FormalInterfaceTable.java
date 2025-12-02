package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * 接口人处理汇总表(FormalInterfaceTable)实体类
 *
 * @author lsl
 * @since 2025-01-24 14:34:46
 */

@Entity
@Table(name = "FORMAL_INTERFACE_TABLE")
public class FormalInterfaceTable implements Serializable {
    private static final long serialVersionUID = -46663747827589903L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id;
    /**
     * 流程ID
     */     
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
     * 奖项类别
     */     
    @Column(name = "AWARD_TYPE")
    private String awardType;
    /**
     * 工单编号
     */     
    @Column(name = "PROCESS_KEY")
    private String processKey;
    /**
     * 补充状态
     */     
    @Column(name = "SUPPLEMENT_STATUS")
    private String supplementStatus;
    /**
     * 评奖流程id
     */     
    @Column(name = "AWARD_PROCESS_ID")
    private Long awardProcessId;
    /**
     * 子评奖流程id
     */     
    @Column(name = "AWARD_PROCESS_ID_SON")
    private Long awardProcessIdSon;
    /**
     * 补充信息方式
     */     
    @Column(name = "SUPPLEMENT_WAY")
    private String supplementWay;

    /**
     * 接口人流程ID
     */
    @Column(name = "AWARD_PROCESS_ID_INTERFACE")
    private Long awardProcessIdInterface;

    /**
     * 接口人发起的流程Id--明细数据的流程id
     */
    @Column(name = "INTERFACE_CREATE_ID")
    private Long interfaceCreateId;

    /**
     * 创建的新流程id
     */
    @Column(name = "INTERFACE_NEW_ID")
    private Long interfaceNewId;

    /**
     * 工单编号-创建的新的
     */
    @Column(name = "PROCESS_NEW_KEY")
    private String processNewKey;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProcessId() {
        return processId;
    }

    public void setProcessId(Long processId) {
        this.processId = processId;
    }

    public String getAwardType() {
        return awardType;
    }

    public void setAwardType(String awardType) {
        this.awardType = awardType;
    }

    public String getProcessKey() {
        return processKey;
    }

    public void setProcessKey(String processKey) {
        this.processKey = processKey;
    }

    public String getSupplementStatus() {
        return supplementStatus;
    }

    public void setSupplementStatus(String supplementStatus) {
        this.supplementStatus = supplementStatus;
    }

    public Long getAwardProcessId() {
        return awardProcessId;
    }

    public void setAwardProcessId(Long awardProcessId) {
        this.awardProcessId = awardProcessId;
    }

    public Long getAwardProcessIdSon() {
        return awardProcessIdSon;
    }

    public void setAwardProcessIdSon(Long awardProcessIdSon) {
        this.awardProcessIdSon = awardProcessIdSon;
    }

    public String getSupplementWay() {
        return supplementWay;
    }

    public void setSupplementWay(String supplementWay) {
        this.supplementWay = supplementWay;
    }

    public Long getAwardProcessIdInterface() {
        return awardProcessIdInterface;
    }

    public void setAwardProcessIdInterface(Long awardProcessIdInterface) {
        this.awardProcessIdInterface = awardProcessIdInterface;
    }


    public Long getInterfaceCreateId() {
        return interfaceCreateId;
    }

    public Long getInterfaceNewId() {
        return interfaceNewId;
    }

    public void setInterfaceNewId(Long interfaceNewId) {
        this.interfaceNewId = interfaceNewId;
    }

    public String getProcessNewKey() {
        return processNewKey;
    }

    public void setProcessNewKey(String processNewKey) {
        this.processNewKey = processNewKey;
    }

    public void setInterfaceCreateId(Long interfaceCreateId) {
        this.interfaceCreateId = interfaceCreateId;

    }
}

