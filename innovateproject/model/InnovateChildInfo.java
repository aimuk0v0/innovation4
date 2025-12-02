package com.ultra.uflow.extend.innovatev4.innovateproject.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * Description: 类名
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
 * 2022年 06 月 09日   21:26         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Entity
@Table(name = "INNOVATIVBUDGET_CHILD_INFO")
public class InnovateChildInfo implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    @Column(name = "PROCESS_ID")
    private Long  processId;
    @Column(name = "KEY_")
    private String key;
    @Column(name = "CREATOR_NAME")
    private String creatorName;
    @Column(name = "CREATOR")
    private String creator;
    @Column(name = "CREATOR_TEL")
    private String creatorTel;
    @Column(name = "CREATOR_EMAIL")
    private String creatorEmail;
    @Column(name = "PROVINCE")
    private String province;
    @Column(name = "CITY")
    private String city;
    @Column(name = "CREATE_DATE")
    private Date createDate;
    @Column(name = "PRIMARY_PROCESSID")
    private Long primaryProcessId;//主流程
    @Column(name = "PRIMARY_KEY")
    private String primaryKey;//主流程key
    @Column(name = "STATUS")
    private String status;
    @Column(name = "PLANSTART_TIME")
    private Date planStartTime;
    @Column(name = "PLANEND_TIME")
    private Date planEndTime;
    @Column(name = "CURRENT_LINK")
    private String currentLink;//当前环节
    @Column(name = "CURRENT_EXCUTEMAN")
    private String currentExcuteMan;//当前执行人
    @Column(name = "CURRENT_EXCUTECYCLE")
    private String planExcuteCycle;
    @Column(name = "TITLE")
    private String title;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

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

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getCreatorName() {
        return creatorName;
    }

    public void setCreatorName(String creatorName) {
        this.creatorName = creatorName;
    }

    public String getCreator() {
        return creator;
    }

    public void setCreator(String creator) {
        this.creator = creator;
    }

    public String getCreatorTel() {
        return creatorTel;
    }

    public void setCreatorTel(String creatorTel) {
        this.creatorTel = creatorTel;
    }

    public String getCreatorEmail() {
        return creatorEmail;
    }

    public void setCreatorEmail(String creatorEmail) {
        this.creatorEmail = creatorEmail;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public Long getPrimaryProcessId() {
        return primaryProcessId;
    }

    public void setPrimaryProcessId(Long primaryProcessId) {
        this.primaryProcessId = primaryProcessId;
    }

    public String getPrimaryKey() {
        return primaryKey;
    }

    public void setPrimaryKey(String primaryKey) {
        this.primaryKey = primaryKey;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getPlanStartTime() {
        return planStartTime;
    }

    public void setPlanStartTime(Date planStartTime) {
        this.planStartTime = planStartTime;
    }

    public Date getPlanEndTime() {
        return planEndTime;
    }

    public void setPlanEndTime(Date planEndTime) {
        this.planEndTime = planEndTime;
    }

    public String getCurrentLink() {
        return currentLink;
    }

    public void setCurrentLink(String currentLink) {
        this.currentLink = currentLink;
    }

    public String getCurrentExcuteMan() {
        return currentExcuteMan;
    }

    public void setCurrentExcuteMan(String currentExcuteMan) {
        this.currentExcuteMan = currentExcuteMan;
    }

    public String getPlanExcuteCycle() {
        return planExcuteCycle;
    }

    public void setPlanExcuteCycle(String planExcuteCycle) {
        this.planExcuteCycle = planExcuteCycle;
    }
}
