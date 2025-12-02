package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import java.util.Date;
import java.io.Serializable;
import javax.persistence.*;

/**
 * 评奖专家信息扩展-证书相关信息表(AwardsExpertExtCert)实体类
 *
 * @author lsl
 * @since 2024-10-22 10:12:50
 */

@Entity
@Table(name = "AWARDS_EXPERT_EXT_CERT")
public class AwardsExpertExtCert implements Serializable {
    private static final long serialVersionUID = 953691691174976066L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 专家id
     */     
    @Column(name = "EXPERT_ID")
    private Long expertId;
    /**
     * 证书名称
     */     
    @Column(name = "CERTIFICATE_NAME")
    private String certificateName;
    /**
     * 证书编号
     */     
    @Column(name = "CERTIFICATE_NO")
    private String certificateNo;
    /**
     * 备注
     */     
    @Column(name = "REMARK_")
    private String remark_;
    /**
     * 排序
     */     
    @Column(name = "ORDERBY_")
    private Long orderby_;
    /**
     * 更新时间
     */     
    @Column(name = "UPDATE_TIME")
    private Date updateTime;


    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public Long getExpertId() {
        return expertId;
    }

    public void setExpertId(Long expertId) {
        this.expertId = expertId;
    }

    public String getCertificateName() {
        return certificateName;
    }

    public void setCertificateName(String certificateName) {
        this.certificateName = certificateName;
    }

    public String getCertificateNo() {
        return certificateNo;
    }

    public void setCertificateNo(String certificateNo) {
        this.certificateNo = certificateNo;
    }

    public String getRemark_() {
        return remark_;
    }

    public void setRemark_(String remark_) {
        this.remark_ = remark_;
    }

    public Long getOrderby_() {
        return orderby_;
    }

    public void setOrderby_(Long orderby_) {
        this.orderby_ = orderby_;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

}

