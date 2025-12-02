package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model;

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
@Table(name = "CONTRACT_MESSAGE")
public class ContractMessage implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;//主键ID

    @Column(name = "CONTRACT_ID")
    private String contractId;//合同ID

    @Column(name = "CONTRACT_NAME")
    private String contractName;//合同名称

    @Column(name = "CONTRACT_NUMBER")
    private String contractNumber;//合同编号

    @Column(name = "SIGNING_DATE")
    private String signingDate;//合同签订日期

    @Column(name = "OTHER_MAIN_BODY")
    private String otherMainBody;//对方主体

    @Column(name = "CONTRACT_MONEY_TAX")
    private String contractMoneyTax;//合同金额（含税，单位：元）

    @Column(name = "CONTRACT_MONEY")
    private String contractMoney;//合同金额（不含税，单位：元）

    /**
     * 创建时间
     */
    @Column(name = "CREATE_TIME")
    private Date createTime;

    @Column(name = "CONTRACT_TYPE")
    private String contractType;//合同类型

    @Column(name = "OUR_MAIN_BODY")
    private String ourMainBody;//我方主体

    @Column(name = "OUR_MAIN_BODY_ENCODING")
    private String ourMainBodyEncoding;//我方主体编码


     @Column(name = "CONTRACT_STATUS")
    private String contactStatus;//合同状态

     @Column(name = "FIELD1")
    private String field1;//预览字段

    @Column(name = "FIELD2")
    private String field2;//预览字段

    @Column(name = "FIELD3")
    private String field3;//预览字段

    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }


    public String getContractId() {
        return contractId;
    }

    public void setContractId(String contractId) {
        this.contractId = contractId;
    }

    public String getContractName() {
        return contractName;
    }

    public void setContractName(String contractName) {
        this.contractName = contractName;
    }

    public String getContractNumber() {
        return contractNumber;
    }

    public void setContractNumber(String contractNumber) {
        this.contractNumber = contractNumber;
    }

    public String getSigningDate() {
        return signingDate;
    }

    public void setSigningDate(String signingDate) {
        this.signingDate = signingDate;
    }

    public String getOtherMainBody() {
        return otherMainBody;
    }

    public void setOtherMainBody(String otherMainBody) {
        this.otherMainBody = otherMainBody;
    }

    public String getContractMoneyTax() {
        return contractMoneyTax;
    }

    public void setContractMoneyTax(String contractMoneyTax) {
        this.contractMoneyTax = contractMoneyTax;
    }

    public String getContractMoney() {
        return contractMoney;
    }

    public void setContractMoney(String contractMoney) {
        this.contractMoney = contractMoney;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getContractType() {
        return contractType;
    }

    public void setContractType(String contractType) {
        this.contractType = contractType;
    }

    public String getOurMainBody() {
        return ourMainBody;
    }

    public void setOurMainBody(String ourMainBody) {
        this.ourMainBody = ourMainBody;
    }

    public String getContactStatus() {
        return contactStatus;
    }

    public void setContactStatus(String contactStatus) {
        this.contactStatus = contactStatus;
    }

    public String getField1() {
        return field1;
    }

    public void setField1(String field1) {
        this.field1 = field1;
    }

    public String getField2() {
        return field2;
    }

    public void setField2(String field2) {
        this.field2 = field2;
    }

    public String getField3() {
        return field3;
    }

    public void setField3(String field3) {
        this.field3 = field3;
    }

    public String getOurMainBodyEncoding() {
        return ourMainBodyEncoding;
    }

    public void setOurMainBodyEncoding(String ourMainBodyEncoding) {
        this.ourMainBodyEncoding = ourMainBodyEncoding;
    }
}
