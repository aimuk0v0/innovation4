package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.util.Date;
import java.io.Serializable;
import javax.persistence.*;

/**
 * 研发项目清单组件表(ReserchProjectList)实体类
 *
 * @author makejava
 * @since 2024-11-15 15:03:57
 */

@Entity
@Table(name = "RESERCH_PROJECT_LIST")
public class ReserchProjectList implements Serializable {
    private static final long serialVersionUID = -32862704123595077L;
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
     * 创新项目流程id
     */     
    @Column(name = "CX_PROCESS_ID")
    private Long cxProcessId;
    /**
     * 研发项目名称
     */     
    @Column(name = "PROJECT_NAME")
    private String projectName;
    /**
     * 预算编码
     */     
    @Column(name = "BUDGETCODING")
    private String budgetcoding;
    /**
     * 建设单位id
     */     
    @Column(name = "CREATE_UNIT_ID")
    private String createUnitId;
    /**
     * 建设单位
     */     
    @Column(name = "CREATE_UNIT")
    private String createUnit;
    /**
     * 清单内外
     */     
    @Column(name = "LIST_OUT_IN")
    private String listOutIn;
    /**
     * 立项批复时间
     */     
    @Column(name = "APPROVAL_TIME")
    private Date approvalTime;
    /**
     * 项目实际完成时间
     */     
    @Column(name = "PROJECT_REAL_FINISH_TIME")
    private Date projectRealFinishTime;

    /**
     * 附件ID--申报
     */
    @Column(name = "FILE_LINK_ID_SB")
    private String fileLinkIdSB;

    /**
     * 附件ID--立项
     */
    @Column(name = "FILE_LINK_ID_LX")
    private String fileLinkIdLX;


    /**
     * 附件ID--结项
     */
    @Column(name = "FILE_LINK_ID_JX")
    private String fileLinkIdJX;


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

    public Long getCxProcessId() {
        return cxProcessId;
    }

    public void setCxProcessId(Long cxProcessId) {
        this.cxProcessId = cxProcessId;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getBudgetcoding() {
        return budgetcoding;
    }

    public void setBudgetcoding(String budgetcoding) {
        this.budgetcoding = budgetcoding;
    }

    public String getCreateUnitId() {
        return createUnitId;
    }

    public void setCreateUnitId(String createUnitId) {
        this.createUnitId = createUnitId;
    }

    public String getCreateUnit() {
        return createUnit;
    }

    public void setCreateUnit(String createUnit) {
        this.createUnit = createUnit;
    }

    public String getListOutIn() {
        return listOutIn;
    }

    public void setListOutIn(String listOutIn) {
        this.listOutIn = listOutIn;
    }

    public Date getApprovalTime() {
        return approvalTime;
    }

    public void setApprovalTime(Date approvalTime) {
        this.approvalTime = approvalTime;
    }

    public Date getProjectRealFinishTime() {
        return projectRealFinishTime;
    }

    public void setProjectRealFinishTime(Date projectRealFinishTime) {
        this.projectRealFinishTime = projectRealFinishTime;
    }

    public String getFileLinkIdSB() {
        return fileLinkIdSB;
    }

    public void setFileLinkIdSB(String fileLinkIdSB) {
        this.fileLinkIdSB = fileLinkIdSB;
    }

    public String getFileLinkIdLX() {
        return fileLinkIdLX;
    }

    public void setFileLinkIdLX(String fileLinkIdLX) {
        this.fileLinkIdLX = fileLinkIdLX;
    }

    public String getFileLinkIdJX() {
        return fileLinkIdJX;
    }

    public void setFileLinkIdJX(String fileLinkIdJX) {
        this.fileLinkIdJX = fileLinkIdJX;
    }
}

