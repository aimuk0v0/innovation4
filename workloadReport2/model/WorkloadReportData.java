package com.ultra.uflow.extend.innovatev4.workloadReport2.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * <p>
 * Description: 工作量上报批量上报发起入库表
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
@Entity
@Table(name = "WORKLOAD_REPORT_DATA")
public class WorkloadReportData implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID")
    private Long id;

    /**
     * 研发单位
     */
    @Column(name = "COMPANY")
    private String company;
    /**
     * 研发编码
     */
    @Column(name = "PROJECT_CODE")
    private String projectCode;
    /**
     * 项目名称
     */
    @Column(name = "PROJECT_NAME")
    private String projectName;
    /**
     * 计划人工费用
     */
    @Column(name = "PLAN_LABOUR")
    private String planLabour;
    /**
     * 剩余人工费用
     */
    @Column(name = "RESIDUE")
    private String residue;

    /**
     * 页面id
     */
    @Column(name = "PAGE_ID")
    private Long pageId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getProjectCode() {
        return projectCode;
    }

    public void setProjectCode(String projectCode) {
        this.projectCode = projectCode;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getPlanLabour() {
        return planLabour;
    }

    public void setPlanLabour(String planLabour) {
        this.planLabour = planLabour;
    }

    public String getResidue() {
        return residue;
    }

    public void setResidue(String residue) {
        this.residue = residue;
    }

    public Long getPageId() {
        return pageId;
    }

    public void setPageId(Long pageId) {
        this.pageId = pageId;
    }
}
