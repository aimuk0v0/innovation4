package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * <p>
 * Description:技术规范书进度填报任务流程-采购需求编号组件表
 * </p>
 *
 * @author liZhiRong
 */
@Entity
@Table(name = "TECHNICAL_DEMAND_NUMBER")
public class TechnicalDemandNumber implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;//主键ID
    @Column(name = "PROCESS_ID")
    private Long  processId;//流程ID
    @Column(name = "DEMAND_NUMBER")
    private String demandNumber;//需求编号

    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public Long getProcessId() {
        return processId;
    }

    public void setProcessId(Long processId) {
        this.processId = processId;
    }

    public String getDemandNumber() {
        return demandNumber;
    }

    public void setDemandNumber(String demandNumber) {
        this.demandNumber = demandNumber;
    }
}
