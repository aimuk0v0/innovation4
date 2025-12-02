package com.ultra.uflow.extend.innovatev4.workloadreport.sync;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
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
import com.ultra.uflow.extend.innovatev4.innovateproject.sync.BudgetSearchBudgetProjectSync;
import com.ultra.uflow.extend.innovatev4.workloadReport2.service.WorkloadReportThresholdValueService;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.*;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.InnovateWorkloadReportHRService;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.InnovateWorkloadReportService;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.WorkloadChildService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.jbpm.util.StringUtil;

import javax.jws.WebParam;
import javax.jws.WebService;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description: 创新平台_人力_人力成本信息同步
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
 * 2022年6月16日         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@WebService()
public class ReceiveProjectCost {
    private static final Logger log = Logger.getLogger(BudgetSearchBudgetProjectSync.class);
    private final InnovateWorkloadReportHRService innovateWorkloadReportHRService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateWorkloadReportHRService.class);
    private final WebServiceLogService webServiceLogService = Constants.WEB_APPLICATION_CONTEXT.getBean(WebServiceLogService.class);
    private final InnovateBudgetInfoService innovateBudgetInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetInfoService.class);
    private final EmailMessageLogService emailMessageLogService = Constants.WEB_APPLICATION_CONTEXT.getBean(EmailMessageLogService.class);
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final FlowService flowService = Constants.WEB_APPLICATION_CONTEXT.getBean(FlowService.class);
    private final WorkloadReportThresholdValueService workloadReportThresholdValueService = (WorkloadReportThresholdValueService)Constants.WEB_APPLICATION_CONTEXT.getBean("workloadReportThresholdValueService");
    private final WorkloadChildService workloadChildService = (WorkloadChildService)Constants.WEB_APPLICATION_CONTEXT.getBean("workloadChildService");
    private final InnovateWorkloadReportService innovateWorkloadReportService = (InnovateWorkloadReportService)Constants.WEB_APPLICATION_CONTEXT.getBean("innovateWorkloadReportService");

    /**
     * @author LiuSL
     * <p>
     * 信息同步
     * @info info -->参数
     */
    @SuppressWarnings({"null", "unused"})
    public String ReceiveProjectCost(@WebParam(name = "info") String info) {
        boolean flag=true;
        String overBudget01="01";
        log.info("*****************接受人力报文数据:" + info);
        Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm").create();
        //如果info是空的
        if (StringUtils.isBlank(info)) {
            return gson.toJson(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, "", "接口执行异常-参数为空",overBudget01));
        }
        //接受的数据
        ReceiveProjectCostRequestParam receiveProjectCostRequestParam = gson.fromJson(info, ReceiveProjectCostRequestParam.class);
        if (receiveProjectCostRequestParam == null) {
            return gson.toJson(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, "", "接口执行异常-数据为空",overBudget01));
        } else {
            //推送的数据
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            //判断必填字段是否有空
            String s = ISEmpty(receiveProjectCostRequestParam);
            if (s != null) {
                return s;
            }
            String projectCode = receiveProjectCostRequestParam.getProjectCode();//预算项目编码
            //接受数据
            String key = receiveProjectCostRequestParam.getKey();//组织创新流程编码
            String title = receiveProjectCostRequestParam.getTitle();//组织创新流程标题
            String projectName = receiveProjectCostRequestParam.getProjectName();//预算项目名称
            String reportDate = receiveProjectCostRequestParam.getReportDate();//上报月
            String speciality = receiveProjectCostRequestParam.getSpeciality();//专业
            String specialityLine = receiveProjectCostRequestParam.getSpecialityLine();//专业条线
            String region = receiveProjectCostRequestParam.getRegion();//总部省份
            String pay = receiveProjectCostRequestParam.getPay();//工资薪酬
            String endowment = receiveProjectCostRequestParam.getEndowment();//养老保险
            String medical = receiveProjectCostRequestParam.getMedical();//医疗保险
            String unemployment = receiveProjectCostRequestParam.getUnemployment();//失业保险
            String employmentInjury = receiveProjectCostRequestParam.getEmploymentInjury();//工伤保险
            String birthInsurance = receiveProjectCostRequestParam.getBirthInsurance();//生育保险
            String accumulationFund = receiveProjectCostRequestParam.getAccumulationFund();//公积金
            String annuity = receiveProjectCostRequestParam.getAnnuity();//企业年金
            String peojectCost = receiveProjectCostRequestParam.getPeojectCost();//项目人工费用
            String regionCost = receiveProjectCostRequestParam.getRegionCost();//区域人工费用
            List<InnovateWorkloadReportHr> hrListData = innovateWorkloadReportHRService.getHRListData(projectCode, reportDate, region);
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
                    //修改数据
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
                //保存数据
                innovateWorkloadReportHRService.save(innovateWorkloadReportHr);
            }
            //判断预算是否超过预算

            InnovativeInfo innovativeInfo = innovateBudgetInfoService.findInfoByKey(key);//创新项目
            String monthNew = reportDate.replace("-", "年");
            List<HashMap<String, Object>> listAll = innovateWorkloadReportService.getWorkloadDataByCodeAndMonth(key, monthNew + "月");
            String laborCost = null;
            //人力推送数据(人力推送所有的数据)
            BigDecimal projectCostNumber =new BigDecimal(0.0).setScale(2, BigDecimal.ROUND_HALF_UP);;
            //项目计划人工费用
            BigDecimal laborCostNum =new BigDecimal(0.0).setScale(2, BigDecimal.ROUND_HALF_UP);;
            if (innovativeInfo!=null && listAll.size()>0){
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
                        laborCostNum =bd;
                    }
                    List<Map<Object, Object>> maps = workloadReportThresholdValueService.queryWorkLoadManCostSumByKey(projectCode);
                    if (maps.size() > 0) {
                        log.info(maps.size());
                        String sum = maps.get(0).get("PROJECT_COSTSUM")+"";
                        log.info(sum+"测试======================");
                        if ("null".equals(sum)){
                            log.info(sum+"进入======================");
                            projectCostNumber= new BigDecimal(0.0).setScale(2, BigDecimal.ROUND_HALF_UP);
                        }else {
                            log.info(sum+"进入1======================");
                            BigDecimal bd = new BigDecimal(sum).setScale(2, BigDecimal.ROUND_HALF_UP);
                            projectCostNumber =bd;
                        }


                    }
                    projectCostNumber=projectCostNumber.add(new BigDecimal(pay).setScale(2));
                    projectCostNumber=projectCostNumber.add(new BigDecimal(endowment).setScale(2));
                    projectCostNumber=projectCostNumber.add(new BigDecimal(medical).setScale(2));
                    projectCostNumber=projectCostNumber.add(new BigDecimal(unemployment).setScale(2));
                    projectCostNumber=projectCostNumber.add(new BigDecimal(employmentInjury).setScale(2));
                    projectCostNumber=projectCostNumber.add(new BigDecimal(birthInsurance).setScale(2));
                    projectCostNumber=projectCostNumber.add(new BigDecimal(accumulationFund).setScale(2));
                    projectCostNumber=projectCostNumber.add(new BigDecimal(annuity).setScale(2));
                    BigDecimal last = laborCostNum.subtract(projectCostNumber);
                    BigDecimal bigDecimalZero = new BigDecimal(0.0).setScale(2, BigDecimal.ROUND_HALF_UP);
                    boolean flagDe=true;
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

                        //删除超出预算的工作量上报流程数据
                        if (listAll.size() > 0) {
                            for (HashMap<String, Object> data : listAll) {
                                String processId = data.get("ITEM_").toString();
                                ProcessInfo processInfo = processService.get(Long.valueOf(processId));
                                if (processInfo!=null && processInfo.getTaskId()==-1){
                                    flagDe=false;
                                    //所有子流程
                                    List<WorkloadChildInfo> members = workloadChildService.getGroupMemberInfoByProcess(Long.valueOf(processId));
                                    if (members != null) {
                                        //有子流程
                                        for (int i = 0; i < members.size(); i++) {
                                            //删除子流程业务数据
                                            processService.delete(members.get(i).getProcessId());
                                            workloadChildService.delete(members.get(i).getId_());
                                        }
                                    }
                                    //删除主流程填写数据
                                    List<InnovateWorkloadReport> list = innovateWorkloadReportService.getGroupMemberInfoByProcess(Long.valueOf(processId));
                                    if (list != null) {
                                        for (InnovateWorkloadReport report : list) {
                                            innovateWorkloadReportService.delete(report.getId());
                                        }
                                    }

                                    //删除主流程业务数据
                                    processService.delete(Long.valueOf(processId));
                                    innovateWorkloadReportService.deleteByProcessId(Long.valueOf(processId));
                                }

                            }


                            //删除人工费用模块中本次人力资源系统回传的超预算数据
                            List<InnovateWorkloadReportHr> hrListDataNew = innovateWorkloadReportHRService.getHRListData(projectCode, reportDate, null);
                            if (hrListDataNew.size() > 0) {
                                for (InnovateWorkloadReportHr innovateWorkloadReportHr : hrListDataNew) {
                                    innovateWorkloadReportHRService.delete(innovateWorkloadReportHr.getId_());
                                }
                            }
                            //List<Map<Object, Object>> maps1 = innovateWorkloadReportService.queryWorkLoadManCostSumByKey(key, reportDate);
                            //BigDecimal laborCostSy= new BigDecimal(0.0).setScale(2, BigDecimal.ROUND_HALF_UP);;
                            //if (maps1.size() > 0) {
                            //    String projectCost = maps1.get(0).get("PROJECT_COSTSUM").toString();
                            //    BigDecimal bd = new BigDecimal(projectCost).setScale(2, BigDecimal.ROUND_HALF_UP);
                            //     laborCostSy = last.add(bd);
                            //}
                            //并生成新的工作量填报任务。
                            if (!flagDe){
                                createWorkLoad(innovativeInfo, reportDate, laborCost);
                            }

                        }
                    }
                }
            }


        }
        //WebService接口日志   type --> 0:财务成本性预算同步发送、1:同步结项状态发送、2:财务成本性预算同步接收、3:通过站址编码获取站址资源、4:站址资源数据发送给PMS、5:获取站址编码项目状态、6：公共库同步信息至创新管理平台、7：同步已支付的订单信息、8：创新结题查询财务状态接口 9:预算同步
        //11: hr推送数据到创新平台
        if (!flag){
            overBudget01="02";
        }
        WebServiceLog webServiceLog = new WebServiceLog(0, info, new ReceiveProjectCostResponseParam(OrgInnovateConstant.SUCCESS_CODE, OrgInnovateConstant.BUSI_CODE01, "",overBudget01).toString(), 11);
        webServiceLogService.save(webServiceLog);
        log.info("--------------------------接受人力数据成功------------------------------------------------------");

        return new Gson().toJson(new ReceiveProjectCostResponseParam(OrgInnovateConstant.SUCCESS_CODE, OrgInnovateConstant.BUSI_CODE01, "",overBudget01));
    }

    public String ISEmpty(ReceiveProjectCostRequestParam receiveProjectCostRequestParam) {
        String overBudget01="01";
        Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm").create();
        String key = receiveProjectCostRequestParam.getKey();//组织创新流程编码
        if (StringUtils.isEmpty(key)) {
            return gson.toJson(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, "", "key数据为空",overBudget01));
        }
        String title = receiveProjectCostRequestParam.getTitle();//组织创新流程标题
        if (StringUtils.isEmpty(title)) {
            return gson.toJson(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, "", "title数据为空",overBudget01));
        }
        String projectName = receiveProjectCostRequestParam.getProjectName();//预算项目名称
        if (StringUtils.isEmpty(projectName)) {
            return gson.toJson(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, "", "projectname数据为空",overBudget01));
        }
        String reportDate = receiveProjectCostRequestParam.getReportDate();//上报月
        if (StringUtils.isEmpty(reportDate)) {
            return gson.toJson(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, "", "reportDate数据为空",overBudget01));
        }
        String speciality = receiveProjectCostRequestParam.getSpeciality();//专业
        if (StringUtils.isEmpty(speciality)) {
            return gson.toJson(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, "", "speciality数据为空",overBudget01));
        }
        String region = receiveProjectCostRequestParam.getRegion();//总部省份
        if (StringUtils.isEmpty(region)) {
            return gson.toJson(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, "", "region数据为空",overBudget01));
        }
        String pay = receiveProjectCostRequestParam.getPay();//工资薪酬
        if (StringUtils.isEmpty(pay)) {
            return gson.toJson(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, "", "pay数据为空",overBudget01));
        }
        String endowment = receiveProjectCostRequestParam.getEndowment();//养老保险
        if (StringUtils.isEmpty(endowment)) {
            return gson.toJson(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, "", "endowment数据为空",overBudget01));
        }
        String medical = receiveProjectCostRequestParam.getMedical();//医疗保险
        if (StringUtils.isEmpty(medical)) {
            return gson.toJson(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, "", "medical数据为空",overBudget01));
        }
        String unemployment = receiveProjectCostRequestParam.getUnemployment();//失业保险
        if (StringUtils.isEmpty(unemployment)) {
            return gson.toJson(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, "", "unemployment数据为空",overBudget01));
        }
        String employmentInjury = receiveProjectCostRequestParam.getEmploymentInjury();//工伤保险
        if (StringUtils.isEmpty(employmentInjury)) {
            return gson.toJson(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, "", "employmentInjury数据为空",overBudget01));
        }
        String birthInsurance = receiveProjectCostRequestParam.getBirthInsurance();//生育保险
        if (StringUtils.isEmpty(birthInsurance)) {
            return gson.toJson(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, "", "birthInsurance数据为空",overBudget01));
        }
        String accumulationFund = receiveProjectCostRequestParam.getAccumulationFund();//公积金
        if (StringUtils.isEmpty(accumulationFund)) {
            return gson.toJson(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, "", "accumulationFund数据为空",overBudget01));
        }
        String annuity = receiveProjectCostRequestParam.getAnnuity();//企业年金
        if (StringUtils.isEmpty(annuity)) {
            return gson.toJson(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, "", "annuity数据为空",overBudget01));
        }
        String projectCode = receiveProjectCostRequestParam.getProjectCode();//预算项目编码
        if (StringUtils.isEmpty(projectCode)) {
            return gson.toJson(new ReceiveProjectCostResponseParam(OrgInnovateConstant.ERROR_CODE, "", "projectCode数据为空",overBudget01));
        }
        return null;
    }

    public void createWorkLoad(InnovativeInfo info,String month,String laborCostOld){
        String monthNew = month.replace("-", "年");

        ProcessInfo processInfo = processService.get(info.getProcessId());

        Map<String, Object> formData=new HashMap<String, Object>();
        formData.put("projectProcssId", info.getProcessId().toString());
        if(info.getProjectname()!=null) {
            formData.put("&title", info.getProjectname()+"-工作量上报");
        }
        if(info.getProjectname()!=null) {
            formData.put("projectName", info.getProjectname());
        }
        if(processInfo.getKey()!=null) {
            formData.put("projectCode", info.getKey());
        }
        //代办发送
        formData.put("reqUser", info.getCreator());

        Staff satff = userCenterService.getStaff(info.getCreator());
        if(satff!=null) {
            if(satff.getUserOrgs()!=null) {
                formData.put("reqDept", satff.getUserOrgs());
            }
            if(satff.getMobilePhone()!=null) {
                formData.put("reqPhone", satff.getMobilePhone());
            }
            if(satff.getEmail()!=null) {
                formData.put("reqMail", satff.getEmail());
            }
        }
        if(info.getProfessionalline()!=null) {
            formData.put("businessLine", info.getProfessionalline());
        }
        if(info.getProfession()!=null) {
            formData.put("major", info.getProfession());
        }
        if(info.getExpendtype()!=null) {
            formData.put("expendType", info.getExpendtype());
        }
        if(info.getProvince()!=null) {
            formData.put("province", info.getProvince());
        }
        formData.put("reportMonth", monthNew+"月");

        InnovativeInfo innovativeInfo=info;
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
        String key = innovativeInfo.getKey();//创新项目编码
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
}
