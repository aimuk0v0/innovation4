package com.ultra.uflow.extend.innovatev4.workloadreport.model;

/**
 * <p>
 * Description: hr信息同步返回参数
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
 * 2022年06月16日 16:47         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
public class ReceiveProjectCostResponseParam {
    private String returnCode;//接口返回状态
    private String busiCode;//业务处理状态
    private String returnMsg; //错误描述
    private String overBudget; //是否超预算

    public ReceiveProjectCostResponseParam(String returnCode, String busiCode, String returnMsg,String overBudget) {
        this.returnCode = returnCode;
        this.busiCode = busiCode;
        this.returnMsg = returnMsg;
        this.overBudget = overBudget;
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

    public String getOverBudget() {
        return overBudget;
    }

    public void setOverBudget(String overBudget) {
        this.overBudget = overBudget;
    }

    @Override
    public String toString() {
        return "{" +
                "\"returnCode\":\"" + returnCode + "\"" +
                ", \"busiCode\":\"" + busiCode + "\"" +
                ", \"returnMsg\":\"" + returnMsg + "\"" +
                ", \"overBudget\":\"" + overBudget + "\"" +
                "}";
    }
}
