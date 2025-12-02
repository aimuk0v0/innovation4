package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * <p>
 * Description:流程-所选专家关联表
 * </p>
 *
 * @author liZhiRong
 */
@Entity
@Table(name = "PROCESS_SELECTED_EXPERT")
public class ProcessSelectedExpert implements Serializable {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID")
    private Long id;
    /**
     * 流程ID
     */
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
     * 所选的专家数据ID
     */
    @Column(name = "SELECTED_EXPERT_ID")
    private Long selectedExpertId;
    /**
     * 排序
     */
    @Column(name = "NUM_ORDER")
    private Long numOrder;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProcessId() {
        return processId;
    }

    public void setProcessId(Long processId) {
        this.processId = processId;
    }

    public Long getSelectedExpertId() {
        return selectedExpertId;
    }

    public void setSelectedExpertId(Long selectedExpertId) {
        this.selectedExpertId = selectedExpertId;
    }

    public Long getNumOrder() {
        return numOrder;
    }

    public void setNumOrder(Long numOrder) {
        this.numOrder = numOrder;
    }
}
