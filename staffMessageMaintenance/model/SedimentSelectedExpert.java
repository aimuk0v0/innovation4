package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
@Entity
@Table(name = "SEDIMENT_SELECTED_EXPERT")
public class SedimentSelectedExpert implements Serializable {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID")
    private Long id;
    /**
     * 总工账号
     */
    @Column(name = "STAFF_CODE")
    private String staffCode;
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

    public String getStaffCode() {
        return staffCode;
    }

    public void setStaffCode(String staffCode) {
        this.staffCode = staffCode;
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
