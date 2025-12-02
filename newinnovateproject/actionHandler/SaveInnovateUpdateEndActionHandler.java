package com.ultra.uflow.extend.innovatev4.newinnovateproject.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.demandFlow.actionhandler.DemandInfoZyHandler;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateSite;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateUpdate;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovationUpdateFile;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.*;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectScheduleManage;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.Attach;
import com.ultra.uflow.module.file.model.ProcessAttach;
import org.apache.log4j.Logger;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.jpdl.el.impl.JbpmExpressionEvaluator;

import javax.persistence.criteria.CriteriaBuilder;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * <p>
 * Description: 创新项目变更结束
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
 * 2025年 06 月 02日   14:26         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
public class SaveInnovateUpdateEndActionHandler implements ActionHandler {
    private static final String DEPT_LEADER = "部门领导审批";
    private static final long serialVersionUID = 4207071446365527983L;
    protected static Logger logger = Logger.getLogger(DemandInfoZyHandler.class);
    private final InnovateBudgetInfoService innovateBudgetInfoService = (InnovateBudgetInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateBudgetInfoService");
    private final InnovateUpdateService innovateUpdateService = (InnovateUpdateService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateUpdateService");
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final ProcessLogService processLogService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);
    private final InnovateBudgetSearchservice innovateBudgetSearchservice = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetSearchservice.class);
    private final InnovateUpdateFileService innovateUpdateFileService = (InnovateUpdateFileService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateUpdateFileService");
    private final InnovateSiteService innovateSiteService = (InnovateSiteService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateSiteService");
    private ExecutionContext executionContext;

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {

        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        HashMap<String, Object> data = formDataService.getProcessData(processInfo.getId());
        String cxProcessId = (String) formDataService.getProcessFieldValue(processInfo.getId(), "cxProcessId");
        String technicalGeneralManagerResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "technicalGeneralManagerResult");

        String taskName = processInfo.getTaskName();
        InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(Long.valueOf(cxProcessId));//当前单子
        InnovateUpdate innovateUpdateServiceData = innovateUpdateService.getData(processInfo.getId());

        //附件进行修改
        List<InnovationUpdateFile> attachByUpdateList = innovateUpdateFileService.getAttachByUpdateList(cxProcessId, processInfo.getId());
        if (attachByUpdateList != null) {
            for (InnovationUpdateFile innovationUpdateFile : attachByUpdateList) {
                innovationUpdateFile.setProcessId(processInfo.getId());
                innovationUpdateFile.setStatus("2");
            }
            innovateUpdateFileService.batchUpdate(attachByUpdateList);
        }

        if ("同意".equals(technicalGeneralManagerResult)) {
            String insertReserve = (String) formDataService.getProcessFieldValue(processInfo.getId(), "insertReserve");
            String cooperationNumber = (String) formDataService.getProcessFieldValue(processInfo.getId(), "cooperationNumber");
            String projectType = (String) formDataService.getProcessFieldValue(processInfo.getId(), "projectType");
            String projectCondition = (String) formDataService.getProcessFieldValue(processInfo.getId(), "projectCondition");
            String technologicalInnovation = (String) formDataService.getProcessFieldValue(processInfo.getId(), "technologicalInnovation");
            String expectedResults = (String) formDataService.getProcessFieldValue(processInfo.getId(), "expectedResults");
            String activityType = (String) formDataService.getProcessFieldValue(processInfo.getId(), "activityType");
            String projectForm = (String) formDataService.getProcessFieldValue(processInfo.getId(), "projectForm");

            //修改业务表数据
            innovativeInfo.setInsertreserve(insertReserve);
            innovativeInfo.setCooperationNumber(Long.valueOf(cooperationNumber));
            innovativeInfo.setProjectType(projectType);
            innovativeInfo.setProjectcondition(projectCondition);
            innovativeInfo.setTechnologicalinnovation(technologicalInnovation);
            innovativeInfo.setExpectedresults(expectedResults);
            innovativeInfo.setActivitytype(activityType);
            innovativeInfo.setProjectform(projectForm);

            //将创新项目研发单位进行修改
            innovativeInfo.setResearchanddeunit(innovateUpdateServiceData.getResearchUnit());
            innovateBudgetInfoService.update(innovativeInfo);


            //修改表单数据--创新项目
            formDataService.setProcessFieldValue(Long.valueOf(cxProcessId), "insertReserve", insertReserve);
            formDataService.setProcessFieldValue(Long.valueOf(cxProcessId), "cooperationNumber", cooperationNumber);
            formDataService.setProcessFieldValue(Long.valueOf(cxProcessId), "projectType", projectType);
            formDataService.setProcessFieldValue(Long.valueOf(cxProcessId), "projectCondition", projectCondition);
            formDataService.setProcessFieldValue(Long.valueOf(cxProcessId), "technologicalInnovation", technologicalInnovation);
            formDataService.setProcessFieldValue(Long.valueOf(cxProcessId), "expectedResults", expectedResults);
            formDataService.setProcessFieldValue(Long.valueOf(cxProcessId), "activityType", activityType);
            formDataService.setProcessFieldValue(Long.valueOf(cxProcessId), "projectForm", projectForm);

            //修改附件
            List<Attach> attachList = innovateUpdateFileService.getAttachByProcessInfoList(cxProcessId, processInfo.getId());
            if (attachList != null) {
                for (Attach attach : attachList) {
                    ProcessAttach fileTaskName = innovateUpdateFileService.getFileTaskName(attach.getAttachId());
                    InnovationUpdateFile updateFile = innovateUpdateFileService.getInnovationUpdateFile(attach.getAttachId());
                    //如果没有这个附件,添加
                    if (fileTaskName == null) {
                        ProcessAttach processAttach = new ProcessAttach();
                        processAttach.setProcessInfo(Long.valueOf(cxProcessId));
                        processAttach.setFileName("fileUpload");
                        processAttach.setAttachId(attach.getAttachId());
                        processAttach.setTaskName("项目变更");
                        processAttach.setTaskId(Long.valueOf("-1"));
                        processAttach.setStates("1");
                        if (updateFile != null) {
                            if ("1".equals(updateFile.getDeleteStatus())) {
                                processAttach.setStates("2");
                            }
                        }
                        processAttach.setAttach(attach);
                        innovateUpdateFileService.updateProcessAttach(processAttach);
                    } else {
                        //如果这个附件创新已经有了,修改状态就行
                        fileTaskName.setStates("1");
                        if (updateFile != null) {
                            if ("1".equals(updateFile.getDeleteStatus())) {
                                fileTaskName.setStates("2");
                            }
                        }
                        innovateUpdateFileService.updateProcessAttach(fileTaskName);
                    }

                }
            }
            //修改七个流程的数据
            //实施方案进度填报任务流程(研发单位,新增/结转,拟合作伙伴数量)
            //技术规范书进度填报任务(研发单位,新增/结转,拟合作伙伴数量)
            //合同签订进度填报任务(研发单位,新增/结转,拟合作伙伴数量)
            //方案设计进度填报任务(研发单位,新增/结转,拟合作伙伴数量)
            //研究开发进度填报任务(研发单位,新增/结转,拟合作伙伴数量)
            //验证测试进度填报任务(研发单位,新增/结转,拟合作伙伴数量)
            //项目结项进度填报任务(研发单位,新增/结转,拟合作伙伴数量)
            List<ProjectScheduleManage> projectScheduleManageList = innovateUpdateService.getProjectScheduleManageList(cxProcessId);
            if (projectScheduleManageList != null) {
                for (ProjectScheduleManage projectScheduleManage : projectScheduleManageList) {
                    String researchUnit = innovateUpdateServiceData.getResearchUnit();
                    List<String> unit = innovateBudgetSearchservice.getUnit(researchUnit);
                    if (unit.size() > 0) {
                        formDataService.setProcessFieldValue(projectScheduleManage.getProcessId(), "researchAndDeUnit", unit.get(0));
                    }
                    formDataService.setProcessFieldValue(projectScheduleManage.getProcessId(), "insertReserve", insertReserve);
                    formDataService.setProcessFieldValue(projectScheduleManage.getProcessId(), "cooperationNumber", cooperationNumber);
                }
            }
        }
    }

    Object evaluate(String expression) {
        if (expression == null) {
            return null;
        }
        return JbpmExpressionEvaluator.evaluate(expression, executionContext);
    }

}
