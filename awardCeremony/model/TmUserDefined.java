/*
 * FileName: TmUserDefined.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

/**
 * <p>
 * Description: 
 * </p>
 *
 * @author Özil
 * @version 4.1

 * <p>
 * History: 
 *
 * Date                     Author         Version     Description
 * ---------------------------------------------------------------------------------
 * 2019年9月12日 下午3:14:24          Özil        4.1         To create
 * </p>
 *
 * @since 
 * @see     
 */
public class TmUserDefined {

    private String account;
    private String name;
    private String deptId;
    private Boolean isFact;
    private String province;
    private String city;
    private String orgFull;

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDeptId() {
        return deptId;
    }

    public void setDeptId(String deptId) {
        this.deptId = deptId;
    }

    public Boolean getIsFact() {
        return isFact;
    }

    public void setIsFact(Boolean isFact) {
        this.isFact = isFact;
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

    public String getOrgFull() {
        return orgFull;
    }

    public void setOrgFull(String orgFull) {
        this.orgFull = orgFull;
    }

}