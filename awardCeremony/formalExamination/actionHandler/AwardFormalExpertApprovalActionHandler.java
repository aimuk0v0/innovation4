package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.actionhandler.DeclareEndHandler;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalCollectTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalInterfaceTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalReviewSituation;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.AwardFormalService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.FormalCollectService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.FormalInterfaceService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.util.StringUtil;

import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * Description:专家形式审查评审 -离开事件
 * </p>
 *
 * @author lsl
 */
public class AwardFormalExpertApprovalActionHandler implements ActionHandler {

    protected static Logger logger = Logger.getLogger(DeclareEndHandler.class);
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final AwardFormalService awardFormalService = (AwardFormalService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardFormalService");
    private final FormalInterfaceService formalInterfaceService = (FormalInterfaceService) Constants.WEB_APPLICATION_CONTEXT.getBean("formalInterfaceService");
    private final FormalCollectService formalCollectService = (FormalCollectService) Constants.WEB_APPLICATION_CONTEXT.getBean("formalCollectService");
    private final AuditSummaryService auditSummaryService = (AuditSummaryService) Constants.WEB_APPLICATION_CONTEXT.getBean("auditSummaryService");
    private final FlowService flowService = (FlowService) Constants.WEB_APPLICATION_CONTEXT.getBean("flowService");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final ProcessLogService processLogService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);


    @Override
    public void execute(ExecutionContext executionContext) throws Exception {

        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        List<HashMap<String, Object>> list = awardFormalService.expertCollectTableQuery(processInfo.getId().toString(), "2");
        boolean flag = true;
        //汇总表存储
        if (list != null) {
            for (HashMap<String, Object> hashMap : list) {
                BigDecimal awardProcessIdSon = (BigDecimal) hashMap.get("AWARD_PROCESS_ID_SON");
                String awardType = (String) hashMap.get("AWARD_TYPE");
                String processKey = (String) hashMap.get("PROCESS_KEY");
                //评奖流程主流程
                BigDecimal awardProcessId = (BigDecimal) hashMap.get("AWARD_PROCESS_ID");
                //详细流程的Id
                BigDecimal processId = (BigDecimal) hashMap.get("PROCESS_ID");
                if ("不通过".equals(hashMap.get("EXPERT_AUDIT_RESULT"))) {
                    //不通过的流程
                    //评奖流程子流程ID

                    FormalInterfaceTable interfaceTable = formalInterfaceService.findMainInfoByProcessId(Long.valueOf(awardProcessIdSon.toString()));
                    FormalInterfaceTable formalInterfaceTable = new FormalInterfaceTable();
                    if (interfaceTable == null) {
                        List<AuditSummary> auditSummaries = auditSummaryService.getAuditSummaryByProcessId(Long.valueOf(awardProcessIdSon.toString()));
                        if (auditSummaries.size() > 0) {
                            formalInterfaceTable.setAwardProcessIdInterface(auditSummaries.get(0).getpProcessId());
                        }
                        formalInterfaceTable.setAwardProcessId(Long.valueOf(awardProcessId.toString()));
                        formalInterfaceTable.setAwardProcessIdSon(Long.valueOf(awardProcessIdSon.toString()));
                        formalInterfaceTable.setAwardType(awardType);
                        formalInterfaceTable.setProcessKey(processKey);
                        formalInterfaceTable.setSupplementStatus("未处理");
                        formalInterfaceTable.setInterfaceCreateId(Long.valueOf(processId.toString()));
                        formalInterfaceService.save(formalInterfaceTable);

                    }
                }
            }
            //等待所有专家提交完成,进行给接口人发起补充流程
            BigDecimal awardProcessId = (BigDecimal) list.get(0).get("AWARD_PROCESS_ID");
            BigDecimal awardProcessIdSon = (BigDecimal) list.get(0).get("AWARD_PROCESS_ID_SON");
            List<HashMap<String, Object>> listExpert = awardFormalService.expertCollectTableQuery(awardProcessId.toString());
            if (list.size() > 0) {
                for (HashMap<String, Object> hashMap : listExpert) {
                    BigDecimal process_id = (BigDecimal) hashMap.get("PROCESS_ID");
                    ProcessInfo processInfo1 = processService.get(Long.valueOf(process_id.toString()));
                    //如果是当前流程跳过
                    if (Long.valueOf(process_id.toString()).equals(processInfo.getId())) {
                        continue;
                    }
                    if (processInfo1.getTaskId() != -1L) {
                        flag = false;
                    }
                }
            }
            //最后一个流程
            if (flag) {
                List<FormalInterfaceTable> anInterface = formalInterfaceService.findMainInfoByPProcessId(Long.valueOf(awardProcessId.toString()));
                HashSet<String> stringHashMap = new HashSet<String>();
                if (anInterface.size() > 0) {
                    for (FormalInterfaceTable formalInterfaceTable : anInterface) {
                        ProcessInfo info = processService.get(formalInterfaceTable.getAwardProcessIdInterface());
                        String interfaceName = (String) formDataService.getProcessFieldValue(info.getId(), "interfaceName");
                        stringHashMap.add(interfaceName);
                    }
                }
                if (stringHashMap.size() > 0) {
                    for (String s : stringHashMap) {
                        int i = 0;
                        String expertInterfaceKey = awardFormalService.createExpertInterfaceKey(i);
                        logger.info("发起补充奖项信息流程编号生成===========" + expertInterfaceKey);
                        Object awardTaskYear = formDataService.getProcessFieldValue(Long.valueOf(awardProcessIdSon.toString()), "awardTaskYearText");
                        String title = awardTaskYear.toString() + "年-评奖任务接口人形式审查处理";
                        String processName = "补充奖项信息流程";
                        Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                        HashMap<String, Object> formData = formDataService.getProcessData(Long.valueOf(awardProcessId.toString()));
                        formData.put("&title", title);
                        formData.put("examiner", s);
                        Long newProcessId = processService.create(flowId, -1L, formData);
                        logger.info("发起补充奖项信息流程==========" + newProcessId);
                        ProcessInfo infoNew = processService.get(newProcessId);
                        infoNew.setTitle(title);
                        infoNew.setKey(expertInterfaceKey);
                        processService.save(infoNew);
                        i++;

                        for (FormalInterfaceTable formalInterfaceTable : anInterface) {
                            ProcessInfo info = processService.get(formalInterfaceTable.getAwardProcessIdInterface());
                            String interfaceName = (String) formDataService.getProcessFieldValue(info.getId(), "interfaceName");
                            //接口人和发起人相同,添加流程ID
                            if (s.equals(interfaceName)) {
                                formalInterfaceTable.setProcessId(newProcessId);
                                formalInterfaceService.update(formalInterfaceTable);
                            }
                        }

                        /**
                         * 日志
                         */
                        List<ProcessLog> logList = awardFormalService.findProcessesLogs(infoNew);
                        StringBuffer logOpt = new StringBuffer();
                        if (logList.size() > 0) {
                            ProcessLog processLog = logList.get(0);
                            logOpt.append("发起补充奖项信息流程,评奖任务编号:");
                            logOpt.append(infoNew.getKey());
                            processLog.setOptMsg(logOpt.toString());
                            processLogService.update(processLog);
                        }

                    }
                }

                //1.从主业务表中查询出子流程,如果专家汇总表中没有,子流程状态修改为审批通过   专家汇总表中有的数据,子流程状态修改为接口人处理
                List<FormalCollectTable> tablePass = formalCollectService.getTableHave(Long.valueOf(awardProcessId.toString()),"not");
                List<FormalCollectTable> tablePassNo = formalCollectService.getTableHave(Long.valueOf(awardProcessId.toString()),"");
                if (tablePass.size()>0){
                    for (FormalCollectTable pass : tablePass) {
                        pass.setAwardAuditStatus("审批通过");
                        formalCollectService.update(pass);
                    }
                }

                if (tablePassNo.size()>0){
                    for (FormalCollectTable noPass : tablePassNo) {
                        noPass.setAwardAuditStatus("接口人处理");
                        formalCollectService.update(noPass);
                    }
                }

                //2.专家汇总表中没有对应的子流程对应的专家审查流程状态修改为  专家再次审查 ,专家汇总表中有对应的专家审查流程状态修改为 补充信息中
                List<FormalCollectTable> tableAll = formalCollectService.getTableByAwardProcessId(Long.valueOf(awardProcessId.toString()));
                List<FormalCollectTable> tableNoPass = formalCollectService.getMaterialByAwardProcessId(Long.valueOf(awardProcessId.toString()));


                List<Long> noPassIds = new ArrayList<Long>();
                for (FormalCollectTable noPass : tableNoPass) {
                    noPassIds.add(noPass.getId_());
                }

                Set<Long> noPassIdSet = new HashSet<Long>(noPassIds);

                // 遍历所有表格，根据ID设置状态，并一次性更新
                for (FormalCollectTable formalCollectTable : tableAll) {
                    if (noPassIdSet.contains(formalCollectTable.getId_())) {
                        formalCollectTable.setAwardAuditStatus("补充信息中");
                    } else {
                        formalCollectTable.setAwardAuditStatus("专家再次审查");
                    }
                }
                formalCollectService.batchUpdate(tableAll);
            }
            //没有不通过的数据,不进行下发,流程下一步进行专家再次评审,不进行任何操作

        }



    }


}
