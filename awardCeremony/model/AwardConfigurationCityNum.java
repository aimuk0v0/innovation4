package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import java.io.Serializable;
import javax.persistence.*;

/**
 * 评奖配置-地市公司数量(AwardConfigurationCityNum)实体类
 *
 * @author lsl
 * @since 2024-10-23 15:54:32
 */

@Entity
@Table(name = "AWARD_CONFIGURATION_CITY_NUM")
public class AwardConfigurationCityNum implements Serializable {
    private static final long serialVersionUID = 506924617852894787L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 省分
     */     
    @Column(name = "PROVINCE")
    private String province;
    /**
     * 地市公司数量
     */     
    @Column(name = "CITY_NUMBER")
    private Long cityNumber;


    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public Long getCityNumber() {
        return cityNumber;
    }

    public void setCityNumber(Long cityNumber) {
        this.cityNumber = cityNumber;
    }

}

