package com.ultra.uflow.extend.innovatev4.workloadreport.model;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * 工作量上报流程，自定义组件数据表
 * @author huangchunmiao
 *
 */

@Entity
@Table(name = "INNOVATE_WORKLOAD_REPORT")
public class InnovateWorkloadReport implements Serializable{
	private Long id;
	private Long processId;
	private String projectName;
	private String projectCode;
	private String projectLevel;
	private String staffName;
	private String staffName_;
	private String staffAccount;
	private String reportMonth;
	private String workload;
	private String projectContent;
	private String remarks;
	private String major;
	private Long projectProcssId;
	
	
	@Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	@Column(name = "PROCSS_")
	public Long getProcessId() {
		return processId;
	}
	
	public void setProcessId(Long processId) {
		this.processId = processId;
	}
	@Column(name = "PROJECT_NAME")
	public String getProjectName() {
		return projectName;
	}
	public void setProjectName(String projectName) {
		this.projectName = projectName;
	}
	@Column(name = "PROJECT_CODE")
	public String getProjectCode() {
		return projectCode;
	}
	public void setProjectCode(String projectCode) {
		this.projectCode = projectCode;
	}
	@Column(name = "PROJECT_LEVEL")
	public String getProjectLevel() {
		return projectLevel;
	}
	public void setProjectLevel(String projectLevel) {
		this.projectLevel = projectLevel;
	}
	@Column(name = "STAFF_NAME")
	public String getStaffName() {
		return staffName;
	}
	public void setStaffName(String staffName) {
		this.staffName = staffName;
	}
	@Column(name = "STAFF_NAME_")
	public String getStaffName_() {
		return staffName_;
	}
	public void setStaffName_(String staffName_) {
		this.staffName_ = staffName_;
	}
	@Column(name = "STAFF_ACCOUNT")
	public String getStaffAccount() {
		return staffAccount;
	}
	public void setStaffAccount(String staffAccount) {
		this.staffAccount = staffAccount;
	}
	@Column(name = "REPORT_MONTH")
	public String getReportMonth() {
		return reportMonth;
	}
	public void setReportMonth(String reportMonth) {
		this.reportMonth = reportMonth;
	}
	@Column(name = "WORKLOAD")
	public String getWorkload() {
		return workload;
	}
	public void setWorkload(String workload) {
		this.workload = workload;
	}
	@Column(name = "PROJECT_CONTENT")
	public String getProjectContent() {
		return projectContent;
	}
	public void setProjectContent(String projectContent) {
		this.projectContent = projectContent;
	}
	@Column(name = "REMARKS")
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	@Column(name = "PROJECT_PROCSS_")
	public Long getProjectProcssId() {
		return projectProcssId;
	}
	public void setProjectProcssId(Long projectProcssId) {
		this.projectProcssId = projectProcssId;
	}
	@Column(name = "MAJOR_")
	public String getMajor() {
		return major;
	}

	public void setMajor(String major) {
		this.major = major;
	}
}
