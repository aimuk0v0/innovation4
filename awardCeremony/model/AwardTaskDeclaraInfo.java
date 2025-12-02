package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * 评奖任务申报-业务表(AwardTaskDeclaraInfo)实体类
 *
 * @author makejava
 * @since 2024-10-28 11:24:25
 */

@Entity
@Table(name = "AWARD_TASK_DECLARA_INFO")
public class AwardTaskDeclaraInfo implements Serializable {
    private static final long serialVersionUID = 359760619777585272L;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 流程ID
     */
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
     * 流程编码
     */
    @Column(name = "PROCESS_KEY")
    private String processKey;
    /**
     * 流程标题
     */
    @Column(name = "PROCESS_TITLE")
    private String processTitle;
    /**
     * 优秀奖允许申报数量
     */
    @Column(name = "EXCELLENT_NUMBER")
    private Long excellentNumber;
    /**
     * 科学奖允许申报数量
     */
    @Column(name = "SCIENCE_NUMBER")
    private Long scienceNumber;
    /**
     * 创新奖允许申报数量
     */
    @Column(name = "INNOVATE_NUMBER")
    private Long innovateNumber;
    /**
     * 优秀奖接口人
     */
    @Column(name = "EXCELLENT_MAN")
    private String excellentMan;
    /**
     * 科学奖接口人
     */
    @Column(name = "SCIENCE_MAN")
    private String scienceMan;
    /**
     * 创新奖接口人
     */
    @Column(name = "INNOVATE")
    private String innovate;
    /**
     * 评奖任务名称
     */
    @Column(name = "PROCESS_NAME")
    private String processName;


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

    public String getProcessKey() {
        return processKey;
    }

    public void setProcessKey(String processKey) {
        this.processKey = processKey;
    }

    public String getProcessTitle() {
        return processTitle;
    }

    public void setProcessTitle(String processTitle) {
        this.processTitle = processTitle;
    }

    public Long getExcellentNumber() {
        return excellentNumber;
    }

    public void setExcellentNumber(Long excellentNumber) {
        this.excellentNumber = excellentNumber;
    }

    public Long getScienceNumber() {
        return scienceNumber;
    }

    public void setScienceNumber(Long scienceNumber) {
        this.scienceNumber = scienceNumber;
    }

    public Long getInnovateNumber() {
        return innovateNumber;
    }

    public void setInnovateNumber(Long innovateNumber) {
        this.innovateNumber = innovateNumber;
    }

    public String getExcellentMan() {
        return excellentMan;
    }

    public void setExcellentMan(String excellentMan) {
        this.excellentMan = excellentMan;
    }

    public String getScienceMan() {
        return scienceMan;
    }

    public void setScienceMan(String scienceMan) {
        this.scienceMan = scienceMan;
    }

    public String getInnovate() {
        return innovate;
    }

    public void setInnovate(String innovate) {
        this.innovate = innovate;
    }

    public String getProcessName() {
        return processName;
    }

    public void setProcessName(String processName) {
        this.processName = processName;
    }
}

