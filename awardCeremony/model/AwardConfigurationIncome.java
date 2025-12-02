package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import java.io.Serializable;
import java.math.BigDecimal;
import javax.persistence.*;

/**
 * 评奖配置-在职员工数,上年营业收入配置(AwardConfigurationIncome)实体类
 *
 * @author lsl
 * @since 2024-10-23 15:54:31
 */

@Entity
@Table(name = "AWARD_CONFIGURATION_INCOME")
public class AwardConfigurationIncome implements Serializable {
    private static final long serialVersionUID = -25238188920077899L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 在职员工数
     */     
    @Column(name = "JOB_NUMBER")
    private Long jobNumber;
    /**
     * 上年营业收入
     */     
    @Column(name = "YESTERYEAR_TURNOVER")
    private BigDecimal yesteryearTurnover;

    /**
     * 省份
     */
    @Column(name = "PROVINCE")
    private String province;


    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public Long getJobNumber() {
        return jobNumber;
    }

    public void setJobNumber(Long jobNumber) {
        this.jobNumber = jobNumber;
    }

    public BigDecimal getYesteryearTurnover() {
        return yesteryearTurnover;
    }

    public void setYesteryearTurnover(BigDecimal yesteryearTurnover) {
        this.yesteryearTurnover = yesteryearTurnover;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }
}

