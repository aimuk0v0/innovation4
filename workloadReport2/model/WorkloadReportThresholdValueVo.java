package com.ultra.uflow.extend.innovatev4.workloadReport2.model;

import com.ultra.uflow.extend.innovatev4.importExcel.annotation.Excel;

import javax.persistence.*;
import java.io.Serializable;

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

public class WorkloadReportThresholdValueVo  {

    /**
     * 年份
     */
    @Excel(columnName = "年份", columnIndex = 0)
    private String  year;
    /**
     * 月份
     */
    @Excel(columnName = "月份", columnIndex = 1)
    private String month;
    /**
     * 阈值
     */
    @Excel(columnName = "工作量阈值", columnIndex = 2)
    private String value;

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
}
