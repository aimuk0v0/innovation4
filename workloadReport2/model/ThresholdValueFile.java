package com.ultra.uflow.extend.innovatev4.workloadReport2.model;

import com.ultra.uflow.module.file.model.Attach;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "THRESHOLD_VALUE_FILE")
public class ThresholdValueFile implements Serializable {
    private Long id;
    private String fileName;//附件字段名
    private Long attachId;//附件ID
    private String attachName;//附件名称
    private String uploadStaffAccount;//上传人账号
    private String uploadStaffName;//上传人姓名
    private Date createTime;//上传时间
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

    @Column(name = "UPLOAD_STAFF_ACCOUNT")
    public String getUploadStaffAccount() {
        return uploadStaffAccount;
    }

    public void setUploadStaffAccount(String uploadStaffAccount) {
        this.uploadStaffAccount = uploadStaffAccount;
    }

    @Column(name = "UPLOAD_STAFF_NAME")
    public String getUploadStaffName() {
        return uploadStaffName;
    }

    public void setUploadStaffName(String uploadStaffName) {
        this.uploadStaffName = uploadStaffName;
    }

    @Column(name = "CREATE_TIME")
    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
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
