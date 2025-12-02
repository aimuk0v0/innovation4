package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * 资格审查表(EligibilityReviewSituation)实体类
 *
 * @author lsl
 * @since 2025-01-13 09:39:34
 */

@Entity
@Table(name = "ELIGIBILITY_REVIEW_SITUATION")
public class EligibilityReviewSituation implements Serializable {
    private static final long serialVersionUID = -92969081881101878L;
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
     * 资格审查维度
     */     
    @Column(name = "CONTENT_TYPE")
    private String contentType;
    /**
     * 专家审查结果
     */     
    @Column(name = "AUTID_RESULT")
    private String autidResult;
    /**
     * 形式审查说明
     */     
    @Column(name = "AUTID_EXPLAIN")
    private String autidExplain;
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
     * 流程类型
     */     
    @Column(name = "FLOW_NAME")
    private String flowName;

    /**
     * 表格标题
     */
    @Column(name = "TITLE_")
    private String title;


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

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getAutidResult() {
        return autidResult;
    }

    public void setAutidResult(String autidResult) {
        this.autidResult = autidResult;
    }

    public String getAutidExplain() {
        return autidExplain;
    }

    public void setAutidExplain(String autidExplain) {
        this.autidExplain = autidExplain;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}

