package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.demandFlow.actionhandler.DemandInfoZyHandler;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.InnovateDeclareInfo;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service.InnovateDeclareInfoService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.log4j.Logger;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.jpdl.el.impl.JbpmExpressionEvaluator;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;

/**
 * <p>
 * Description: 创新项目申报流程业务数据保存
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
 * 2025年 10 月 20日   14:26         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
public class SaveInnovateDeclareInfoActionHandler implements ActionHandler {

    private static final long serialVersionUID = 4207071446365527983L;
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final ProcessLogService processLogService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);
    private final InnovateDeclareInfoService innovateDeclareInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateDeclareInfoService.class);

    protected static Logger logger = Logger.getLogger(DemandInfoZyHandler.class);
    private ExecutionContext executionContext;

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        InnovateDeclareInfo innovateDeclareInfo = null;
        innovateDeclareInfo=innovateDeclareInfoService.getDataOne(processInfo.getId());



        String selfif = (String) formDataService.getProcessFieldValue(processInfo, "selfIf");//是否本人发起
        String projectNameBudget = (String)formDataService.getProcessFieldValue(processInfo, "projectNameBudget");//项目名称
        String cxprojectmanager = (String) formDataService.getProcessFieldValue(processInfo, "cxprojectmanager");//创新项目管理员
        String budgetLeader = (String) formDataService.getProcessFieldValue(processInfo, "budgetLeader");//总工
        String insertReserve = (String) formDataService.getProcessFieldValue(processInfo, "insertReserve");//新增/结转
        Date projectApprovalDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "projectApprovalDate");//立项批复时间
        String cooperationNumber = (String) formDataService.getProcessFieldValue(processInfo.getId(), "cooperationNumber");
        String projectType = (String) formDataService.getProcessFieldValue(processInfo.getId(), "projectType");
        String vestingBusiness = (String) formDataService.getProcessFieldValue(processInfo.getId(), "vestingBusiness");
        String projectcondition = (String) formDataService.getProcessFieldValue(processInfo, "projectCondition");//
        String technologicalinnovation = (String) formDataService.getProcessFieldValue(processInfo, "technologicalInnovation");//
        String expectedresults = (String) formDataService.getProcessFieldValue(processInfo, "expectedResults");//
        String activitytype = (String) formDataService.getProcessFieldValue(processInfo, "activityType");//
        String projectform = (String) formDataService.getProcessFieldValue(processInfo, "projectForm");//
        String profession = (String) formDataService.getProcessFieldValue(processInfo, "profession");//
        String expendtype = (String) formDataService.getProcessFieldValue(processInfo, "expendType");//
        String remark = (String) formDataService.getProcessFieldValue(processInfo, "remark");//

        String laborCost = (String) formDataService.getProcessFieldValue(processInfo, "laborCost");
        String directinputCost = (String) formDataService.getProcessFieldValue(processInfo, "directinputCost");
        String developmentCost = (String) formDataService.getProcessFieldValue(processInfo, "developmentCost");
        String otherCost = (String) formDataService.getProcessFieldValue(processInfo, "otherCost");
        String totalinvest = (String) formDataService.getProcessFieldValue(processInfo, "totalinvest");

        String laborCostYear = (String) formDataService.getProcessFieldValue(processInfo, "laborCostYear");
        String directInputCostSubYear = (String) formDataService.getProcessFieldValue(processInfo, "directInputCostSubYear");
        String developmentCostSubYear = (String) formDataService.getProcessFieldValue(processInfo, "developmentCostSubYear");
        String otherCostYear = (String) formDataService.getProcessFieldValue(processInfo, "otherCostYear");
        String currentInvest = (String) formDataService.getProcessFieldValue(processInfo, "currentInvest");

        Date projectSetEndDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "projectSetEndDate");
        Date implementPlanDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "implementPlanDate");
        Date cooperationSignDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "cooperationSignDate");
        Date planDesignDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "planDesignDate");
        Date studyDevelopDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "studyDevelopDate");
        Date verificationTestDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "verificationTestDate");
        Date projectEndDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "projectEndDate");

        if (innovateDeclareInfo==null){
            innovateDeclareInfo=new InnovateDeclareInfo();
        }
        int year = Calendar.getInstance().get(Calendar.YEAR);
        Staff staff = userCenterService.getStaff(cxprojectmanager);
        String title=year+"年-"+staff.getProvince()+"-"+projectNameBudget;


        if (innovateDeclareInfo.getKey_()==null){
            String key = innovateDeclareInfoService.createKey(cxprojectmanager);
            processInfo.setKey(key.toString());
        }



        processInfo.setTitle(title);
        processService.update(processInfo);


        innovateDeclareInfo.setSelfif(selfif);
        innovateDeclareInfo.setProjectname(title);
        innovateDeclareInfo.setInsertreserve(insertReserve);
        innovateDeclareInfo.setProjectcondition(projectcondition);
        innovateDeclareInfo.setTechnologicalinnovation(technologicalinnovation);
        innovateDeclareInfo.setExpectedresults(expectedresults);
        innovateDeclareInfo.setProfession(profession);
        innovateDeclareInfo.setExpendtype(expendtype);
        innovateDeclareInfo.setRemark(remark);
        innovateDeclareInfo.setCreator(cxprojectmanager);
        innovateDeclareInfo.setKey_(processInfo.getKey());
        innovateDeclareInfo.setTotalInvest(new BigDecimal(totalinvest));
        innovateDeclareInfo.setCurrentInvest(new BigDecimal(currentInvest));
        innovateDeclareInfo.setLaborCost(new BigDecimal(laborCost));
        innovateDeclareInfo.setDirectInputCost(new BigDecimal(directinputCost));
        innovateDeclareInfo.setDevelopmentCost(new BigDecimal(developmentCost));
        innovateDeclareInfo.setOtherCost(new BigDecimal(otherCost));
        innovateDeclareInfo.setProjectApprovalDate(projectApprovalDate);
        innovateDeclareInfo.setCooperationNumber(Long.valueOf(cooperationNumber));
        innovateDeclareInfo.setProjectType(projectType);
        innovateDeclareInfo.setVestingBusiness(vestingBusiness);
        innovateDeclareInfo.setProjectSetEndDate(projectSetEndDate);
        innovateDeclareInfo.setImplementPlanDate(implementPlanDate);
        innovateDeclareInfo.setCooperationSignDate(cooperationSignDate);
        innovateDeclareInfo.setPlanDesignDate(planDesignDate);
        innovateDeclareInfo.setStudyDevelopDate(studyDevelopDate);
        innovateDeclareInfo.setVerificationTestDate(verificationTestDate);
        innovateDeclareInfo.setProjectEndDate(projectEndDate);
        innovateDeclareInfo.setLaborCostYear(new BigDecimal(laborCostYear));
        innovateDeclareInfo.setDirectInputCostSubYear(new BigDecimal(directInputCostSubYear));
        innovateDeclareInfo.setDevelopmentCostSubYear(new BigDecimal(developmentCostSubYear));
        innovateDeclareInfo.setOtherCostYear(new BigDecimal(otherCostYear));
        innovateDeclareInfo.setActivitytype(activitytype);
        innovateDeclareInfo.setProjectform(projectform);
        innovateDeclareInfo.setProjectManager(budgetLeader);
        innovateDeclareInfoService.saveOrUpdate(innovateDeclareInfo);


    }
    Object evaluate(String expression) {
        if (expression == null) {
            return null;
        }
        return JbpmExpressionEvaluator.evaluate(expression, executionContext);
    }

}
