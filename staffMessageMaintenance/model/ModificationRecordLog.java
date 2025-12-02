package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
@Entity
@Table(name = "MODIFICATION_RECORD_LOG")
public class ModificationRecordLog implements Serializable {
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
    @Column(name = "CHIEF_ENGINEER_CODE")
    private String chiefEngineerCode;
    /**
     * 流程ID
     */
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
     * 时间
     */
    @Column(name = "INSERT_TIME")
    private Date insertTime;
    /**
     * 处理人账号
     */
    @Column(name = "HANDLER_ACCOUNT")
    private String handlerAccount;
    /**
     * 处理人姓名
     */
    @Column(name = "HANDLER_NAME")
    private String handlerName;
    /**
     * 涉及模块
     */
    @Column(name = "INVOLVING_MODULES")
    private String involvingModules;
    /**
     * 变更动作
     */
    @Column(name = "MODIFY_ACTION")
    private String modifyAction;
    /**
     * 变更字段/内容
     */
    @Column(name = "MODIFY_CONTENT")
    private String modifyContent;
    /**
     * 原始值
     */
    @Column(name = "OLD_VALUE")
    private String oldValue;
    /**
     * 新值
     */
    @Column(name = "NEW_VALUE")
    private String newValue;
    /**
     * 当前状态
     */
    @Column(name = "CURRENT_STATE")
    private String currentState;
    /**
     * 是否删除
     */
    @Column(name = "IS_DELETE")
    private Long isDelete;
    /**
     * 显示的时间
     */
    @Column(name = "INSERT_TIME_STRING")
    private String insertTimeString;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getChiefEngineerCode() {
        return chiefEngineerCode;
    }

    public void setChiefEngineerCode(String chiefEngineerCode) {
        this.chiefEngineerCode = chiefEngineerCode;
    }

    public Long getProcessId() {
        return processId;
    }

    public void setProcessId(Long processId) {
        this.processId = processId;
    }

    public Date getInsertTime() {
        return insertTime;
    }

    public void setInsertTime(Date insertTime) {
        this.insertTime = insertTime;
    }

    public String getHandlerAccount() {
        return handlerAccount;
    }

    public void setHandlerAccount(String handlerAccount) {
        this.handlerAccount = handlerAccount;
    }

    public String getHandlerName() {
        return handlerName;
    }

    public void setHandlerName(String handlerName) {
        this.handlerName = handlerName;
    }

    public String getInvolvingModules() {
        return involvingModules;
    }

    public void setInvolvingModules(String involvingModules) {
        this.involvingModules = involvingModules;
    }

    public String getModifyAction() {
        return modifyAction;
    }

    public void setModifyAction(String modifyAction) {
        this.modifyAction = modifyAction;
    }

    public String getModifyContent() {
        return modifyContent;
    }

    public void setModifyContent(String modifyContent) {
        this.modifyContent = modifyContent;
    }

    public String getOldValue() {
        return oldValue;
    }

    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    public String getCurrentState() {
        return currentState;
    }

    public void setCurrentState(String currentState) {
        this.currentState = currentState;
    }

    public Long getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(Long isDelete) {
        this.isDelete = isDelete;
    }

    public String getInsertTimeString() {
        return insertTimeString;
    }

    public void setInsertTimeString(String insertTimeString) {
        this.insertTimeString = insertTimeString;
    }
}
