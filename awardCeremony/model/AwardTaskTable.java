package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * @author lizhancheng
 * @date 2024 11 15 下午 01:56
 */
@Entity
@Table(name = "AWARD_TASK_TABLE")
public class AwardTaskTable implements Serializable {


    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id;
    /**
     * 流程ID
     */
    @Column(name = "PROCESS_ID")
    private Long processId;

    /**
     * 附件字段名
     */
    @Column(name = "FILE_TYPE")
    private String fileType;
    /**
     * 附件ID
     */
    @Column(name = "FILE_LINK_ID")
    private String fileLinkId;
    /**
     * 上传人
     */
    @Column(name = "UPLOADER")
    private String uploader;
    /**
     * 上传时间
     */
    @Column(name = "UPLOAD_TIME")
    private Date uploaderTime;

    /**
     * 上传环节
     */
    @Column(name = "UPLOAD_LINK")
    private String uploaderLink;

    public String getAttachId() {
        return attachId;
    }
    public void setAttachId(String attachId) {
        this.attachId = attachId;
    }
    @Column(name = "ATTACH_ID_",insertable = false,updatable = false)
    private String attachId;

    public String getAttachmentName() {
        return attachmentName;
    }

    public void setAttachmentName(String attachmentName) {
        this.attachmentName = attachmentName;
    }

    /**
     * 文件名
     */
    @Column(name = "ATTACHMENT_NAME")
    private String attachmentName;

    /**
     * 附件类型(是否发起环节上传的文件)
     */
    @Column(name = "TYPE_")
    private String type;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProcessId() {
        return processId;
    }

    public void setProcessId(Long processId) {
        this.processId = processId;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public String getFileLinkId() {
        return fileLinkId;
    }

    public void setFileLinkId(String fileLinkId) {
        this.fileLinkId = fileLinkId;
    }

    public String getUploader() {
        return uploader;
    }

    public void setUploader(String uploader) {
        this.uploader = uploader;
    }

    public Date getUploaderTime() {
        return uploaderTime;
    }

    public void setUploaderTime(Date uploaderTime) {
        this.uploaderTime = uploaderTime;
    }

    public String getUploaderLink() {
        return uploaderLink;
    }

    public void setUploaderLink(String uploaderLink) {
        this.uploaderLink = uploaderLink;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
