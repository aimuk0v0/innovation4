package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * Description:入选专家配置表
 * </p>
 *
 * @author liZhiRong
 */
@Entity
@Table(name = "SELECTED_EXPERT")
public class SelectedExpert implements Serializable {
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 专家名称
     */
    @Column(name = "EXPERT_NAME")
    private String expertName;
    /**
     * 修改时间
     */
    @Column(name = "MODIFICATION_TIME")
    private Date modificationTime;
    /**
     * 操作的人员账号
     */
    @Column(name = "MODIFY_NAME")
    private String modifyName;
    /**
     * 操作的人员名称
     */
    @Column(name = "MODIFY_CODE")
    private String modifyCode;
    /**
     * 操作记录
     */
    @Column(name = "OPERATION_RECORD")
    private String operationRecord;
    /**
     * 状态
     */
    @Column(name = "STATES")
    private String states;
    /**
     * 排序
     */
    @Column(name = "SORT_ORDER")
    private Long sortOrder;

    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public String getExpertName() {
        return expertName;
    }

    public void setExpertName(String expertName) {
        this.expertName = expertName;
    }

    public Date getModificationTime() {
        return modificationTime;
    }

    public void setModificationTime(Date modificationTime) {
        this.modificationTime = modificationTime;
    }

    public String getModifyName() {
        return modifyName;
    }

    public void setModifyName(String modifyName) {
        this.modifyName = modifyName;
    }

    public String getModifyCode() {
        return modifyCode;
    }

    public void setModifyCode(String modifyCode) {
        this.modifyCode = modifyCode;
    }

    public String getOperationRecord() {
        return operationRecord;
    }

    public void setOperationRecord(String operationRecord) {
        this.operationRecord = operationRecord;
    }

    public String getStates() {
        return states;
    }

    public void setStates(String states) {
        this.states = states;
    }

    public Long getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Long sortOrder) {
        this.sortOrder = sortOrder;
    }
}
