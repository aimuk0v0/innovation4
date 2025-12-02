package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * <p>
 * Description:奖项申报接口人
 * </p>
 *
 * @author liZhiRong auditSummaryTable
 */
@Entity
@Table(name = "AWARD_DECLARE_PERSON")
public class AwardDeclarePerson implements Serializable {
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
     * 奖项类别
     */
    @Column(name = "AWARD_TYPE")
    private String awardType;
    /**
     * 各单位允许申报数量
     */
    @Column(name = "ALLOWABLE_NUMBER")
    private String allowableNumber;
    /**
     * 接口人
     */
    @Column(name = "INTERFACE_PERSON")
    private String interfacePerson;
    /**
     * 顺序
     */
    @Column(name = "NUM")
    private Long num;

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

    public String getAwardType() {
        return awardType;
    }

    public void setAwardType(String awardType) {
        this.awardType = awardType;
    }

    public String getAllowableNumber() {
        return allowableNumber;
    }

    public void setAllowableNumber(String allowableNumber) {
        this.allowableNumber = allowableNumber;
    }

    public String getInterfacePerson() {
        return interfacePerson;
    }

    public void setInterfacePerson(String interfacePerson) {
        this.interfacePerson = interfacePerson;
    }

    public Long getNum() {
        return num;
    }

    public void setNum(Long num) {
        this.num = num;
    }
}
