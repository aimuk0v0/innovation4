package com.ultra.uflow.extend.innovatev4.workloadReport2.model;

import com.ultra.uflow.extend.innovatev4.importExcel.annotation.Excel;

import javax.persistence.*;
import java.io.Serializable;

/**
 * <p>
 * Description: 工作量上报批量上报导入模板表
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
 * 2023年 7月 25日   21:26         liuSL        1.1         To create
 * </p>
 * @see
 * @since
 */
public class WorkloadReportDataVo implements Serializable {
    /**
     * 研发编码
     */
    @Excel(columnName = "研发项目编码", columnIndex = 0)
    private String projectCode;


    public String getProjectCode() {
        return projectCode;
    }

    public void setProjectCode(String projectCode) {
        this.projectCode = projectCode;
    }


}
