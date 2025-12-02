package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * 形式审查情况(FormalReviewSituation)实体类
 *
 * @author lsl
 * @since 2025-01-13 09:39:05
 */

@Entity
@Table(name = "FORMAL_REVIEW_SITUATION")
public class FormalReviewSituation implements Serializable {
    private static final long serialVersionUID = 522775532730241202L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id;
    /**
     * 流程id
     */     
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
     * 形式审查模块名称
     */     
    @Column(name = "FORMAL_MODULE_NAME")
    private String formalModuleName;
    /**
     * 形式审查结果
     */     
    @Column(name = "AUTID_RESULT")
    private String autidResult;
    /**
     * 类型
     */     
    @Column(name = "TYPE_")
    private String type;
    /**
     * 排序
     */     
    @Column(name = "ORDER_NUMBER")
    private Long orderNumber;
    /**
     * 流程名称
     */     
    @Column(name = "FLOW_NAME")
    private String flowName;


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

    public String getFormalModuleName() {
        return formalModuleName;
    }

    public void setFormalModuleName(String formalModuleName) {
        this.formalModuleName = formalModuleName;
    }

    public String getAutidResult() {
        return autidResult;
    }

    public void setAutidResult(String autidResult) {
        this.autidResult = autidResult;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(Long orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getFlowName() {
        return flowName;
    }

    public void setFlowName(String flowName) {
        this.flowName = flowName;
    }

}

