package com.ultra.uflow.extend.innovatev4.innovateproject.model;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 创新项目站址(InnovateSite)实体类
 *
 * @author lsl
 * @since 2025-08-06 14:13:08
 */

@Entity
@Table(name = "INNOVATE_SITE")
public class InnovateSite implements Serializable {
    private static final long serialVersionUID = 992550072292679291L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 创新项目流程ID
     */     
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
     * 站址类型
     */     
    @Column(name = "SITE_TYPE")
    private String siteType;
    /**
     * 站址编码
     */     
    @Column(name = "SITE_NUMBER")
    private String siteNumber;
    /**
     * 站址预算(万元)
     */     
    @Column(name = "REQUEST_ID")
    private String requestId;


    /**
     * 删除状态
     */
    @Column(name = "DEL_STATUS")
    private String delStatus;


    /**
     * 创新项目流程ID(如果是项目变更流程会有)
     */
    @Column(name = "CX_PROCESS_ID")
    private Long cxProcessId;

    /**
     * 创新项目流程站址ID(如果是项目变更流程会有)
     */
    @Column(name = "SITE_ID")
    private Long siteId;

    /**
     * 初始状态
     */
    @Column(name = "FIRST_STATUS")
    private String firstStatus;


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

    public String getSiteType() {
        return siteType;
    }

    public void setSiteType(String siteType) {
        this.siteType = siteType;
    }

    public String getSiteNumber() {
        return siteNumber;
    }

    public void setSiteNumber(String siteNumber) {
        this.siteNumber = siteNumber;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getDelStatus() {
        return delStatus;
    }

    public void setDelStatus(String delStatus) {
        this.delStatus = delStatus;
    }

    public Long getCxProcessId() {
        return cxProcessId;
    }

    public void setCxProcessId(Long cxProcessId) {
        this.cxProcessId = cxProcessId;
    }

    public Long getSiteId() {
        return siteId;
    }

    public void setSiteId(Long siteId) {
        this.siteId = siteId;
    }

    public String getFirstStatus() {
        return firstStatus;
    }

    public void setFirstStatus(String firstStatus) {
        this.firstStatus = firstStatus;
    }
}

