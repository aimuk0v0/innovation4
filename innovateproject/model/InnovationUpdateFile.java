package com.ultra.uflow.extend.innovatev4.innovateproject.model;

import javax.persistence.*;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.io.Serializable;

/**
 * (InnovationUpdateFile)实体类
 *
 * @author makejava
 * @since 2025-08-11 09:53:35
 */

@Entity
@Table(name = "INNOVATION_UPDATE_FILE")
public class InnovationUpdateFile implements Serializable {
    private static final long serialVersionUID = 168317199752950019L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id;
    /**
     * 附件ID
     */     
    @Column(name = "ATTACH_ID")
    private Long attachId;
    /**
     * 流程ID
     */     
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
     * 状态
     */     
    @Column(name = "STATUS")
    private String status;

    /**
     * 创新流程ID
     */
    @Column(name = "CX_PROCESS_ID")
    private Long cxProcessId;

    /**
     * 删除状态
     */
    @Column(name = "DELETE_STATUS")
    private String deleteStatus;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAttachId() {
        return attachId;
    }

    public void setAttachId(Long attachId) {
        this.attachId = attachId;
    }

    public Long getProcessId() {
        return processId;
    }

    public void setProcessId(Long processId) {
        this.processId = processId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getCxProcessId() {
        return cxProcessId;
    }

    public void setCxProcessId(Long cxProcessId) {
        this.cxProcessId = cxProcessId;
    }

    public String getDeleteStatus() {
        return deleteStatus;
    }

    public void setDeleteStatus(String deleteStatus) {
        this.deleteStatus = deleteStatus;
    }
}

