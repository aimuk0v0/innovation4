package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * Description:操作总工明细日志记录表
 * </p>
 *
 * @author liZhiRong
 */
@Entity
@Table(name = "CHIEF_ENGINEER_DETAILSLOG")
public class ChiefEngineerDetailsLog implements Serializable {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID")
    private Long id;
    /**
     * 总工姓名
     */
    @Column(name = "CHIEF_ENGINEER_NAME")
    private String chiefEngineerName;
    /**
     * 总工账号
     */
    @Column(name = "CHIEF_ENGINEER_CODE")
    private String chiefEngineerCode;
    /**
     * 操作时间
     */
    @Column(name = "MODIFICATION_TIME")
    private Date modificationTime;
    /**
     * 操作人姓名
     */
    @Column(name = "MODIFY_NAME")
    private String modifyName;
    /**
     * 操作人账号
     */
    @Column(name = "MODIFY_CODE")
    private String modifyCode;
    /**
     * 操作内容
     */
    @Column(name = "OPERATION_RECORD")
    private String operationRecord;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getChiefEngineerName() {
        return chiefEngineerName;
    }

    public void setChiefEngineerName(String chiefEngineerName) {
        this.chiefEngineerName = chiefEngineerName;
    }

    public String getChiefEngineerCode() {
        return chiefEngineerCode;
    }

    public void setChiefEngineerCode(String chiefEngineerCode) {
        this.chiefEngineerCode = chiefEngineerCode;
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
}
