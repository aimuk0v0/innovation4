package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * Description:总工明细表
 * </p>
 *
 * @author liZhiRong
 */
@Entity
@Table(name = "CHIEF_ENGINEER_DETAILS")
public class ChiefEngineerDetails implements Serializable {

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
     * 研发单位ID
     */
    @Column(name = "UNIT_ID")
    private Long unitId;
    /**
     * 研发单位名称
     */
    @Column(name = "UNIT_NAME")
    private String unitName;
    /**
     * 性别
     */
    @Column(name = "GENDER")
    private String gender;
    /**
     * 政治面貌
     */
    @Column(name = "POLITICAL_STATUS")
    private String politicalStatus;
    /**
     * 出生年月日
     */
    @Column(name = "DATE_OF_BIRTH")
    private Date dateOfBirth;
    /**
     * 学历
     */
    @Column(name = "EDUCATIONAL_BACKGROUND")
    private String educationalBackground;
    /**
     * 职称
     */
    @Column(name = "TECHNICAL_TITLE")
    private String technicalTitle;
    /**
     * 职称名称
     */
    @Column(name = "TITLE_NAME")
    private String titleName;
    /**
     * 专业领域
     */
    @Column(name = "PROFESSIONAL_FIELD")
    private String professionalField;
    /**
     * 状态
     */
    @Column(name = "STATES")
    private String states;
    /**
     * 关联的流程ID
     */
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
     * 研发项目数量
     */
    @Column(name = "PROJECT_NUMBER")
    private Long projectNumber;
    /**
     * 最早项目立项完成日期
     */
    @Column(name = "FIRST_PROJECT_COMPLETE")
    private Date firstProjectComplete;
    /**
     * 已授权发明专利数量
     */
    @Column(name = "INVENTION_PATENT_NUMBER")
    private Long inventionPatentNumber;
    /**
     * 获奖信息合计数
     */
    @Column(name = "AWARD_NUMBER")
    private Long awardNumber;
    /**
     * 员工编码
     */
    @Column(name = "EMPLOYEE_CODE")
    private String employeeCode;
    /**
     * 入职时间
     */
    @Column(name = "ENTRY_TIME")
    private Date entryTime;
    /**
     * 是否已经发过邮件，1代表着初始化数据没有发送，发送成功为2
     */
    @Column(name = "SEND_EMAIL")
    private String sendEmail;
    /**
     * 创建时间
     */
    @Column(name = "CREATE_TIME")
    private Date createTime;
    /**
     * 修改时间
     */
    @Column(name = "CHANGE_TIME")
    private Date changeTime;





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

    public Long getUnitId() {
        return unitId;
    }

    public void setUnitId(Long unitId) {
        this.unitId = unitId;
    }

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPoliticalStatus() {
        return politicalStatus;
    }

    public void setPoliticalStatus(String politicalStatus) {
        this.politicalStatus = politicalStatus;
    }

    public Date getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(Date dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getEducationalBackground() {
        return educationalBackground;
    }

    public void setEducationalBackground(String educationalBackground) {
        this.educationalBackground = educationalBackground;
    }

    public String getTechnicalTitle() {
        return technicalTitle;
    }

    public void setTechnicalTitle(String technicalTitle) {
        this.technicalTitle = technicalTitle;
    }

    public String getProfessionalField() {
        return professionalField;
    }

    public void setProfessionalField(String professionalField) {
        this.professionalField = professionalField;
    }

    public String getStates() {
        return states;
    }

    public void setStates(String states) {
        this.states = states;
    }

    public Long getProcessId() {
        return processId;
    }

    public void setProcessId(Long processId) {
        this.processId = processId;
    }

    public Long getProjectNumber() {
        return projectNumber;
    }

    public void setProjectNumber(Long projectNumber) {
        this.projectNumber = projectNumber;
    }

    public Date getFirstProjectComplete() {
        return firstProjectComplete;
    }

    public void setFirstProjectComplete(Date firstProjectComplete) {
        this.firstProjectComplete = firstProjectComplete;
    }

    public Long getInventionPatentNumber() {
        return inventionPatentNumber;
    }

    public void setInventionPatentNumber(Long inventionPatentNumber) {
        this.inventionPatentNumber = inventionPatentNumber;
    }

    public Long getAwardNumber() {
        return awardNumber;
    }

    public void setAwardNumber(Long awardNumber) {
        this.awardNumber = awardNumber;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public Date getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(Date entryTime) {
        this.entryTime = entryTime;
    }

    public String getTitleName() {
        return titleName;
    }

    public void setTitleName(String titleName) {
        this.titleName = titleName;
    }

    public String getSendEmail() {
        return sendEmail;
    }

    public void setSendEmail(String sendEmail) {
        this.sendEmail = sendEmail;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getChangeTime() {
        return changeTime;
    }

    public void setChangeTime(Date changeTime) {
        this.changeTime = changeTime;
    }
}
