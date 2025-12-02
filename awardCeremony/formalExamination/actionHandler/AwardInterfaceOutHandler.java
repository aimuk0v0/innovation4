package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalCollectTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalInterfaceTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.FormalCollectService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.FormalInterfaceService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.List;

/**
 * <p>
 * Description:接口人处理离开事件--补充奖项信息流程
 * </p>
 *
 * @author lsl
 */
public class AwardInterfaceOutHandler implements ActionHandler {

    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final InnovateMainInfoService innovateMainInfoService = (InnovateMainInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateMainInfoService");
    private final FormalCollectService formalCollectService = (FormalCollectService) Constants.WEB_APPLICATION_CONTEXT.getBean("formalCollectService");
    private final FormalInterfaceService formalInterfaceService = (FormalInterfaceService) Constants.WEB_APPLICATION_CONTEXT.getBean("formalInterfaceService");
    private final ProcessLogService logService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        TaskInstance taskInstance = executionContext.getTaskInstance();
        String deptLeaderResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "deptLeaderResult");
        String deptLeader = (String) formDataService.getProcessFieldValue(processInfo.getId(), "deptLeader");
        String deptLeaderOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "deptLeaderOpinion");
        String taskName=null;
        if (taskInstance!=null) {
             taskName = taskInstance.getName();

        }
        List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(processInfo.getId());
        if ("部门领导审批".equals(taskName)){
            /**
             * 该流程的形式审查流程状态修改为:审批完成
             */
            List<FormalInterfaceTable> list = formalInterfaceService.findFormalByProcessId(processInfo.getId());
            if (list.size()>0){
                for (FormalInterfaceTable interfaceTable : list) {
                    List<FormalCollectTable> tableList = formalCollectService.findMainInfoByAwardSonProcessId(interfaceTable.getAwardProcessIdSon());
                    if (tableList.size()>0){
                        for (FormalCollectTable formalCollectTable : tableList) {
                            if ("通过".equals(deptLeaderResult)){
                                formalCollectTable.setAwardAuditStatus("审批通过");
                            }else {
                                formalCollectTable.setAwardAuditStatus("接口人处理");
                            }

                            formalCollectService.update(formalCollectTable);
                        }
                    }
                    /**
                     * 专家形式流程修改为-专家再次审查,补充信息中
                     */
                    List<FormalCollectTable> tableBySon = formalCollectService.getTableBySon(interfaceTable.getAwardProcessIdSon());
                    if (tableBySon.size()>0){
                        for (FormalCollectTable formalCollectTable : tableBySon) {
                            if ("通过".equals(deptLeaderResult)){
                                formalCollectTable.setAwardAuditStatus("专家再次审查");
                            }else {
                                formalCollectTable.setAwardAuditStatus("补充信息中");
                            }
                            formalCollectService.update(formalCollectTable);
                        }
                    }
                }
                //日志

                ProcessLog processLog=null;

                if (logList.size() > 0) {
                    processLog = logList.get(logList.size() - 1);
                }

                if ("通过".equals(deptLeaderResult)){
                    StringBuffer log = new StringBuffer();
                    log.append("审批结果: 通过 ");
                    log.append("(审批意见: " +deptLeaderOpinion+")");
                    processLog.setOptMsg(log.toString());
                }else {
                    StringBuffer log = new StringBuffer();
                    log.append("审批结果: 不通过 ");
                    log.append("(审批意见: " +deptLeaderOpinion+")");
                    processLog.setOptMsg(log.toString());
                }

                logService.update(processLog);
            }




        }else {
            /**
             * 该流程的形式审查流程状态修改为:部门领导审批
             */

            List<FormalInterfaceTable> list = formalInterfaceService.findFormalByProcessId(processInfo.getId());
            if (list.size()>0){
                for (FormalInterfaceTable interfaceTable : list) {
                    List<FormalCollectTable> tableList = formalCollectService.findMainInfoByAwardSonProcessId(interfaceTable.getAwardProcessIdSon());
                    if (tableList.size()>0){
                        for (FormalCollectTable formalCollectTable : tableList) {
                            formalCollectTable.setAwardAuditStatus("部门领导审批");
                            formalCollectService.update(formalCollectTable);
                        }
                    }
                    List<FormalCollectTable> tableBySon = formalCollectService.getTableBySon(interfaceTable.getAwardProcessIdSon());
                    if (tableBySon.size()>0){
                        for (FormalCollectTable formalCollectTable : tableBySon) {
                            formalCollectTable.setAwardAuditStatus("部门领导审批");
                            formalCollectService.update(formalCollectTable);
                        }
                    }
                }
            }

            ProcessLog processLog=null;

            if (logList.size() > 0) {
                processLog = logList.get(logList.size() - 1);
            }
            StringBuffer log = new StringBuffer();
            Staff user = userCenterService.getUser(deptLeader);
            if (user!=null){
                log.append("给"+user.getName()+"【"+deptLeader+"】发起【领导审批任务】");
            }
            processLog.setOptMsg(log.toString());
            logService.update(processLog);



        }

    }
}
