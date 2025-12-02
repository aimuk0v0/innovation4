package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;

import java.io.Serializable;

/**
 * (TaskCheckTable)实体类
 *
 * @author lsl
 * @since 2024-11-04 18:38:33
 */

@Entity
@Table(name = "TASK_CHECK_TABLE")
public class TaskCheckTable implements Serializable {
    private static final long serialVersionUID = -23209518471021540L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 流程id
     */     
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
     * 材料完备性审核内容类型
     */     
    @Column(name = "CONTENT_TYPE")
    private String contentType;
    /**
     * 审核结果
     */     
    @Column(name = "AUTID_RESULT")
    private String autidResult;
    /**
     * 审核说明
     */     
    @Column(name = "AUTID_EXPLAIN")
    private String autidExplain;
    /**
     * 类型(1: 材料完备性审核 2:材料内容及质量审核)
     */
    @Column(name = "TYPE_")
    private String type;

    /**
     * 排序
     */
    @Column(name = "ORDER_NUMBER")
    private Long orderNumber;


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
}

