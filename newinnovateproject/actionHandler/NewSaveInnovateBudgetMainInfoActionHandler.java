package com.ultra.uflow.extend.innovatev4.newinnovateproject.actionHandler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.demandFlow.actionhandler.DemandInfoZyHandler;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateGroupmemberInfoService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.Innovatev4Project;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.Innovatev4Projectservice;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.jpdl.el.impl.JbpmExpressionEvaluator;
import org.jbpm.taskmgmt.exe.TaskInstance;
import org.jbpm.util.StringUtil;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description: 新创新项目入业务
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
 * 2022年 06 月 02日   14:26         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
public class NewSaveInnovateBudgetMainInfoActionHandler implements ActionHandler {
    private static final String DEPT_LEADER = "部门领导审批";
    private static final long serialVersionUID = 4207071446365527983L;
    private final InnovateBudgetInfoService innovateBudgetInfoService = (InnovateBudgetInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateBudgetInfoService");
    private final InnovateGroupmemberInfoService innovateGroupmemberInfoService = (InnovateGroupmemberInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateGroupmemberInfoService");
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final InnovateMainInfoService innovateMainInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateMainInfoService.class);
    private final ProcessLogService processLogService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);
    private final Innovatev4Projectservice innovatev4Projectservice = (Innovatev4Projectservice) Constants.WEB_APPLICATION_CONTEXT.getBean("innovatev4Projectservice");

    protected static Logger logger = Logger.getLogger(DemandInfoZyHandler.class);
    private ExecutionContext executionContext;

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(processInfo.getId());//当前单子

        String newOrOld = (String) formDataService.getProcessFieldValue(processInfo.getId(), "newOrOld");


        Date projectApprovalDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "projectApprovalDate");
        String cooperationNumber = (String) formDataService.getProcessFieldValue(processInfo.getId(), "cooperationNumber");
        String projectType = (String) formDataService.getProcessFieldValue(processInfo.getId(), "projectType");
        String vestingBusiness = (String) formDataService.getProcessFieldValue(processInfo.getId(), "vestingBusiness");
        Date projectSetEndDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "projectSetEndDate");
        Date implementPlanDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "implementPlanDate");
        Date cooperationSignDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "cooperationSignDate");
        Date planDesignDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "planDesignDate");
        Date studyDevelopDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "studyDevelopDate");
        Date verificationTestDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "verificationTestDate");
        Date projectEndDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "projectEndDate");
        if (innovativeInfo!=null){
            TaskInstance taskInstance = executionContext.getTaskInstance();
            if (taskInstance!=null){
                String taskName = taskInstance.getName();
              if ("重新发起".equals(taskName)){

                  String id="";
                  if (StringUtils.isNotEmpty(newOrOld)){
                      String resea = (String) formDataService.getProcessFieldValue(processInfo, "researchAndDeUnit1");//研发单位
                      Map<String, Object> mapnew = JSON.parseObject(resea.toString(), Map.class);
                      List<Map> values = (List) mapnew.get("values");
                       id = (String) values.get(0).get("id");//研发单位id
                  }
                  String selfif = (String) formDataService.getProcessFieldValue(processInfo, "selfIf");//是否本人发起
                  String ifcomeFinance = (String)formDataService.getProcessFieldValue(processInfo, "ifcomeFinance");
                  String cxprojectmanager = (String) formDataService.getProcessFieldValue(processInfo, "cxprojectmanager");//创新项目管理员
                  String initiatordepart = (String) formDataService.getProcessFieldValue(processInfo, "initiatorDepart");//牵头人部门
                  String projectname = (String) formDataService.getProcessFieldValue(processInfo, "projectName");//研发项目名称
                  String projectNameBudget = (String) formDataService.getProcessFieldValue(processInfo, "projectNameBudget");//研发项目名称
                  String budgetcoding = (String) formDataService.getProcessFieldValue(processInfo, "budgetCoding");//预算编码
                  String researchanddeunit = (String) formDataService.getProcessFieldValue(processInfo, "researchAndDeUnit");//
                  String projectcondition = (String) formDataService.getProcessFieldValue(processInfo, "projectCondition");//
                  String technologicalinnovation = (String) formDataService.getProcessFieldValue(processInfo, "technologicalInnovation");//
                  String expectedresults = (String) formDataService.getProcessFieldValue(processInfo, "expectedResults");//
                  String professionalline = (String) formDataService.getProcessFieldValue(processInfo, "professionalLine");//
                  String profession = (String) formDataService.getProcessFieldValue(processInfo, "profession");//
                  String activitytype = (String) formDataService.getProcessFieldValue(processInfo, "activityType");//
                  String projectform = (String) formDataService.getProcessFieldValue(processInfo, "projectForm");//
                  String costbudget = (String) formDataService.getProcessFieldValue(processInfo, "costBudget");//
                  String expendtype = (String) formDataService.getProcessFieldValue(processInfo, "expendType");//
                  String projectmanager = (String) formDataService.getProcessFieldValue(processInfo, "projectManager");//
                  String remark = (String) formDataService.getProcessFieldValue(processInfo, "remark");//
                  String leader = (String) formDataService.getProcessFieldValue(processInfo, "budgetLeader");
                  String insertReserve = (String) formDataService.getProcessFieldValue(processInfo, "insertReserve");//
                  String lxLaborCost = (String) formDataService.getProcessFieldValue(processInfo, "lxLaborCost");
                  String lxDirectinputCost = (String) formDataService.getProcessFieldValue(processInfo, "lxDirectinputCost");
                  String lxDevelopmentCost = (String) formDataService.getProcessFieldValue(processInfo, "lxDevelopmentCost");
                  String lxOtherCost = (String) formDataService.getProcessFieldValue(processInfo, "lxOtherCost");
                  String lxFieldsumBudget = (String) formDataService.getProcessFieldValue(processInfo, "lxFieldsumBudget");
                  if (StringUtils.isEmpty(ifcomeFinance)){
                      ifcomeFinance="是";
                  }
                  if ( ifcomeFinance.equals("是")){
                       //根据预算编码查询推送的数据
                       Innovatev4Project dataBudget = innovatev4Projectservice.getDataBudgetByBudcoding(budgetcoding);
                       innovativeInfo.setTotalInvest(dataBudget.getTotalinvest());
                       innovativeInfo.setFieldsumbudget(dataBudget.getFieldSumBudget());
                       innovativeInfo.setLaborCost(dataBudget.getLaborCost());
                       innovativeInfo.setDirectInputCost(dataBudget.getDirectinputCost());
                       innovativeInfo.setDevelopmentCost(dataBudget.getDevelopmentCost());
                       innovativeInfo.setOtherCost(dataBudget.getOtherCost());
                       innovativeInfo.setUesdInvest(dataBudget.getUsedInvest());
                       innovativeInfo.setRemainInvest(dataBudget.getRemainInvest());
                       innovativeInfo.setApproveropinion(dataBudget.getSelfif());
                       innovativeInfo.setResearchanddeunit(dataBudget.getSelfif());
                       formDataService.setProcessFieldValue(processInfo.getId(),"projectName","");//清空


                      innovativeInfo.setDirectInputCostCapitalAll(dataBudget.getDirectInputCostCapitalAll());
                      innovativeInfo.setDirectInputCostAll(dataBudget.getDirectInputCostAll());
                      innovativeInfo.setDevelopmentCostCapitalAll(dataBudget.getDevelopmentCostCapitalAll());
                      innovativeInfo.setDevelopmentCostAll(dataBudget.getDevelopmentCostAll());

                      innovativeInfo.setLaborCostYear(dataBudget.getLaborCostYear());
                      innovativeInfo.setDirectInputCostCapitalYear(dataBudget.getDirectInputCostCapitalYear());
                      innovativeInfo.setDirectInputCostYear(dataBudget.getDirectInputCostYear());
                      innovativeInfo.setDirectInputCostSubYear(dataBudget.getDirectInputCostSubYear());
                      innovativeInfo.setDevelopmentCostCapitalYear(dataBudget.getDevelopmentCostCapitalYear());
                      innovativeInfo.setDevelopmentCostYear(dataBudget.getDevelopmentCostYear());
                      innovativeInfo.setDevelopmentCostSubYear(dataBudget.getDevelopmentCostSubYear());
                      innovativeInfo.setOtherCostYear(dataBudget.getOtherCostYear());
                      //新的流程没有预算详情,为了后续数据的通用,这里自己创建一个json数据,保存到数据库

                      //{"laborCost":"0","directinputCost":"0","developmentCost":"0","otherCost":"0","sum":"0"}
                      JSONObject json = new JSONObject();
                      json.put("laborCost",dataBudget.getLaborCost().toString());
                      json.put("directinputCost",dataBudget.getDirectinputCost().toString());
                      json.put("developmentCost",dataBudget.getDevelopmentCost().toString());
                      json.put("otherCost",dataBudget.getOtherCost().toString());
                      json.put("sum",dataBudget.getTotalinvest().toString());

                      innovativeInfo.setCostbudget(json.toJSONString());
                      logger.info("手动创建的json===============================:"+json);
                       processInfo.setTitle(projectNameBudget);
                   }else {
                       System.out.println("111"+costbudget);
                       formDataService.setProcessFieldValue(processInfo.getId(),"projectNameBudget","");//清空
                       Map<String,String> codeMap = new Gson().fromJson(costbudget, new TypeToken<HashMap<String,String>>(){}.getType());
                       String laborCost = codeMap.get("laborCost").toString();
                       if (laborCost==null||laborCost.length()==0){
                           laborCost="0";
                       }
                       String directinputCost = codeMap.get("directinputCost").toString();
                       if (directinputCost==null||directinputCost.length()==0){
                           directinputCost="0";
                       }
                       String developmentCost = codeMap.get("developmentCost").toString();
                       if (developmentCost==null||developmentCost.length()==0){
                           developmentCost="0";
                       }
                       String otherCost = codeMap.get("otherCost").toString();
                       if (otherCost==null|| otherCost.length()==0){
                           otherCost="0";
                       }
                       String fieldsumBudget = codeMap.get("sum").toString();
                       if (fieldsumBudget==null|| fieldsumBudget.length()==0){
                           fieldsumBudget="0";
                       }
                       innovativeInfo.setLaborCost(new BigDecimal(laborCost));
                       innovativeInfo.setDirectInputCost(new BigDecimal(directinputCost));
                       innovativeInfo.setDevelopmentCost(new BigDecimal(developmentCost));
                       innovativeInfo.setOtherCost(new BigDecimal(otherCost));
                       innovativeInfo.setFieldsumbudget(new BigDecimal(fieldsumBudget));
                       processInfo.setTitle(projectname);
                   }
                  String requestId = innovateBudgetInfoService.createRequestId(processInfo.getId());
                  innovativeInfo.setRequestId(requestId);
                  innovativeInfo.setProcessId(processInfo.getId());
                  innovativeInfo.setCxprojectmanager(cxprojectmanager);
                  innovativeInfo.setInitiatordepart(initiatordepart);
                  innovativeInfo.setProjectname(projectname==null?projectNameBudget:projectname);
                  innovativeInfo.setProjectnamebudget(projectname==null?projectNameBudget:projectname);
                  innovativeInfo.setBudgetcoding(budgetcoding);
                  innovativeInfo.setProjectcondition(projectcondition);
                  innovativeInfo.setTechnologicalinnovation(technologicalinnovation);
                  innovativeInfo.setExpectedresults(expectedresults);
                  innovativeInfo.setProfessionalline(professionalline);
                  innovativeInfo.setProfession(profession);
                  innovativeInfo.setActivitytype(activitytype);
                  innovativeInfo.setProjectform(projectform);
                  if (StringUtils.isNotEmpty(costbudget)){
                      innovativeInfo.setCostbudget(costbudget);
                  }
                  innovativeInfo.setExpendtype(expendtype);
                  innovativeInfo.setFormtemplate_(ifcomeFinance);
                  if(StringUtils.isNotEmpty(projectmanager)){
                      innovativeInfo.setProjectmanager(projectmanager);
                  }
                  innovativeInfo.setRemark(remark);
                  innovativeInfo.setPlanstarttime(new Date());
                  innovativeInfo.setCreateDate(new Date());
                  innovativeInfo.setKey(processInfo.getKey());
                  innovativeInfo.setInsertreserve(insertReserve);
                  innovativeInfo.setSelfif(selfif);
                  Staff leaderStaff = userCenterService.getStaff(leader);
                  innovativeInfo.setCurrenTask("组织科技创新科技管理岗审批");//当前任务
                  innovativeInfo.setCurrenHandler(leaderStaff == null ? leader : leaderStaff.getName());//当前处理人
                  innovativeInfo.setCurrentLink("组织科技创新科技管理岗审批");//当前环节
                  if (StringUtils.isNotEmpty(id)){
                      innovativeInfo.setResearchanddeunit(id);
                  }
                  if (StringUtils.isEmpty(lxLaborCost)){
                      lxLaborCost = "0";
                  }
                  if (StringUtils.isEmpty(lxDirectinputCost)){
                      lxDirectinputCost = "0";
                  }
                  if (StringUtils.isEmpty(lxDevelopmentCost)){
                      lxDevelopmentCost = "0";
                  }
                  if (StringUtils.isEmpty(lxOtherCost)){
                      lxOtherCost = "0";
                  }
                  if (StringUtils.isEmpty(lxFieldsumBudget)){
                      lxFieldsumBudget = "0";
                  }
                  innovativeInfo.setLxLaborCost(new BigDecimal(lxLaborCost));
                  innovativeInfo.setLxDirectInputCost(new BigDecimal(lxDirectinputCost));
                  innovativeInfo.setLxDevelopmentCost(new BigDecimal(lxDevelopmentCost));
                  innovativeInfo.setLxOtherCost(new BigDecimal(lxOtherCost));
                  innovativeInfo.setLxFieldsumbudget(new BigDecimal(lxFieldsumBudget));

                  processService.update(processInfo);
                  if (ifcomeFinance.equals("是")){
                      innovativeInfo.setProjectname(projectNameBudget);
                  }else {
                      innovativeInfo.setProjectname(projectname);
                  }
                  if (StringUtils.isNotEmpty(cooperationNumber)){
                      innovativeInfo.setProjectApprovalDate(projectApprovalDate);
                      innovativeInfo.setCooperationNumber(Long.valueOf(cooperationNumber));
                      innovativeInfo.setProjectType(projectType);
                      innovativeInfo.setVestingBusiness(vestingBusiness);
                      innovativeInfo.setProjectSetEndDate(projectSetEndDate);
                      innovativeInfo.setImplementPlanDate(implementPlanDate);
                      innovativeInfo.setCooperationSignDate(cooperationSignDate);
                      innovativeInfo.setPlanDesignDate(planDesignDate);
                      innovativeInfo.setStudyDevelopDate(studyDevelopDate);
                      innovativeInfo.setVerificationTestDate(verificationTestDate);
                      innovativeInfo.setProjectEndDate(projectEndDate);
                  }


              }
                String creator = (String) formDataService.getProcessFieldValue(processInfo, "cxprojectmanager");//发起人
                Staff staff = userCenterService.getStaff(creator);
                innovativeInfo.setCreator(creator);
                if (staff!=null){
                    innovativeInfo.setCreatName(staff.getName());
                    processInfo.setCreator(creator);
                }
               innovateBudgetInfoService.update(innovativeInfo);

                processService.update(processInfo);
            }
        }else {
            String resea = (String) formDataService.getProcessFieldValue(processInfo, "researchAndDeUnit1");//研发单位
            Map<String, Object> mapnew = JSON.parseObject(resea.toString(), Map.class);
            List<Map> values = (List) mapnew.get("values");
            String id = (String) values.get(0).get("id");//研发单位id
            InnovativeInfo mainInfo = new InnovativeInfo();
            String selfif = (String) formDataService.getProcessFieldValue(processInfo, "selfIf");//是否本人发起
            String creator;
            if ("是".equals(selfif)){
                creator = (String) formDataService.getProcessFieldValue(processInfo, "cxprojectmanager");//发起人
            } else {
                creator = (String) formDataService.getProcessFieldValue(processInfo, "cxprojectmanager");//发起人
            }
            Staff staff = userCenterService.getStaff(creator);
            mainInfo.setCreator(creator);
            if (staff!=null){
                mainInfo.setCreatName(staff.getName());
                mainInfo.setProvince(staff.getProvince());
                mainInfo.setCity(staff.getRegion());
            }
            String ifcomeFinance = (String)formDataService.getProcessFieldValue(processInfo, "ifcomeFinance");
            String cxprojectmanager = (String) formDataService.getProcessFieldValue(processInfo, "cxprojectmanager");//创新项目管理员
            String initiatordepart = (String) formDataService.getProcessFieldValue(processInfo, "initiatorDepart");//牵头人部门
            String projectname = (String) formDataService.getProcessFieldValue(processInfo, "projectName");//研发项目名称
            String projectNameBudget = (String) formDataService.getProcessFieldValue(processInfo, "projectNameBudget");//研发项目名称
            String budgetcoding = (String) formDataService.getProcessFieldValue(processInfo, "budgetCoding");//预算编码
            String researchanddeunit = (String) formDataService.getProcessFieldValue(processInfo, "researchAndDeUnit");//研发单位
            String researchanddeunit1 = (String) formDataService.getProcessFieldValue(processInfo, "researchAndDeUnit1");//研发单位
            String projectcondition = (String) formDataService.getProcessFieldValue(processInfo, "projectCondition");//
            String technologicalinnovation = (String) formDataService.getProcessFieldValue(processInfo, "technologicalInnovation");//
            String expectedresults = (String) formDataService.getProcessFieldValue(processInfo, "expectedResults");//
            String professionalline = (String) formDataService.getProcessFieldValue(processInfo, "professionalLine");//
            String profession = (String) formDataService.getProcessFieldValue(processInfo, "profession");//
            String activitytype = (String) formDataService.getProcessFieldValue(processInfo, "activityType");//
            String projectform = (String) formDataService.getProcessFieldValue(processInfo, "projectForm");//
            String costbudget = (String) formDataService.getProcessFieldValue(processInfo, "costBudget");//
            String expendtype = (String) formDataService.getProcessFieldValue(processInfo, "expendType");//
            String projectmanager = (String) formDataService.getProcessFieldValue(processInfo, "projectManager");//
            String remark = (String) formDataService.getProcessFieldValue(processInfo, "remark");//
            String leader = (String) formDataService.getProcessFieldValue(processInfo, "budgetLeader");
            String insertReserve = (String) formDataService.getProcessFieldValue(processInfo, "insertReserve");//
            String lxLaborCost = (String) formDataService.getProcessFieldValue(processInfo, "lxLaborCost");
            String lxDirectinputCost = (String) formDataService.getProcessFieldValue(processInfo, "lxDirectinputCost");
            String lxDevelopmentCost = (String) formDataService.getProcessFieldValue(processInfo, "lxDevelopmentCost");
            String lxOtherCost = (String) formDataService.getProcessFieldValue(processInfo, "lxOtherCost");
            String lxFieldsumBudget = (String) formDataService.getProcessFieldValue(processInfo, "lxFieldsumBudget");
            if (StringUtils.isEmpty(ifcomeFinance)){
                ifcomeFinance="是";
            }
            if (  ifcomeFinance.equals("是")){
                //根据预算编码查询推送的数据
                Innovatev4Project dataBudget = innovatev4Projectservice.getDataBudgetByBudcoding(budgetcoding);
                mainInfo.setTotalInvest(dataBudget.getTotalinvest());
                mainInfo.setFieldsumbudget(dataBudget.getFieldSumBudget());
                mainInfo.setLaborCost(dataBudget.getLaborCost());
                mainInfo.setDirectInputCost(dataBudget.getDirectinputCost());
                mainInfo.setDevelopmentCost(dataBudget.getDevelopmentCost());
                mainInfo.setOtherCost(dataBudget.getOtherCost());
                mainInfo.setUesdInvest(dataBudget.getUsedInvest());
                mainInfo.setRemainInvest(dataBudget.getRemainInvest());
                mainInfo.setAffirmidea(dataBudget.getBudgetYear());
                mainInfo.setApproveropinion(dataBudget.getSelfif());
                mainInfo.setResearchanddeunit(dataBudget.getSelfif());

                mainInfo.setDirectInputCostCapitalAll(dataBudget.getDirectInputCostCapitalAll());
                mainInfo.setDirectInputCostAll(dataBudget.getDirectInputCostAll());
                mainInfo.setDevelopmentCostCapitalAll(dataBudget.getDevelopmentCostCapitalAll());
                mainInfo.setDevelopmentCostAll(dataBudget.getDevelopmentCostAll());

                mainInfo.setLaborCostYear(dataBudget.getLaborCostYear());
                mainInfo.setDirectInputCostCapitalYear(dataBudget.getDirectInputCostCapitalYear());
                mainInfo.setDirectInputCostYear(dataBudget.getDirectInputCostYear());
                mainInfo.setDirectInputCostSubYear(dataBudget.getDirectInputCostSubYear());
                mainInfo.setDevelopmentCostCapitalYear(dataBudget.getDevelopmentCostCapitalYear());
                mainInfo.setDevelopmentCostYear(dataBudget.getDevelopmentCostYear());
                mainInfo.setDevelopmentCostSubYear(dataBudget.getDevelopmentCostSubYear());
                mainInfo.setOtherCostYear(dataBudget.getOtherCostYear());

                //新的流程没有预算详情,为了后续数据的通用,这里自己创建一个json数据,保存到数据库

                //{"laborCost":"0","directinputCost":"0","developmentCost":"0","otherCost":"0","sum":"0"}
                JSONObject json = new JSONObject();
                json.put("laborCost",dataBudget.getLaborCost().toString());
                json.put("directinputCost",dataBudget.getDirectinputCost().toString());
                json.put("developmentCost",dataBudget.getDevelopmentCost().toString());
                json.put("otherCost",dataBudget.getOtherCost().toString());
                json.put("sum",dataBudget.getTotalinvest().toString());
                mainInfo.setCostbudget(json.toJSONString());
                logger.info("手动创建的json===============================:"+json);
                processInfo.setTitle(projectNameBudget);
            }else {
                Map<String,String> codeMap = new Gson().fromJson(costbudget, new TypeToken<HashMap<String,String>>(){}.getType());
                String laborCost = codeMap.get("laborCost").toString();
                String directinputCost = codeMap.get("directinputCost").toString();
                String developmentCost = codeMap.get("developmentCost").toString();
                String otherCost = codeMap.get("otherCost").toString();
                String fieldsumBudget = codeMap.get("sum").toString();
                mainInfo.setLaborCost(new BigDecimal(laborCost));
                mainInfo.setDirectInputCost(new BigDecimal(directinputCost));
                mainInfo.setDevelopmentCost(new BigDecimal(developmentCost));
                mainInfo.setOtherCost(new BigDecimal(otherCost));
                mainInfo.setFieldsumbudget(new BigDecimal(fieldsumBudget));
                SimpleDateFormat format = new SimpleDateFormat("yyyy");
                Date date = new Date();
                mainInfo.setAffirmidea(format.format(date));
                processInfo.setTitle(projectname);
            }
            String requestId = innovateBudgetInfoService.createRequestId(processInfo.getId());
            mainInfo.setRequestId(requestId);
            mainInfo.setProcessId(processInfo.getId());
            mainInfo.setCxprojectmanager(cxprojectmanager);
            mainInfo.setInitiatordepart(initiatordepart);
            mainInfo.setProjectname(projectname==null?projectNameBudget:projectname);
            mainInfo.setProjectnamebudget(projectname==null?projectNameBudget:projectname);
            mainInfo.setBudgetcoding(budgetcoding);
            mainInfo.setProjectcondition(projectcondition);
            mainInfo.setTechnologicalinnovation(technologicalinnovation);
            mainInfo.setExpectedresults(expectedresults);
            mainInfo.setProfessionalline(professionalline);
            mainInfo.setProfession(profession);
            mainInfo.setActivitytype(activitytype);
            mainInfo.setProjectform(projectform);
            if (StringUtils.isNotEmpty(costbudget)){
                mainInfo.setCostbudget(costbudget);
            }
            mainInfo.setExpendtype(expendtype);
            mainInfo.setFormtemplate_(ifcomeFinance);
            if(StringUtils.isNotEmpty(projectmanager)){
                mainInfo.setProjectmanager(projectmanager);
            }
            mainInfo.setRemark(remark);
            mainInfo.setPlanstarttime(new Date());
            mainInfo.setProvince(staff.getProvince());
            mainInfo.setCity(staff.getRegion());
            mainInfo.setCreateDate(new Date());
            mainInfo.setCreator(staff.getCode());
            mainInfo.setCreatName(staff.getName());
            mainInfo.setFiltertel(staff.getMobilePhone());
            mainInfo.setFilteremail(staff.getEmail());
            mainInfo.setKey(processInfo.getKey());
            mainInfo.setInsertreserve(insertReserve);
            mainInfo.setSelfif(selfif);
            Staff leaderStaff = userCenterService.getStaff(leader);
            mainInfo.setCurrenHandler(leaderStaff == null ? leader : leaderStaff.getName());//当前处理人
            mainInfo.setIsNew("是");//当前处理人
            if (StringUtils.isNotEmpty(id)){
                mainInfo.setResearchanddeunit(id);
            }
            if (StringUtils.isEmpty(lxLaborCost)){
                lxLaborCost = "0";
            }
            if (StringUtils.isEmpty(lxDirectinputCost)){
                lxDirectinputCost = "0";
            }
            if (StringUtils.isEmpty(lxDevelopmentCost)){
                lxDevelopmentCost = "0";
            }
            if (StringUtils.isEmpty(lxOtherCost)){
                lxOtherCost = "0";
            }
            if (StringUtils.isEmpty(lxFieldsumBudget)){
                lxFieldsumBudget = "0";
            }
            mainInfo.setLxLaborCost(new BigDecimal(lxLaborCost));
            mainInfo.setLxDirectInputCost(new BigDecimal(lxDirectinputCost));
            mainInfo.setLxDevelopmentCost(new BigDecimal(lxDevelopmentCost));
            mainInfo.setLxOtherCost(new BigDecimal(lxOtherCost));
            mainInfo.setLxFieldsumbudget(new BigDecimal(lxFieldsumBudget));

            processService.update(processInfo);
            if (ifcomeFinance.equals("是")){
                processInfo.setTitle(projectNameBudget);
                mainInfo.setProjectname(projectNameBudget);
            }else {
                mainInfo.setProjectname(projectname);
                mainInfo.setProjectname(projectname);
            }
            if (StringUtils.isNotEmpty(cooperationNumber)) {
                mainInfo.setProjectApprovalDate(projectApprovalDate);
                mainInfo.setCooperationNumber(Long.valueOf(cooperationNumber));
                mainInfo.setProjectType(projectType);
                mainInfo.setVestingBusiness(vestingBusiness);
                mainInfo.setProjectSetEndDate(projectSetEndDate);
                mainInfo.setImplementPlanDate(implementPlanDate);
                mainInfo.setCooperationSignDate(cooperationSignDate);
                mainInfo.setPlanDesignDate(planDesignDate);
                mainInfo.setStudyDevelopDate(studyDevelopDate);
                mainInfo.setVerificationTestDate(verificationTestDate);
                mainInfo.setProjectEndDate(projectEndDate);
            }
            innovateBudgetInfoService.save(mainInfo);
            processInfo.setCreator(creator);
            processService.update(processInfo);
            formDataService.setProcessFieldValue(processInfo.getId(),"newOrOld","新");
        }

    }
    Object evaluate(String expression) {
        if (expression == null) {
            return null;
        }
        return JbpmExpressionEvaluator.evaluate(expression, executionContext);
    }

}
