package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * 评奖配置-截止时间
 *
 * @author lsl
 * @since 2024-10-23 15:54:32
 */

@Entity
@Table(name = "AWARD_CONFIGURATION_PATENT")
public class AwardConfigurationPatent implements Serializable {
    private static final long serialVersionUID = 506924617852895787L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 截止时间
     */     
    @Column(name = "PATENT_DATE")
    private Date patentDate;
    /**
     * 年份
     */     
    @Column(name = "PATENT_YEAR")
    private String patentYear;

    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public Date getPatentDate() {
        return patentDate;
    }

    public void setPatentDate(Date patentDate) {
        this.patentDate = patentDate;
    }

    public String getPatentYear() {
        return patentYear;
    }

    public void setPatentYear(String patentYear) {
        this.patentYear = patentYear;
    }
}

