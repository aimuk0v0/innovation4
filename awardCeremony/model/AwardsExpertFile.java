package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import java.util.Date;
import java.io.Serializable;
import javax.persistence.*;

/**
 * 评价专家组上传附件关联表(AwardsExpertFile)实体类
 *
 * @author lsl
 * @since 2024-10-22 10:12:50
 */

@Entity
@Table(name = "AWARDS_EXPERT_FILE")
public class AwardsExpertFile implements Serializable {
    private static final long serialVersionUID = -33078528512683961L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id;
    /**
     * 评奖专家ID
     */
    @Column(name = "EXPERT_ID")
    private Long expertId;
    /**
     * 创建时间
     */
    @Column(name = "CREATE_TIME")
    private Date createTime;
    /**
     * 附件ID
     */
    @Column(name = "ATTACH_ID")
    private Long attachId;
    /**
     * 附件字段名
     */
    @Column(name = "FILE_NAME_")
    private String fileName;
    /**
     * 状态1为正常，2为删除
     */
    @Column(name = "STATES_")
    private String states;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getExpertId() {
        return expertId;
    }

    public void setExpertId(Long expertId) {
        this.expertId = expertId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Long getAttachId() {
        return attachId;
    }

    public void setAttachId(Long attachId) {
        this.attachId = attachId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getStates() {
        return states;
    }

    public void setStates(String states) {
        this.states = states;
    }
}

