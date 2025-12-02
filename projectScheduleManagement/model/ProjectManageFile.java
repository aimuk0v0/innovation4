package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model;

import com.ultra.uflow.module.file.model.Attach;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "PROJECT_MANAGE_FILE")
public class ProjectManageFile implements Serializable {
    private Long id;
    private Long processId;//流程ID
    private Long serialNum;//序号
    private String attachType;//附件类型
    private String fileName;//附件字段名
    private Long attachId;//附件ID
    private String attachName;//附件名称
    private String uploadStaffName;//上传人
    private Long taskId;//任务ID
    private String taskName;//任务名称
    private String status;//状态1为正常，2为删除
    private Attach attach;

    @Id
    @Column(name = "ID_")
    @GeneratedValue(strategy = GenerationType.AUTO)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Column(name = "PROCESS_ID")
    public Long getProcessId() {
        return processId;
    }

    public void setProcessId(Long processId) {
        this.processId = processId;
    }

    @Column(name = "SERIAL_NUM")
    public Long getSerialNum() {
        return serialNum;
    }

    public void setSerialNum(Long serialNum) {
        this.serialNum = serialNum;
    }

    @Column(name = "ATTACH_TYPE")
    public String getAttachType() {
        return attachType;
    }

    public void setAttachType(String attachType) {
        this.attachType = attachType;
    }

    @Column(name = "FILE_NAME")
    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    @Column(name = "ATTACH_ID")
    public Long getAttachId() {
        return attachId;
    }

    public void setAttachId(Long attachId) {
        this.attachId = attachId;
    }

    @Column(name = "ATTACH_NAME")
    public String getAttachName() {
        return attachName;
    }

    public void setAttachName(String attachName) {
        this.attachName = attachName;
    }

    @Column(name = "UPLOAD_STAFF_NAME")
    public String getUploadStaffName() {
        return uploadStaffName;
    }

    public void setUploadStaffName(String uploadStaffName) {
        this.uploadStaffName = uploadStaffName;
    }

    @Column(name = "TASK_ID")
    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    @Column(name = "TASK_NAME")
    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    @Column(name = "STATUS_")
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ATTACH_ID", insertable = false, updatable = false)
    public Attach getAttach() {
        return attach;
    }

    public void setAttach(Attach attach) {
        this.attach = attach;
    }
}
