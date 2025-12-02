package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.decisionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ContractMessageService;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.graph.node.DecisionHandler;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:研发单位接口人审核通用判断规则
 * </p>
 *
 * @author liZhiRong
 */
public class UnitInterfaceHandler implements DecisionHandler {
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final ContractMessageService contractMessageService = Constants.WEB_APPLICATION_CONTEXT.getBean(ContractMessageService.class);
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    @Override
    public String decide(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        String pdName = processInfo.getPdName();//获取流程名，判断属于哪类流程，存入对应表中
        String jkrApproverResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "jkrApproverResult");//审批结果

        String path = "";
        if (jkrApproverResult.equals("不同意")){
            //当审批结果选择“不同意”时提交，流程回退至项目负责人填报环节
            path="提交至项目负责人进度填报";
        }else if (pdName.equals("实施方案进度填报任务流程")){
            Date implementPlanDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "implementPlanDate");//实施方案确定计划完成日期
            Date implementActualEndDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "implementActualEndDate");//实施方案实际完成日期
           // path="提交至结束节点";

            if (implementActualEndDate.before(implementPlanDate) || implementActualEndDate.equals(implementPlanDate)){
                //当审批结果选择“同意”且实际完成日期早于计划完成日期时提交，流程结束，任务关闭，实施方案进度更新为“已完成”
                path="提交至结束节点";
            }else {
                //当审批结果选择“同意”且实际完成日期晚于计划完成日期时提交，流程流转至科技创新管理岗审批环节，实施方案进度为“审批中”
                path="提交至科技创新管理岗审批";
            }
        }else if (pdName.equals("合同签订进度填报任务流程")){
            Date contractPlanDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "contractPlanDate");//合同签订计划完成日期
            List<Map<Object, Object>> list = contractMessageService.queryContractMessageByProcessId(processInfo.getId());
            Object signingDate = list.get(0).get("SIGNING_DATE");
            Date parse = sdf.parse(signingDate.toString());
           // path="提交至结束节点";
           if (parse.before(contractPlanDate) || parse.equals(contractPlanDate)){
                path="提交至结束节点";
            }else {
                path="提交至科技创新管理岗审批";
            }
        }else if (pdName.equals("项目结项进度填报任务流程")){
            path="提交至科技创新管理岗审批";
        }
        return path;
    }
}
