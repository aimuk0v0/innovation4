package com.ultra.uflow.extend.innovatev4.workloadreport.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.email.model.SendMailMessage;
import com.ultra.uflow.email.service.EmailMessageLogService;
import com.ultra.uflow.extend.innovate.orginnovate.model.WebServiceLog;
import com.ultra.uflow.extend.innovate.orginnovate.service.WebServiceLogService;
import com.ultra.uflow.extend.innovatev4.innovateproject.constant.OrgInnovateConstant;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.workloadReport2.service.WorkloadReportThresholdValueService;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.*;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.SQLQuery;
import org.hibernate.SessionFactory;
import org.hibernate.transform.Transformers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class RevieveProjectCostService extends BaseService<Serializable> {
    private final Log log = LogFactory.getLog(RevieveProjectCostService.class);

    @Autowired
    private InnovateWorkloadReportHRService innovateWorkloadReportHRService;

    @Autowired
    private WebServiceLogService webServiceLogService;

    @Autowired
    private InnovateBudgetInfoService innovateBudgetInfoService;

    @Autowired
    private EmailMessageLogService emailMessageLogService;

    @Autowired
    private UserCenterService userCenterService;

    @Autowired
    private ProcessService processService;

    @Autowired
    private FlowService flowService;

    @Autowired
    private WorkloadReportThresholdValueService workloadReportThresholdValueService;

    @Autowired
    private WorkloadChildService workloadChildService;

    @Autowired
    private InnovateWorkloadReportService innovateWorkloadReportService;
    // 1. 注入 Spring 的 SessionFactory
    @Autowired
    private SessionFactory sessionFactory;

    /**
     * 入口：接收 JSONArray，循环逐条处理
     */
    public JSONObject ReceiveProjectCost(JSONArray array) {
        if (array == null || array.isEmpty()) {
            return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(
                    OrgInnovateConstant.ERROR_CODE,
                    OrgInnovateConstant.BUSI_CODE02,
                    "接口执行异常-参数为空或空数组",
                    "02"));
        }
        JSONObject first = array.getJSONObject(0);
        String baseKey = first.getString("projectCode") + "|" + first.getString("reportDate");

        /* ② 一致性校验 */
        for (int i = 1; i < array.size(); i++) {
            JSONObject obj = array.getJSONObject(i);
            String currKey = obj.getString("projectCode") + "|" + obj.getString("reportDate");
            if (!baseKey.equals(currKey)) {
                return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(
                        OrgInnovateConstant.ERROR_CODE,
                        OrgInnovateConstant.BUSI_CODE02,
                        "数据格式不一样：projectCode 或 reportDate 不一致",
                        "01"));
            }
        }

        JSONObject lastResult = null;
        boolean anyOverBudget = false;
        BigDecimal projectCostNumber = new BigDecimal(0.0).setScale(2, BigDecimal.ROUND_HALF_UP);
        for (int i = 0; i < array.size(); i++) {
            JSONObject single = array.getJSONObject(i);
            lastResult = handleSingle(single,projectCostNumber);   // 复用原逻辑
            log.info("当前返回lastResult"+lastResult);
            if ("02".equals(lastResult.getString("overBudget"))){
                anyOverBudget = true;
                break;
            }
            if("999".equals(lastResult.getString("returnCode"))){
                anyOverBudget = false;
                break;
            }
        }
        // ✅ 最终统一设置 overBudget 为 02 如果有任意一条超预算
        if (anyOverBudget && lastResult != null) {
            lastResult.put("overBudget", "02");
        }

        return lastResult;
    }

    /**
     * 原 ReceiveProjectCost 全部逻辑原封不动搬到这里
     */
    private JSONObject handleSingle(JSONObject param,BigDecimal projectCostNumber) {
        String info = param.toJSONString();
       Map<String, Object> resultMap = new HashMap<String, Object>();
        boolean flag = true;
        String overBudget01 = "01";
        log.info("*****************接受人力报文数据-微服务:" + info);
        Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm").create();
        if (param.size() == 0) {
            return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE02, "接口执行异常-参数为空", overBudget01));
        }
        ReceiveProjectCostRequestParam receiveProjectCostRequestParam = gson.fromJson(info, ReceiveProjectCostRequestParam.class);
        if (receiveProjectCostRequestParam == null) {
            return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE02, "接口执行异常-数据为空", overBudget01));
        } else {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            JSONObject jsonObject = ISEmpty(receiveProjectCostRequestParam);
            if (jsonObject.size() != 0) {
                return jsonObject;
            }
            String projectCode = receiveProjectCostRequestParam.getProjectCode();
            String key = receiveProjectCostRequestParam.getKey();
            String title = receiveProjectCostRequestParam.getTitle();
            String projectName = receiveProjectCostRequestParam.getProjectName();
            String reportDate = receiveProjectCostRequestParam.getReportDate();
            String speciality = receiveProjectCostRequestParam.getSpeciality();
            String specialityLine = receiveProjectCostRequestParam.getSpecialityLine();
            String region = receiveProjectCostRequestParam.getRegion();
            String pay = receiveProjectCostRequestParam.getPay();
            String endowment = receiveProjectCostRequestParam.getEndowment();
            String medical = receiveProjectCostRequestParam.getMedical();
            String unemployment = receiveProjectCostRequestParam.getUnemployment();
            String employmentInjury = receiveProjectCostRequestParam.getEmploymentInjury();
            String birthInsurance = receiveProjectCostRequestParam.getBirthInsurance();
            String accumulationFund = receiveProjectCostRequestParam.getAccumulationFund();
            String annuity = receiveProjectCostRequestParam.getAnnuity();
            String peojectCost = receiveProjectCostRequestParam.getPeojectCost();
            String regionCost = receiveProjectCostRequestParam.getRegionCost();

            List<InnovateWorkloadReportHr> hrListData = innovateWorkloadReportHRService.getHRListData(projectCode, reportDate, region);
            String monthNew = reportDate.replace("-", "年");
            List<HashMap<String, Object>> listAll = innovateWorkloadReportService.getWorkloadDataByCodeAndMonth(key, monthNew + "月");
            log.info("查询流程信息:-----"+listAll.toString());
            if(listAll.isEmpty()){
                return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(
                        OrgInnovateConstant.ERROR_CODE,
                        OrgInnovateConstant.BUSI_CODE02,
                        "任务不存在",
                        "01"));
            }else{
                for (HashMap<String, Object> data : listAll) {
                    log.info("遍历数据-------------------------------------");
                    String processId = data.get("ITEM_").toString();
                    log.info("遍历数据-------------------------------------" + processId);
                    ProcessInfo processInfo = processService.get(Long.valueOf(processId));
                    if (!String.valueOf(processInfo.getStatus()).equals("5")){
                        return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(
                                OrgInnovateConstant.ERROR_CODE,
                                OrgInnovateConstant.BUSI_CODE02,
                                "流程未办结",
                                "01"));
                    }
                }
            }
            if (hrListData.size() > 0) {
                for (InnovateWorkloadReportHr innovateWorkloadReportHr : hrListData) {
                    innovateWorkloadReportHr.setProjectCode(projectCode);
                    innovateWorkloadReportHr.setKey(key);
                    innovateWorkloadReportHr.setTitle(title);
                    innovateWorkloadReportHr.setProjectName(projectName);
                    innovateWorkloadReportHr.setReportDate(reportDate);
                    innovateWorkloadReportHr.setSpeciality(speciality);
                    innovateWorkloadReportHr.setSpecialityLine(specialityLine);
                    innovateWorkloadReportHr.setRegion(region);
                    innovateWorkloadReportHr.setPay(pay);
                    innovateWorkloadReportHr.setEndowment(endowment);
                    innovateWorkloadReportHr.setMedical(medical);
                    innovateWorkloadReportHr.setUnemployment(unemployment);
                    innovateWorkloadReportHr.setEmploymentInjury(employmentInjury);
                    innovateWorkloadReportHr.setBirthInsurance(birthInsurance);
                    innovateWorkloadReportHr.setAccumulationFund(accumulationFund);
                    innovateWorkloadReportHr.setAnnuity(annuity);
                    innovateWorkloadReportHr.setProjectCost(peojectCost);
                    innovateWorkloadReportHr.setRegionCost(regionCost);
                    innovateWorkloadReportHRService.update(innovateWorkloadReportHr);
                }
            } else {
                InnovateWorkloadReportHr innovateWorkloadReportHr = new InnovateWorkloadReportHr();
                innovateWorkloadReportHr.setProjectCode(projectCode);
                innovateWorkloadReportHr.setKey(key);
                innovateWorkloadReportHr.setTitle(title);
                innovateWorkloadReportHr.setProjectName(projectName);
                innovateWorkloadReportHr.setReportDate(reportDate);
                innovateWorkloadReportHr.setSpeciality(speciality);
                innovateWorkloadReportHr.setSpecialityLine(specialityLine);
                innovateWorkloadReportHr.setRegion(region);
                innovateWorkloadReportHr.setPay(pay);
                innovateWorkloadReportHr.setEndowment(endowment);
                innovateWorkloadReportHr.setMedical(medical);
                innovateWorkloadReportHr.setUnemployment(unemployment);
                innovateWorkloadReportHr.setEmploymentInjury(employmentInjury);
                innovateWorkloadReportHr.setBirthInsurance(birthInsurance);
                innovateWorkloadReportHr.setAccumulationFund(accumulationFund);
                innovateWorkloadReportHr.setAnnuity(annuity);
                innovateWorkloadReportHr.setProjectCost(peojectCost);
                innovateWorkloadReportHr.setRegionCost(regionCost);
                innovateWorkloadReportHRService.save(innovateWorkloadReportHr);
            }
            InnovativeInfo innovativeInfo = innovateBudgetInfoService.findInfoByKey(key);


            String laborCost = null;

            BigDecimal laborCostNum = new BigDecimal(0.0).setScale(2, BigDecimal.ROUND_HALF_UP);
            if (innovativeInfo != null && listAll.size() > 0) {
                if (StringUtils.isNotEmpty(innovativeInfo.getCostbudget())) {
                    String costbudget = innovativeInfo.getCostbudget();
                    Map<String, String> codeMap = new Gson().fromJson(costbudget, new TypeToken<HashMap<String, String>>() {
                    }.getType());
                    laborCost = codeMap.get("laborCost");
                    if (laborCost == null || laborCost.length() == 0) {
                        laborCost = "0";
                    }
                    if (StringUtils.isNotEmpty(laborCost)) {
                        BigDecimal bd = new BigDecimal(laborCost).setScale(2, BigDecimal.ROUND_HALF_UP);
                        laborCostNum = bd;
                    }
                    //隔离事务
                    sessionFactory.getCurrentSession().flush();
                    List<Map<Object, Object>> maps = workloadReportThresholdValueService.queryWorkLoadManCostSumByKey(projectCode);
                    if (maps.size() > 0) {
                        log.info(maps.size());
                        String sum = maps.get(0).get("PROJECT_COSTSUM") + "";
                        log.info(sum + "测试======================");
                        if ("null".equals(sum)) {
                            log.info(sum + "进入======================");
                            projectCostNumber = new BigDecimal(0.0).setScale(2, BigDecimal.ROUND_HALF_UP);
                        } else {
                            log.info(sum + "进入1======================");
                            BigDecimal bd = new BigDecimal(sum).setScale(2, BigDecimal.ROUND_HALF_UP);
                            projectCostNumber = bd;
                        }
                    }
                 /*   projectCostNumber = projectCostNumber.add(new BigDecimal(pay).setScale(2));
                    projectCostNumber = projectCostNumber.add(new BigDecimal(endowment).setScale(2));
                    projectCostNumber = projectCostNumber.add(new BigDecimal(medical).setScale(2));
                    projectCostNumber = projectCostNumber.add(new BigDecimal(unemployment).setScale(2));
                    projectCostNumber = projectCostNumber.add(new BigDecimal(employmentInjury).setScale(2));
                    projectCostNumber = projectCostNumber.add(new BigDecimal(birthInsurance).setScale(2));
                    projectCostNumber = projectCostNumber.add(new BigDecimal(accumulationFund).setScale(2));
                    projectCostNumber = projectCostNumber.add(new BigDecimal(annuity).setScale(2));*/

                    BigDecimal last = laborCostNum.subtract(projectCostNumber);
                    log.info(last.toString());
                    BigDecimal bigDecimalZero = new BigDecimal(0.0).setScale(2, BigDecimal.ROUND_HALF_UP);
                    boolean flagDe = true;
                    if (last.compareTo(bigDecimalZero) <= 0) {
                        flag = false;
                        if (StringUtils.isNotEmpty(innovativeInfo.getCreator())) {
                            Staff staff = userCenterService.getStaff(innovativeInfo.getCreator());
                            StringBuffer message = new StringBuffer();
                            message.append("您本次提交的");
                            message.append("【");
                            message.append(projectName);
                            message.append("】");
                            message.append("，人工费用为");
                            message.append("【");
                            message.append(laborCostNum.toString());
                            message.append("】");
                            message.append("元，当前累计费用已达超出预算，系统已自动发起新的填报任务，请重新调整工作量后提交。");
                            String emailTitle = "工作量上报填报任务";
                            if (staff != null) {
                                SendMailMessage sendMailMessage = new SendMailMessage();
                                sendMailMessage.setReToEmail(staff.getEmail());
                                sendMailMessage.setSubject(title);
                                sendMailMessage.setText(message.toString());
                                sendMailMessage.setIsSSL(1);
                                sendMailMessage.setProcessId(null);
                                String email1 = staff.getEmail();
                                if (email1 != null) {
                                    try {
                                        emailMessageLogService.sendEmail(sendMailMessage, null);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            }
                        }
                        if (listAll.size() > 0) {
                            log.info("进入判断-------------------------------------");
                            for (HashMap<String, Object> data : listAll) {
                                log.info("遍历数据-------------------------------------");
                                String processId = data.get("ITEM_").toString();
                                log.info("遍历数据-------------------------------------" + processId);
                                ProcessInfo processInfo = processService.get(Long.valueOf(processId));
                                log.info("遍历数据11-------------------------------------" + processInfo);

                                if (processInfo != null && processInfo.getTaskId() == -1) {
                                    flagDe = false;
                                    log.info("遍历数据122-------------------------------------" + processInfo.getTaskId());
                                    List<WorkloadChildInfo> members = workloadChildService.getGroupMemberInfoByProcess(Long.valueOf(processId));
                                    if (members != null) {
                                        for (int i = 0; i < members.size(); i++) {
                                            processService.delete(members.get(i).getProcessId());
                                            workloadChildService.delete(members.get(i).getId_());
                                        }
                                    }
                                    log.info("开始删主流程填写数据-------------------------------------");
                                    List<InnovateWorkloadReport> list = innovateWorkloadReportService.getGroupMemberInfoByProcess(Long.valueOf(processId));
                                    if (list != null) {
                                        for (InnovateWorkloadReport report : list) {
                                            innovateWorkloadReportService.delete(report.getId());
                                        }
                                    }
                                    log.info("结束删主流程填写数据-------------------------------------");
                                    log.info("删除主流程业务数据-------------------------------------");
                                    processService.delete(Long.valueOf(processId));
                                    innovateWorkloadReportService.deleteByProcessId(Long.valueOf(processId));
                                    log.info("删除主流程业务数据---------------------结束----------------");
                                }
                            }
                            log.info("删除人工费用模块中本次人力资源系统回传的超预算数据---------------------开始----------------");
                            List<InnovateWorkloadReportHr> hrListDataNew = innovateWorkloadReportHRService.getHRListData(projectCode, reportDate, null);
                            if (hrListDataNew.size() > 0) {
                                for (InnovateWorkloadReportHr innovateWorkloadReportHr : hrListDataNew) {
                                    innovateWorkloadReportHRService.delete(innovateWorkloadReportHr.getId_());
                                }
                            }
                            log.info("并生成新的工作量填报任务---------------------开始----------------");
                            if (!flagDe) {
                                createWorkLoad(innovativeInfo, reportDate, laborCost);
                            }
                        }
                    }
                }
            }
        }
        if (!flag) {
            overBudget01 = "02";
        }
        WebServiceLog webServiceLog = new WebServiceLog(0, info, new ReceiveProjectCostResponseParam(OrgInnovateConstant.SUCCESS_CODE, OrgInnovateConstant.BUSI_CODE01, "", overBudget01).toString(), 11);
        webServiceLogService.save(webServiceLog);
        log.info("--------------------------接受人力数据成功------------------------------------------------------");
        return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(OrgInnovateConstant.SUCCESS_CODE, OrgInnovateConstant.BUSI_CODE01, "", overBudget01));
    }

    public JSONObject ISEmpty(ReceiveProjectCostRequestParam receiveProjectCostRequestParam) {
        String overBudget01 = "01";
        Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm").create();
        String key = receiveProjectCostRequestParam.getKey();
        if (StringUtils.isEmpty(key)) {
            return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE02, "key数据为空", overBudget01));
        }
        String title = receiveProjectCostRequestParam.getTitle();
        if (StringUtils.isEmpty(title)) {
            return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE02, "title数据为空", overBudget01));
        }
        String projectName = receiveProjectCostRequestParam.getProjectName();
        if (StringUtils.isEmpty(projectName)) {
            return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE02, "projectname数据为空", overBudget01));
        }
        String reportDate = receiveProjectCostRequestParam.getReportDate();
        if (StringUtils.isEmpty(reportDate)) {
            return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE02, "reportDate数据为空", overBudget01));
        }
        String speciality = receiveProjectCostRequestParam.getSpeciality();
        if (StringUtils.isEmpty(speciality)) {
            return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE02, "speciality数据为空", overBudget01));
        }
        String region = receiveProjectCostRequestParam.getRegion();
        if (StringUtils.isEmpty(region)) {
            return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE02, "region数据为空", overBudget01));
        }
        String pay = receiveProjectCostRequestParam.getPay();
        if (StringUtils.isEmpty(pay)) {
            return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE02, "pay数据为空", overBudget01));
        }
        String endowment = receiveProjectCostRequestParam.getEndowment();
        if (StringUtils.isEmpty(endowment)) {
            return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE02, "endowment数据为空", overBudget01));
        }
        String medical = receiveProjectCostRequestParam.getMedical();
        if (StringUtils.isEmpty(medical)) {
            return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE02, "medical数据为空", overBudget01));
        }
        String unemployment = receiveProjectCostRequestParam.getUnemployment();
        if (StringUtils.isEmpty(unemployment)) {
            return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE02, "unemployment数据为空", overBudget01));
        }
        String employmentInjury = receiveProjectCostRequestParam.getEmploymentInjury();
        if (StringUtils.isEmpty(employmentInjury)) {
            return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE02, "employmentInjury数据为空", overBudget01));
        }
        String birthInsurance = receiveProjectCostRequestParam.getBirthInsurance();
        if (StringUtils.isEmpty(birthInsurance)) {
            return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE02, "birthInsurance数据为空", overBudget01));
        }
        String accumulationFund = receiveProjectCostRequestParam.getAccumulationFund();
        if (StringUtils.isEmpty(accumulationFund)) {
            return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE02, "accumulationFund数据为空", overBudget01));
        }
        String annuity = receiveProjectCostRequestParam.getAnnuity();
        if (StringUtils.isEmpty(annuity)) {
            return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE02, "annuity数据为空", overBudget01));
        }
        String projectCode = receiveProjectCostRequestParam.getProjectCode();
        if (StringUtils.isEmpty(projectCode)) {
            return (JSONObject) JSON.toJSON(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE02, "projectCode数据为空", overBudget01));
        }
        return new JSONObject();
    }

    public void createWorkLoad(InnovativeInfo info, String month, String laborCostOld) {
        String monthNew = month.replace("-", "年");
        ProcessInfo processInfo = processService.get(info.getProcessId());
        Map<String, Object> formData = new HashMap<String, Object>();
        formData.put("projectProcssId", info.getProcessId().toString());
        if (info.getProjectname() != null) {
            formData.put("&title", info.getProjectname() + "-工作量上报");
        }
        if (info.getProjectname() != null) {
            formData.put("projectName", info.getProjectname());
        }
        if (processInfo.getKey() != null) {
            formData.put("projectCode", info.getKey());
        }
        formData.put("reqUser", info.getCreator());
        Staff satff = userCenterService.getStaff(info.getCreator());
        if (satff != null) {
            if (satff.getUserOrgs() != null) {
                formData.put("reqDept", satff.getUserOrgs());
            }
            if (satff.getMobilePhone() != null) {
                formData.put("reqPhone", satff.getMobilePhone());
            }
            if (satff.getEmail() != null) {
                formData.put("reqMail", satff.getEmail());
            }
        }
        if (info.getProfessionalline() != null) {
            formData.put("businessLine", info.getProfessionalline());
        }
        if (info.getProfession() != null) {
            formData.put("major", info.getProfession());
        }
        if (info.getExpendtype() != null) {
            formData.put("expendType", info.getExpendtype());
        }
        if (info.getProvince() != null) {
            formData.put("province", info.getProvince());
        }
        formData.put("reportMonth", monthNew + "月");
        InnovativeInfo innovativeInfo = info;
        String laborCost = null;
        Double projectCostNumber = 0.0;
        Double laborCostNum = 0.0;
        if (StringUtils.isNotEmpty(innovativeInfo.getCostbudget())) {
            String costbudget = innovativeInfo.getCostbudget();
            Map<String, String> codeMap = new Gson().fromJson(costbudget, new TypeToken<HashMap<String, String>>() {
            }.getType());
            laborCost = codeMap.get("laborCost");
            if (laborCost == null || laborCost.length() == 0) {
                laborCost = "0";
            }
        }
        String key = innovativeInfo.getKey();
        List<Map<Object, Object>> maps = workloadReportThresholdValueService.queryWorkLoadManCostByKey(key);
        if (maps.size() > 0) {
            for (Map<Object, Object> map : maps) {
                String projectCost = map.get("PROJECT_COST").toString();
                float numberNew = Float.parseFloat(projectCost);
                BigDecimal bigDecimal = new BigDecimal(numberNew);
                double value = bigDecimal.setScale(2, BigDecimal.ROUND_DOWN).doubleValue();
                projectCostNumber = projectCostNumber + value;
            }
        }
        if (StringUtils.isNotEmpty(laborCost)) {
            float aFloat = Float.parseFloat(laborCost);
            BigDecimal bigDecimal = new BigDecimal(aFloat);
            laborCostNum = bigDecimal.setScale(2, BigDecimal.ROUND_DOWN).doubleValue();
        }
        double last = laborCostNum - projectCostNumber;
        float aFloat = Float.parseFloat(String.valueOf(last));
        BigDecimal bigDecimal = new BigDecimal(aFloat);
        double value = bigDecimal.setScale(2, BigDecimal.ROUND_DOWN).doubleValue();
        formData.put("manCostTotal", laborCost);
        formData.put("manCostResidue", String.valueOf(value));
        Long flowId = flowService.getProcessDefinitionDTO("工作量上报流程").getId();
        try {
            processService.create(flowId, -1L, formData, processInfo.getCreator());
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected BaseDao<Serializable> getDao() {
        return null;
    }
}