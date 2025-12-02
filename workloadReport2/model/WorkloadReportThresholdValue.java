package com.ultra.uflow.extend.innovatev4.workloadReport2.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * Description: 工作量上报阈值表
 * </p>
 *
 * @author LiuSL
 *
 *
 * <p>
 * History:
 * <p>
 * Date                         Author            Description
 * ---------------------------------------------------------------------------------
 * 2023年 5月 05日   21:26         liuSL        1.1         To create
 * </p>
 * @see
 * @since
 */
@Entity
@Table(name = "WORKLOAD_THRESHOLD_VALUE")
public class WorkloadReportThresholdValue implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 年份
     */
    @Column(name = "YEAR_")
    private String  year;
    /**
     * 月份
     */
    @Column(name = "MONTH_")
    private String month;
    /**
     * 阈值
     */
    @Column(name = "VALUE_")
    private String value;
    /**
     * 删除标志
     */
    @Column(name = "IS_DELETE")
    private Long isDelete;

    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public Long getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(Long isDelete) {
        this.isDelete = isDelete;
    }
}
