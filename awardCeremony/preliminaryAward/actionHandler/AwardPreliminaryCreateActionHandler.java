package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.actionHandler;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertGroupAssign;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.ExpertGroupAssignService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardTaskDeclaraInfoService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.jpdl.el.impl.JbpmExpressionEvaluator;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:初评发起 -离开事件
 * </p>
 *
 * @author lsl
 */
public class AwardPreliminaryCreateActionHandler implements ActionHandler {

    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private ExecutionContext executionContext;
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final InnovateMainInfoService innovateMainInfoService = (InnovateMainInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateMainInfoService");
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final ProcessLogService processLogService = (ProcessLogService) Constants.WEB_APPLICATION_CONTEXT.getBean("processLogService");
    private final FlowService flowService = (FlowService) Constants.WEB_APPLICATION_CONTEXT.getBean("flowService");
    private final ExpertGroupAssignService expertGroupAssignService = (ExpertGroupAssignService) Constants.WEB_APPLICATION_CONTEXT.getBean("expertGroupAssignService");
    private final AwardTaskDeclaraInfoService awardTaskDeclaraInfoService = (AwardTaskDeclaraInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardTaskDeclaraInfoService");

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        TaskInstance taskInstance = executionContext.getTaskInstance();
        String preliminaryCreate = (String) formDataService.getProcessFieldValue(processInfo.getId(),"preliminaryCreate");
        Long cPnewProcessId = null;
        Map<String, Object> map = JSON.parseObject(preliminaryCreate.toString(), Map.class);
        boolean datas = StringUtils.contains((String) preliminaryCreate, "values");
        if (datas){
            String CpKey="";
            List<Map> datas1 = (List) map.get("values");
            Set<HashMap<String, Object>> hashSet = new HashSet<HashMap<String, Object>>();
            Set<HashMap<String, Object>> hashSetYx = new HashSet<HashMap<String, Object>>();
            Set<HashMap<String, Object>> hashSetZz = new HashSet<HashMap<String, Object>>();
            if (datas1.size()>0){
                String processIdData = datas1.get(0).get("processId").toString();
                //评奖流程流程id,通过该流程id获取数据
                for (Map map1 : datas1) {
                    HashMap<String, Object> hashMap = new HashMap<String, Object>();
                    HashMap<String, Object> hashMapYx = new HashMap<String, Object>();
                    HashMap<String, Object> hashMapZz = new HashMap<String, Object>();
                    String expertCode = map1.get("expertCode").toString();
                    String awardType = map1.get("awardType").toString();

                    //三个流程进行专家组长进行去除
                    if ("科学技术进步奖".equals(awardType)){
                        String dominicaldirection = map1.get("dominicaldirection").toString();
                        hashMap.put("expertCode",expertCode);
                        hashMap.put("dominicaldirection",dominicaldirection);
                        hashSet.add(hashMap);
                    }

                    if ("优秀专利奖".equals(awardType)){
                        hashMapYx.put("expertCode",expertCode);
                        hashSetYx.add(hashMapYx);
                    }

                    if ("创新组织奖".equals(awardType)){
                        hashMapZz.put("expertCode",expertCode);
                        hashSetZz.add(hashMapZz);
                    }
                }
                /**
                 * 发起初评流程
                 */

                String awardTaskYear = (String) formDataService.getProcessFieldValue(Long.valueOf(processIdData), "awardTaskYearText");
                String awardTaskName = (String) formDataService.getProcessFieldValue(Long.valueOf(processIdData), "awardTaskName");
                Object taskEndTime =  formDataService.getProcessFieldValue(Long.valueOf(processIdData), "taskEndTime");
                String title = awardTaskYear.toString() + "年-评奖初评任务";
                 CpKey = expertGroupAssignService.nextSerial(processInfo.getKey());
                String processName = "评奖初评流程";
                Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                Map<String, Object> formData = new HashMap<String, Object>();
                formData.put("awardTaskYearText",awardTaskYear);
                formData.put("awardTaskName",awardTaskName);
                formData.put("taskEndTimeActual",sdf.format(taskEndTime));
                formData.put("&title", title);
                 cPnewProcessId = processService.create(flowId, -1L, formData);

                List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(cPnewProcessId);
                Staff staff = processService.getCurrentStaff();
                StringBuffer logOpt = new StringBuffer();
                if (logList.size() > 0) {
                    ProcessLog log = logList.get(0);
                    logOpt.append("发起评奖初评流程,评奖初评编号:");
                    logOpt.append(CpKey);
                    logOpt.append(",同时给" + staff.getName());
                    logOpt.append("发起【评奖管理员确认】任务");
                    log.setOptMsg(logOpt.toString());
                    processLogService.update(log);
                }

                ProcessInfo info = processService.get(cPnewProcessId);
                info.setTitle(title);
                info.setKey(CpKey);
                processService.save(info);
            }

            int i=0;

            //通过hashSet集合进行遍历发流程--专家组长分配任务流程
            if (hashSet.size() > 0) {
                String processIdData = datas1.get(0).get("processId").toString();
                Iterator<HashMap<String, Object>> iterator = hashSet.iterator();
                while (iterator.hasNext()) {
                    HashMap<String, Object> element = iterator.next();
                    String expertCodeSet = (String) element.get("expertCode");
                    String dominicaldirectionSet = (String) element.get("dominicaldirection");
                    //发起科学专家组长任务
                    String awardTaskYear = (String) formDataService.getProcessFieldValue(Long.valueOf(processIdData), "awardTaskYearText");
                    String awardTaskName = (String) formDataService.getProcessFieldValue(Long.valueOf(processIdData), "awardTaskName");
                    Object taskEndTime =  formDataService.getProcessFieldValue(Long.valueOf(processIdData), "taskEndTime");
                    String title = awardTaskYear.toString() + "年-专家组长科学技术进步奖初评";
                    String zfxzjzzKey = expertGroupAssignService.createDistributeKey(CpKey,i);
                    String processName = "主方向专家组长科学技术进步奖初评流程";
                    Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                    Map<String, Object> formData = new HashMap<String, Object>();
                    formData.put("awardTaskYearText",awardTaskYear);
                    formData.put("awardTaskName",awardTaskName);
                    formData.put("taskEndTimeActual",sdf.format(taskEndTime));
                    formData.put("awardType","科学技术进步奖");
                    formData.put("&title", title);
                    Staff staff = userCenterService.getStaff(expertCodeSet);
                    if (staff!=null){
                        formData.put("reqUser", staff.getCode());
                        formData.put("reqDept", staff.getUserOrgs());
                        formData.put("reqPhone", staff.getMobilePhone());
                        formData.put("reqMail", staff.getEmail());
                    }
                    Long newProcessId = processService.create(flowId, -1L, formData);
                    ProcessInfo info = processService.get(newProcessId);
                    info.setTitle(title);
                    info.setKey(zfxzjzzKey);
                    processService.save(info);

                    //添加科学进步奖流程日志
                    ProcessLog processLogDistribute = null;
                    StringBuffer logDistribute = new StringBuffer();
                    List<ProcessLog> logListDistribute = innovateMainInfoService.findProcessesLogs(newProcessId);
                    if (!logListDistribute.isEmpty()) {
                        processLogDistribute = logListDistribute.get(logListDistribute.size() - 1);
                    }
                    logDistribute.append("发起评奖初评流程,评奖初评编号:");
                    logDistribute.append(CpKey);
                    logDistribute.append(",同时给专家");
                    logDistribute.append("【"+staff.getName()+"】");
                    logDistribute.append("发起专家组长科学技术进步奖初评流程"+",");
                    logDistribute.append("专家组长初评编号:");
                    logDistribute.append(zfxzjzzKey);
                    processLogDistribute.setOptMsg(logDistribute.toString());
                    processLogService.update(processLogDistribute);

                    for (Map map1 : datas1) {
                        String expertCode = map1.get("expertCode").toString();
                        String awardType = map1.get("awardType").toString();
                        String processId = map1.get("processId").toString();
                        String pjAwardProcessId = map1.get("pjAwardProcessId").toString();
                        String oldAwardProcessId = map1.get("oldAwardProcessId").toString();
                        String year = (String) formDataService.getProcessFieldValue(Long.valueOf(oldAwardProcessId), "awardTaskYearText");
                        if ("科学技术进步奖".equals(awardType)) {
                            String dominicaldirection = map1.get("dominicaldirection").toString();
                            Object subalternDirection = map1.get("subalternDirection");
                            if (expertCodeSet.equals(expertCode)&& dominicaldirectionSet.equals(dominicaldirection)){
                                //汇总表中存储数据
                                ExpertGroupAssign expertGroupAssign = new ExpertGroupAssign();
                                expertGroupAssign.setProcessId(newProcessId);
                                expertGroupAssign.setAwardProcessId(pjAwardProcessId);
                                expertGroupAssign.setNewProcessId(processId);
                                expertGroupAssign.setExpertCode(expertCode);
                                expertGroupAssign.setAwardProcessIdSon(oldAwardProcessId);
                                expertGroupAssign.setParentProcessId(cPnewProcessId);
                                expertGroupAssign.setDominicaldirection(dominicaldirection);
                                expertGroupAssign.setSubalTerndirection(subalternDirection != null ? subalternDirection.toString() : null);
                                expertGroupAssign.setYear(year);
                                expertGroupAssignService.save(expertGroupAssign);
                            }
                        }
                    }
                    i++;
                }
            }

            if (hashSetYx.size() > 0) {
                String processIdData = datas1.get(0).get("processId").toString();
                Iterator<HashMap<String, Object>> iterator = hashSetYx.iterator();
                while (iterator.hasNext()) {
                    HashMap<String, Object> element = iterator.next();
                    String expertCodeSet = (String) element.get("expertCode");
                    //发起优秀专利奖组长任务
                    String awardTaskYear = (String) formDataService.getProcessFieldValue(Long.valueOf(processIdData), "awardTaskYearText");
                    String awardTaskName = (String) formDataService.getProcessFieldValue(Long.valueOf(processIdData), "awardTaskName");
                    Object taskEndTime =  formDataService.getProcessFieldValue(Long.valueOf(processIdData), "taskEndTime");
                    String title = awardTaskYear.toString() + "年-专家组长优秀专利奖初评流程";
                    String zfxzjzzKey = expertGroupAssignService.createDistributeKey(CpKey,i);
                    String processName = "专家组长优秀专利初评流程";
                    Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                    Map<String, Object> formData = new HashMap<String, Object>();
                    formData.put("awardTaskYearText",awardTaskYear);
                    formData.put("awardTaskName",awardTaskName);
                    formData.put("taskEndTimeActual",sdf.format(taskEndTime));
                    formData.put("awardType","优秀专利奖");
                    formData.put("&title", title);
                    Staff staff = userCenterService.getStaff(expertCodeSet);
                    if (staff!=null){
                        formData.put("reqUser", staff.getCode());
                        formData.put("reqDept", staff.getUserOrgs());
                        formData.put("reqPhone", staff.getMobilePhone());
                        formData.put("reqMail", staff.getEmail());
                    }
                    Long newProcessId = processService.create(flowId, -1L, formData);
                    ProcessInfo info = processService.get(newProcessId);
                    info.setTitle(title);
                    info.setKey(zfxzjzzKey);
                    processService.save(info);


                    //添加优秀专利奖流程日志
                    ProcessLog processLogDistribute = null;
                    StringBuffer logDistribute = new StringBuffer();
                    List<ProcessLog> logListDistribute = innovateMainInfoService.findProcessesLogs(newProcessId);
                    if (!logListDistribute.isEmpty()) {
                        processLogDistribute = logListDistribute.get(logListDistribute.size() - 1);
                    }
                    logDistribute.append("发起评奖初评流程,评奖初评编号:");
                    logDistribute.append(CpKey);
                    logDistribute.append(",同时给专家");
                    logDistribute.append("【"+staff.getName()+"】");
                    logDistribute.append("发起专家组长优秀专利初评流程"+",");
                    logDistribute.append("专家组长初评编号:");
                    logDistribute.append(zfxzjzzKey);
                    processLogDistribute.setOptMsg(logDistribute.toString());
                    processLogService.update(processLogDistribute);

                    for (Map map1 : datas1) {
                        String expertCode = map1.get("expertCode").toString();
                        String awardType = map1.get("awardType").toString();
                        String processId = map1.get("processId").toString();
                        String pjAwardProcessId = map1.get("pjAwardProcessId").toString();
                        String oldAwardProcessId = map1.get("oldAwardProcessId").toString();
                        String year = (String) formDataService.getProcessFieldValue(Long.valueOf(oldAwardProcessId), "awardTaskYearText");
                        if ("优秀专利奖".equals(awardType)) {
                            if (expertCodeSet.equals(expertCode)){
                                //汇总表中存储数据
                                ExpertGroupAssign expertGroupAssign = new ExpertGroupAssign();
                                expertGroupAssign.setProcessId(newProcessId);
                                expertGroupAssign.setAwardProcessId(pjAwardProcessId);
                                expertGroupAssign.setNewProcessId(processId);
                                expertGroupAssign.setExpertCode(expertCode);
                                expertGroupAssign.setAwardProcessIdSon(oldAwardProcessId);
                                expertGroupAssign.setParentProcessId(cPnewProcessId);
                                expertGroupAssign.setDominicaldirection("优秀专利");
                                expertGroupAssign.setYear(year);
                                expertGroupAssignService.save(expertGroupAssign);
                            }
                        }
                    }
                    i++;
                }
            }



            if (hashSetZz.size() > 0) {
                String processIdData = datas1.get(0).get("processId").toString();
                Iterator<HashMap<String, Object>> iterator = hashSetZz.iterator();
                while (iterator.hasNext()) {
                    HashMap<String, Object> element = iterator.next();
                    String expertCodeSet = (String) element.get("expertCode");
                    //发起优秀专利奖组长任务
                    String awardTaskYear = (String) formDataService.getProcessFieldValue(Long.valueOf(processIdData), "awardTaskYearText");
                    String awardTaskName = (String) formDataService.getProcessFieldValue(Long.valueOf(processIdData), "awardTaskName");
                    Object taskEndTime =  formDataService.getProcessFieldValue(Long.valueOf(processIdData), "taskEndTime");
                    String title = awardTaskYear.toString() + "年-专家组长创新组织奖初评流程";
                    String zfxzjzzKey = expertGroupAssignService.createDistributeKey(CpKey,i);
                    String processName = "专家组长创新组织奖初评流程";
                    Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                    Map<String, Object> formData = new HashMap<String, Object>();
                    formData.put("awardTaskYearText",awardTaskYear);
                    formData.put("awardTaskName",awardTaskName);
                    formData.put("taskEndTimeActual",sdf.format(taskEndTime));
                    formData.put("awardType","创新组织奖");
                    formData.put("&title", title);
                    Staff staff = userCenterService.getStaff(expertCodeSet);
                    if (staff!=null){
                        formData.put("reqUser", staff.getCode());
                        formData.put("reqDept", staff.getUserOrgs());
                        formData.put("reqPhone", staff.getMobilePhone());
                        formData.put("reqMail", staff.getEmail());
                    }
                    Long newProcessId = processService.create(flowId, -1L, formData);
                    ProcessInfo info = processService.get(newProcessId);
                    info.setTitle(title);
                    info.setKey(zfxzjzzKey);
                    processService.save(info);

                    //添加组织创新奖流程日志
                    ProcessLog processLogDistribute = null;
                    StringBuffer logDistribute = new StringBuffer();
                    List<ProcessLog> logListDistribute = innovateMainInfoService.findProcessesLogs(newProcessId);
                    if (!logListDistribute.isEmpty()) {
                        processLogDistribute = logListDistribute.get(logListDistribute.size() - 1);
                    }
                    logDistribute.append("发起评奖初评流程,评奖初评编号:");
                    logDistribute.append(CpKey);
                    logDistribute.append(",同时给专家");
                    logDistribute.append("【"+staff.getName()+"】");
                    logDistribute.append("发起专家组长组织创新初评流程"+",");
                    logDistribute.append("专家组长初评编号:");
                    logDistribute.append(zfxzjzzKey);
                    processLogDistribute.setOptMsg(logDistribute.toString());
                    processLogService.update(processLogDistribute);



                    for (Map map1 : datas1) {
                        String expertCode = map1.get("expertCode").toString();
                        String awardType = map1.get("awardType").toString();
                        String processId = map1.get("processId").toString();
                        String pjAwardProcessId = map1.get("pjAwardProcessId").toString();
                        String oldAwardProcessId = map1.get("oldAwardProcessId").toString();
                        String year = (String) formDataService.getProcessFieldValue(Long.valueOf(oldAwardProcessId), "awardTaskYearText");
                        if ("创新组织奖".equals(awardType)) {
                            if (expertCodeSet.equals(expertCode)){
                                //汇总表中存储数据
                                ExpertGroupAssign expertGroupAssign = new ExpertGroupAssign();
                                expertGroupAssign.setProcessId(newProcessId);
                                expertGroupAssign.setAwardProcessId(pjAwardProcessId);
                                expertGroupAssign.setNewProcessId(processId);
                                expertGroupAssign.setExpertCode(expertCode);
                                expertGroupAssign.setAwardProcessIdSon(oldAwardProcessId);
                                expertGroupAssign.setParentProcessId(cPnewProcessId);
                                expertGroupAssign.setDominicaldirection("创新组织");
                                expertGroupAssign.setYear(year);
                                expertGroupAssignService.save(expertGroupAssign);
                            }
                        }
                    }
                    i++;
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
