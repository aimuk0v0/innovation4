package com.ultra.uflow.extend.innovatev4.innovateproject.controller;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovate.orginnovate.model.InnovateGroupmemberInfo;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateGroupmemberInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.jpdl.el.impl.JbpmExpressionEvaluator;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * Description: 创新项目入业务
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
public class SaveInnovateBudgetMainInfoActionHandler implements ActionHandler {
    private static final String DEPT_LEADER = "部门领导审批";
    private static final long serialVersionUID = 4207071446365527983L;
    private final InnovateBudgetInfoService innovateBudgetInfoService = (InnovateBudgetInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateBudgetInfoService");
    private final InnovateGroupmemberInfoService innovateGroupmemberInfoService = (InnovateGroupmemberInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateGroupmemberInfoService");
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);

    private ExecutionContext executionContext;

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        //this.executionContext=executionContext;
        //ProcessInfo processInfo = executionContext.getSubProcessInstance().getProcessInfo();
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(processInfo.getId());
        if (innovativeInfo!=null){
            TaskInstance taskInstance = executionContext.getTaskInstance();
            if (taskInstance!=null){
                String taskName = taskInstance.getName();
               if (DEPT_LEADER.equals(taskName)){
                   String isPass = (String) formDataService.getProcessFieldValue(processInfo, "isPass");//是否通过(是与否)
                   String creator = processInfo.getCreator();
                   Staff staff = userCenterService.getStaff(creator);//当前登录人(创始人)
                   if ("是".equals(isPass)){
                       innovativeInfo.setCurrentLink("立项确认");
                       innovativeInfo.setCurrenHandler(staff.getName());
                       innovativeInfo.setCurrenTask("立项确认");

                   }else {
                       innovativeInfo.setCurrentLink("重新发起");
                       innovativeInfo.setCurrenHandler(staff.getName());
                       innovativeInfo.setCurrenTask("重新发起");
                   }
               }else if ("立项确认".equals(taskName)){
                   List<InnovateGroupmemberInfo> list = innovateGroupmemberInfoService.getGroupMemberInfoByProcess(processInfo.getId());
                   List<String> names = new ArrayList<String>();
                   for (InnovateGroupmemberInfo innovateGroupmemberInfo : list) {
                       names.add(innovateGroupmemberInfo.getInterfaceUserName());
                   }
                   innovativeInfo.setCurrenTask("承接");//当前任务
                   innovativeInfo.setCurrenHandler(StringUtils.join(names, ","));//当前处理人
                   innovativeInfo.setCurrentLink("承接");//当前环节
               }else if ("发起人结题".equals(taskName)){
                   List<InnovateGroupmemberInfo> list = innovateGroupmemberInfoService.getGroupMemberInfoByProcess(processInfo.getId());
                   ArrayList<String> names = new ArrayList<String>();
                   for (InnovateGroupmemberInfo innovateGroupmemberInfo : list){
                       names.add(innovateGroupmemberInfo.getInterfaceUserName());
;                   }
                   innovativeInfo.setCurrenTask("结题");//当前任务
                   innovativeInfo.setCurrenHandler(StringUtils.join(names, ","));//当前处理人
                   innovativeInfo.setCurrentLink("结题");//当前环节
               }else if ("重新发起".equals(taskName)){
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
                   BigDecimal fieldsumbudget = (BigDecimal) formDataService.getProcessFieldValue(processInfo, "fieldsumBudget");//
                   String projectmanager = (String) formDataService.getProcessFieldValue(processInfo, "projectManager");//
                   String remark = (String) formDataService.getProcessFieldValue(processInfo, "remark");//
                   String leader = (String) formDataService.getProcessFieldValue(processInfo, "budgetLeader");//
                   innovativeInfo.setId_(processInfo.getId());
                   innovativeInfo.setCxprojectmanager(cxprojectmanager);
                   innovativeInfo.setInitiatordepart(initiatordepart);
                   innovativeInfo.setProjectname(projectname==null?projectNameBudget:projectname);
                   innovativeInfo.setProjectnamebudget(projectname==null?projectNameBudget:projectname);
                   innovativeInfo.setBudgetcoding(budgetcoding);
                   innovativeInfo.setResearchanddeunit(researchanddeunit);
                   innovativeInfo.setProjectcondition(projectcondition);
                   innovativeInfo.setTechnologicalinnovation(technologicalinnovation);
                   innovativeInfo.setExpectedresults(expectedresults);
                   innovativeInfo.setProfessionalline(professionalline);
                   innovativeInfo.setProfession(profession);
                   innovativeInfo.setActivitytype(activitytype);
                   innovativeInfo.setProjectform(projectform);
                   innovativeInfo.setCostbudget(costbudget);
                   innovativeInfo.setExpendtype(expendtype);
                   innovativeInfo.setFieldsumbudget(fieldsumbudget);
                   innovativeInfo.setProjectmanager(projectmanager);
                   innovativeInfo.setRemark(remark);
                   innovativeInfo.setPlanstarttime(new Date());
                   Staff leaderStaff = userCenterService.getStaff(leader);
                   innovativeInfo.setCurrenTask(DEPT_LEADER);//当前任务
                   innovativeInfo.setCurrenHandler(leaderStaff == null ? leader : leaderStaff.getName());//当前处理人
                   innovativeInfo.setCurrentLink(DEPT_LEADER);//当前环节
                   innovateBudgetInfoService.save(innovativeInfo);
               }
            }
        }else {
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
            //BigDecimal fieldsumbudget = (BigDecimal) formDataService.getProcessFieldValue(processInfo, "fieldsumBudget");//
            String projectmanager = (String) formDataService.getProcessFieldValue(processInfo, "projectManager");//
            String remark = (String) formDataService.getProcessFieldValue(processInfo, "remark");//
            String leader = (String) formDataService.getProcessFieldValue(processInfo, "budgetLeader");//
            mainInfo.setProcessId(processInfo.getId());
            mainInfo.setCxprojectmanager(cxprojectmanager);
            mainInfo.setInitiatordepart(initiatordepart);
            mainInfo.setProjectname(projectname==null?projectNameBudget:projectname);
            mainInfo.setProjectnamebudget(projectname==null?projectNameBudget:projectname);
            mainInfo.setBudgetcoding(budgetcoding);
            mainInfo.setResearchanddeunit(researchanddeunit);
            mainInfo.setProjectcondition(projectcondition);
            mainInfo.setTechnologicalinnovation(technologicalinnovation);
            mainInfo.setExpectedresults(expectedresults);
            mainInfo.setProfessionalline(professionalline);
            mainInfo.setProfession(profession);
            mainInfo.setActivitytype(activitytype);
            mainInfo.setProjectform(projectform);
            mainInfo.setCostbudget(costbudget);
            mainInfo.setExpendtype(expendtype);
            //mainInfo.setFieldsumbudget(fieldsumbudget);
            mainInfo.setProjectmanager(projectmanager);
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
            Staff leaderStaff = userCenterService.getStaff(leader);
            mainInfo.setCurrenTask(DEPT_LEADER);//当前任务
            mainInfo.setCurrenHandler(leaderStaff == null ? leader : leaderStaff.getName());//当前处理人
            mainInfo.setCurrentLink(DEPT_LEADER);//当前环节
            innovateBudgetInfoService.save(mainInfo);
        }

    }
    Object evaluate(String expression) {
        if (expression == null) {
            return null;
        }
        return JbpmExpressionEvaluator.evaluate(expression, executionContext);
    }
}
