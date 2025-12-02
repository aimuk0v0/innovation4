package com.ultra.uflow.extend.innovatev4.achievementBase.decisionHandler;

import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchievementStatistics;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateAchieveTable;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.AchieveBaseMessageInfoService;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.AchievementStatisticsService;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.InnovateAchieveTableService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.graph.node.DecisionHandler;
import org.springframework.beans.BeanUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:科创管理员审核判断
 *  * 如果有一个不通过,需要到填报人
 *  如果都通过,到科创管理员审核

 * </p>
 *
 * @author lsl
 */
public class TechLeaderResultHandler implements DecisionHandler {
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final FlowService flowService = Constants.WEB_APPLICATION_CONTEXT.getBean(FlowService.class);
    private final ProcessLogService processLogService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);
    private final AchievementStatisticsService achievementStatisticsService = (AchievementStatisticsService) Constants.WEB_APPLICATION_CONTEXT.getBean("achievementStatisticsService");
    private final InnovateAchieveTableService innovateAchieveTableService = (InnovateAchieveTableService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateAchieveTableService");
    private final AchieveBaseMessageInfoService achieveBaseMessageInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(AchieveBaseMessageInfoService.class);

    @Override
    public String decide(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        HashMap<String, Object> data = formDataService.getProcessData(processInfo.getId());
        String projectKey = (String) formDataService.getProcessFieldValue(processInfo.getId(), "projectKey");
        String writePeople = (String) formDataService.getProcessFieldValue(processInfo.getId(), "writePeople");
        Staff staffwritePeople = userCenterService.getStaff(writePeople);
        String path="";
        List<AchievementStatistics> list = achievementStatisticsService.findMainInfoByTb(processInfo.getId().toString());
        List<ProcessLog> logList = achieveBaseMessageInfoService.findProcessesLogs(processInfo.getId());
        int i=0;
        if (list.size()>0){
            for (AchievementStatistics achievementStatistics : list) {
                if ("不通过".equals(achievementStatistics.getTechLeaderResult())){
                    i++;
                }
            }
        }


        if (i==0){
            //没有不通过的,直接提交到科创管理员审核
            path="提交至结束节点";
            String needZbWork = data.get("needZbWork") + "";
            if ("是".equals(needZbWork)){
                String processName = "成果基础信息登记总部业务部门审核流程";
                //如果是,需要发单
                StringBuffer stringBuffer = new StringBuffer();

                if (list.size()>0){
                    int num=1;
                    for (AchievementStatistics achievementStatistics : list) {
                        Staff currentStaff = null;
                        try {
                            Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                            currentStaff = userCenterService.getCurrentStaff();
                            Staff staff = userCenterService.getStaff(achievementStatistics.getTechLeaderPeople());
                            HashMap<String, Object> formData = formDataService.getProcessData(processInfo.getId());
                            formData.put("HeadquaPerson", achievementStatistics.getTechLeaderPeople());
                            Long processIdNew = processService.create(flowId, null, formData, currentStaff.getCode());
                            ProcessInfo processInfoTB = processService.get(processIdNew);
                            processInfoTB.setKey(processInfo.getKey() + "-1-" + num);
                            String key=processInfo.getKey() + "-1-" + num;
                            processService.update(processInfoTB);
                            achievementStatistics.setAchieveLeaderProcessId(processIdNew);
                            achievementStatisticsService.update(achievementStatistics);
                            stringBuffer.append(staff.getName() + "【" + staff.getCode() + "】成果基础信息登记总部业务部门审核流程,流程编号:" + key + ";");

                            List<ProcessLog> logListTB = achieveBaseMessageInfoService.findProcessesLogs(processInfo.getId());

                            if (logListTB.size() > 0) {
                                for (ProcessLog processLog : logListTB) {
                                    if(!"科技管理员审核".equals(processLog.getTaskName())){
                                        ProcessLog processLogNew = new ProcessLog();
                                        // 复制所有同名属性
                                        BeanUtils.copyProperties(processLog, processLogNew);
                                        processLogNew.setId(null);
                                        // 设置新的关联关系（覆盖复制过来的）
                                        processLogNew.setProcessInfo(processInfoTB);
                                        processLogService.save(processLogNew);
                                    }
                                }
                            }
                            List<ProcessLog> logListZb = achieveBaseMessageInfoService.findProcessesLogs(processIdNew);
                            if (logListZb.size() > 0) {
                                //将发起的日志删除,重新生成
                                //删除发起的日志
                                processLogService.delete(logListZb.get(logListZb.size()-1).getId());
                                //删除上一个环节处理的日志
                                processLogService.delete(logListZb.get(logListZb.size()-2).getId());
                                ProcessLog processLog = new ProcessLog();
                                processLog.setOpt(21L);
                                processLog.setProcessInfo(processInfoTB);
                                processLog.setOperator(userCenterService.getCurrentStaffAccount());
                                processLog.setTime(new Date());
                                processLog.setTaskName("科创管理员审核");
                                processLog.setApp("PC");
                                processLog.setOptMsg("给"+staff.getName() + "【" + staff.getCode() + "】成果基础信息登记总部业务部门审核流程,流程编号:" + key);
                                processLogService.save(processLog);
                            }

                        } catch (NotLoginException e) {
                            e.printStackTrace();
                        }
                        num++;
                    }
                }
                //需要修改日志
                if (logList.size()>0){
                    ProcessLog processLog = processLogService.get(logList.get(logList.size() - 1).getId());
                    processLog.setOptMsg("给"+stringBuffer.toString());
                    processLogService.update(processLog);
                }
            }else {
                //将成果数据进行修改状态--已完成
                //将创新项目状态修改为--登记完成

                //将成果数据修改为已完成
                List<AchievementStatistics> list1 = achievementStatisticsService.findMainInfoByTb(processInfo.getId().toString());
                if (list1.size()>0){
                    for (AchievementStatistics achievementStatistics : list1) {
                        if (achievementStatistics!=null){
                            achievementStatistics.setAchieveStatus("已完成");
                        }
                    }
                }
                achievementStatisticsService.batchUpdate(list1);

                //因为这个是登记填报流程,直接登记完成
                InnovateAchieveTable innovateAchieveTable = innovateAchieveTableService.findInfoByKey(projectKey);
                if (innovateAchieveTable!=null){
                    innovateAchieveTable.setStatus("登记完成");
                    innovateAchieveTableService.update(innovateAchieveTable);
                }
            }
        }else {
            //有不通过的,回去到填报人
            path="提交至填报人处理";
            if (logList.size()>0){
                ProcessLog processLog = processLogService.get(logList.get(logList.size() - 1).getId());
                processLog.setOptMsg("给"+staffwritePeople.getName()+"("+staffwritePeople.getCode()+")发起【填报人处理】任务");
                processLogService.update(processLog);
            }
        }
        return path;
    }
}
