package com.ultra.uflow.extend.innovatev4.innovateproject.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * 创新项目站址(InnovateSite)实体类
 *
 * @author lsl
 * @since 2025-08-06 14:13:08
 */

public class InnovateSiteUpdate implements Serializable {
    private static final long serialVersionUID = 992550072292679291L;
    /**
     * 主键ID
     */

    private Long id_;
    /**
     * 创新项目流程ID
     */
    private Long processId;
    /**
     * 站址类型
     */     

    private String siteType;
    /**
     * 站址编码
     */     

    private String siteNumber;
    /**
     * 站址预算(万元)
     */     

    private String requestId;


    /**
     * 删除状态
     */

    private String delStatus;

    /**
     * 创新项目流程ID(如果是项目变更流程会有)
     */

    private Long cxProcessId;

    /**
     * 创新项目流程站址ID(如果是项目变更流程会有)
     */

    private Long siteId;

    //站址状态
    private String siteStatus;

    private String changeStatus;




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

    public String getSiteStatus() {
        return siteStatus;
    }

    public void setSiteStatus(String siteStatus) {
        this.siteStatus = siteStatus;
    }

    public String getChangeStatus() {
        return changeStatus;
    }

    public void setChangeStatus(String changeStatus) {
        this.changeStatus = changeStatus;
    }
}

