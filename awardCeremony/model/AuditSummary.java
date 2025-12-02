package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * Description:审核汇总表
 * </p>
 *
 * @author liZhiRong
 */
@Entity
@Table(name = "AUDIT_SUMMARY_TABLE")
public class AuditSummary implements Serializable {
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 流程ID
     */
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
     * 父流程ID
     */
    @Column(name = "P_PROCESS_ID")
    private Long pProcessId;
    /**
     * 接口人/申报人账号
     */
    @Column(name = "INTERFACE_APPLICANT_PERSON")
    private String interfaceApplicantPerson;
    /**
     * 接口人/申报人姓名
     */
    @Column(name = "INTERFACE_APPLICANT_NAME")
    private String interfaceApplicantPersonName;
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
     * 子流程名称
     */
    @Column(name = "SON_FLOW_TYPE")
    private String sonFlowType;
    /**
     * 任务派发时间
     */
    @Column(name = "CREATE_TIME")
    private Date createTime;
    /**
     * 状态(派发状态/申报状态)
     */
    @Column(name = "STATUS")
    private String status;
    /**
     * 接口人审核状态
     */
    @Column(name = "SH_STATUS")
    private String shStatus;
    /**
     * 接口人审核结果
     */
    @Column(name = "SH_RESULT")
    private String shResult;
    /**
     * 顺序
     */
    @Column(name = "NUM")
    private Long num;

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

    public Long getpProcessId() {
        return pProcessId;
    }

    public void setpProcessId(Long pProcessId) {
        this.pProcessId = pProcessId;
    }

    public String getInterfaceApplicantPerson() {
        return interfaceApplicantPerson;
    }

    public void setInterfaceApplicantPerson(String interfaceApplicantPerson) {
        this.interfaceApplicantPerson = interfaceApplicantPerson;
    }

    public String getInterfaceApplicantPersonName() {
        return interfaceApplicantPersonName;
    }

    public void setInterfaceApplicantPersonName(String interfaceApplicantPersonName) {
        this.interfaceApplicantPersonName = interfaceApplicantPersonName;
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

    public String getSonFlowType() {
        return sonFlowType;
    }

    public void setSonFlowType(String sonFlowType) {
        this.sonFlowType = sonFlowType;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getShStatus() {
        return shStatus;
    }

    public void setShStatus(String shStatus) {
        this.shStatus = shStatus;
    }

    public String getShResult() {
        return shResult;
    }

    public void setShResult(String shResult) {
        this.shResult = shResult;
    }

    public Long getNum() {
        return num;
    }

    public void setNum(Long num) {
        this.num = num;
    }
}
