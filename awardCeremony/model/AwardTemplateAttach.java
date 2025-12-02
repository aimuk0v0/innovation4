package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * 模版或者文件存放(AwardTemplateAttach)实体类
 *
 * @author lsl
 * @since 2024-11-27 10:01:28
 */

@Entity
@Table(name = "AWARD_TEMPLATE_ATTACH")
public class AwardTemplateAttach implements Serializable {
    private static final long serialVersionUID = -24689879388038983L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 文件模版类型
     */     
    @Column(name = "TYPE_")
    private String type_;
    /**
     * 附件id
     */     
    @Column(name = "ATTACH_ID")
    private String attachId;
    /**
     * 删除状态 1:正常  0:删除
     */     
    @Column(name = "DEL_STATUS")
    private Long delStatus;


    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public String getType_() {
        return type_;
    }

    public void setType_(String type_) {
        this.type_ = type_;
    }

    public String getAttachId() {
        return attachId;
    }

    public void setAttachId(String attachId) {
        this.attachId = attachId;
    }

    public Long getDelStatus() {
        return delStatus;
    }

    public void setDelStatus(Long delStatus) {
        this.delStatus = delStatus;
    }

}

