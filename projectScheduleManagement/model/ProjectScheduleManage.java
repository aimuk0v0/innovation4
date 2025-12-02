package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
@Entity
@Table(name = "PROJECT_SCHEDULE_MANAGE")
public class ProjectScheduleManage implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;//主键ID
    @Column(name = "PROCESS_ID")
    private Long  processId;//流程ID

    @Column(name = "FLOW_TYPE")
    private String flowType;//所属流程
    @Column(name = "IS_IT_COMPLETED")
    private String isItCompleted;//是否完成(通用)
    @Column(name = "APPROVAL_KEY")
    private String approvalKey;//审核编号(通用)
    @Column(name = "APPROVAL_SCHEDULE")
    private String approvalSchedule;//审批进度(通用)
    @Column(name = "PROCESSING_STEPS")
    private String processingSteps;//处理环节(通用)
    @Column(name = "PROCESSING_PERSONNEL")
    private String processingPersonnel;//处理人(通用)
    @Column(name = "PROGRESS_SITUATION")
    private String progressSituation;//进展情况(通用)
    @Column(name = "PLAN_DATE")
    private Date planDate;//计划完成日期(通用)
    @Column(name = "ANTUAL_END_DATE")
    private Date antualEndDate;//实际完成日期(通用)
    @Column(name = "REVIEWED_APPROVED_DATE")
    private Date reviewedApprovedDate;//技术规范书评审通过日期
    @Column(name = "FORCED_SHUTDOWN")
    private String forcedShutdown;//强制关闭(强制关闭了的赋值1，正常关闭赋值0)
    @Column(name = "CX_PROCESS_ID")
    private String cxProcessId;//创新项目流程ID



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

    public String getFlowType() {
        return flowType;
    }

    public void setFlowType(String flowType) {
        this.flowType = flowType;
    }

    public String getIsItCompleted() {
        return isItCompleted;
    }

    public void setIsItCompleted(String isItCompleted) {
        this.isItCompleted = isItCompleted;
    }

    public String getApprovalKey() {
        return approvalKey;
    }

    public void setApprovalKey(String approvalKey) {
        this.approvalKey = approvalKey;
    }

    public String getApprovalSchedule() {
        return approvalSchedule;
    }

    public void setApprovalSchedule(String approvalSchedule) {
        this.approvalSchedule = approvalSchedule;
    }

    public String getProcessingSteps() {
        return processingSteps;
    }

    public void setProcessingSteps(String processingSteps) {
        this.processingSteps = processingSteps;
    }

    public String getProcessingPersonnel() {
        return processingPersonnel;
    }

    public void setProcessingPersonnel(String processingPersonnel) {
        this.processingPersonnel = processingPersonnel;
    }

    public String getProgressSituation() {
        return progressSituation;
    }

    public void setProgressSituation(String progressSituation) {
        this.progressSituation = progressSituation;
    }

    public Date getPlanDate() {
        return planDate;
    }

    public void setPlanDate(Date planDate) {
        this.planDate = planDate;
    }

    public Date getAntualEndDate() {
        return antualEndDate;
    }

    public void setAntualEndDate(Date antualEndDate) {
        this.antualEndDate = antualEndDate;
    }

    public Date getReviewedApprovedDate() {
        return reviewedApprovedDate;
    }

    public void setReviewedApprovedDate(Date reviewedApprovedDate) {
        this.reviewedApprovedDate = reviewedApprovedDate;
    }

    public String getForcedShutdown() {
        return forcedShutdown;
    }

    public void setForcedShutdown(String forcedShutdown) {
        this.forcedShutdown = forcedShutdown;
    }

    public String getCxProcessId() {
        return cxProcessId;
    }

    public void setCxProcessId(String cxProcessId) {
        this.cxProcessId = cxProcessId;
    }


}
