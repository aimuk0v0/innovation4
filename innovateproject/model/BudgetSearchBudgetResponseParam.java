package com.ultra.uflow.extend.innovatev4.innovateproject.model;

/**
 * <p>
 * Description: 预算_研发类预算项目预算信息同步返回参数
 * </p>
 *
 * @author LiuSL
 *
 *
 * <p>
 * History:
 * <p>
 * Date                     Author            Description
 * ---------------------------------------------------------------------------------
 * 2022年05月20日 16:47         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
public class BudgetSearchBudgetResponseParam {
    private String returnCode;//接口返回状态
    private String busiCode;//业务处理状态
    private String returnMsg; //错误描述

    public BudgetSearchBudgetResponseParam(String returnCode, String busiCode, String returnMsg) {
        this.returnCode = returnCode;
        this.busiCode = busiCode;
        this.returnMsg = returnMsg;
    }


    public String getReturnCode() {
        return returnCode;
    }

    public void setReturnCode(String returnCode) {
        this.returnCode = returnCode;
    }

    public String getBusiCode() {
        return busiCode;
    }

    public void setBusiCode(String busiCode) {
        this.busiCode = busiCode;
    }

    public String getReturnMsg() {
        return returnMsg;
    }

    public void setReturnMsg(String returnMsg) {
        this.returnMsg = returnMsg;
    }

    @Override
    public String toString() {
        return "{" +
                "returnCode='" + returnCode + '\'' +
                ", busiCode='" + busiCode + '\'' +
                ", returnMsg='" + returnMsg + '\'' +
                '}';
    }
}
