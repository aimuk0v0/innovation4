package com.ultra.uflow.extend.innovatev4.workloadReport2.model;

import javax.persistence.*;
import java.util.Date;
import java.io.Serializable;

/**
 * (WorkloadReportCreateLog)实体类
 *
 * @author lsl
 * @since 2023-07-28 09:13:57
 */
@Entity
@Table(name = "WORKLOAD_REPORT_CREATE_LOG")
public class WorkloadReportCreateLog implements Serializable {
    private static final long serialVersionUID = -31381317592752378L;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID")
    private Long id;


    @Column(name = "CREATOR")
    private String creator;


    @Column(name = "CREATOR_NAME")
    private String creatorName;


    @Column(name = "WORKLOAD_PROCESS_ID")
    private Long workloadProcessId;


    @Column(name = "INNOVATE_PROCESS_ID")
    private Long innovateProcessId;


    @Column(name = "CX_PROJECT_CODE")
    private String cxProjectCode;


    @Column(name = "CREATE_")
    private Date create;


    @Column(name = "PAGE_ID")
    private Long pageId;




    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCreator() {
        return creator;
    }

    public void setCreator(String creator) {
        this.creator = creator;
    }

    public String getCreatorName() {
        return creatorName;
    }

    public void setCreatorName(String creatorName) {
        this.creatorName = creatorName;
    }

    public Long getWorkloadProcessId() {
        return workloadProcessId;
    }

    public void setWorkloadProcessId(Long workloadProcessId) {
        this.workloadProcessId = workloadProcessId;
    }

    public Long getInnovateProcessId() {
        return innovateProcessId;
    }

    public void setInnovateProcessId(Long innovateProcessId) {
        this.innovateProcessId = innovateProcessId;
    }

    public String getCxProjectCode() {
        return cxProjectCode;
    }

    public void setCxProjectCode(String cxProjectCode) {
        this.cxProjectCode = cxProjectCode;
    }

    public Date getCreate() {
        return create;
    }

    public void setCreate(Date create) {
        this.create = create;
    }

    public Long getPageId() {
        return pageId;
    }

    public void setPageId(Long pageId) {
        this.pageId = pageId;
    }

}
