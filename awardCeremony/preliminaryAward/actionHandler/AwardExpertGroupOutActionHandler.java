package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev3.innovationprojectsupplement.actionhandler.SaveInnovationSupplement;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.*;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.AwardScoringExperts;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertApproveTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertGroupAssign;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertReviewCollect;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.*;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.log4j.Logger;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.jpdl.el.impl.JbpmExpressionEvaluator;
import org.jbpm.taskmgmt.exe.TaskInstance;
import org.springframework.beans.BeanUtils;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:初评专家组长分配离开事件
 * </p>
 *
 * @author lsl
 */
public class AwardExpertGroupOutActionHandler implements ActionHandler {

    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final AwardScoringExpertsService awardScoringExpertsService = (AwardScoringExpertsService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardScoringExpertsService");
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final ProcessLogService processLogService = (ProcessLogService) Constants.WEB_APPLICATION_CONTEXT.getBean("processLogService");
    private final AwardPreliminaryService awardPreliminaryService = (AwardPreliminaryService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardPreliminaryService");
    private final ExpertApproveTableService expertApproveTableService = (ExpertApproveTableService) Constants.WEB_APPLICATION_CONTEXT.getBean("expertApproveTableService");
    private final FlowService flowService = (FlowService) Constants.WEB_APPLICATION_CONTEXT.getBean("flowService");
    private final ExpertGroupAssignService expertGroupAssignService = (ExpertGroupAssignService) Constants.WEB_APPLICATION_CONTEXT.getBean("expertGroupAssignService");
    private final ExpertReviewCollectService expertReviewCollectService = (ExpertReviewCollectService) Constants.WEB_APPLICATION_CONTEXT.getBean("expertReviewCollectService");
    private ExecutionContext executionContext;
    private static final Logger logger = Logger.getLogger(SaveInnovationSupplement.class);
    private final InnovateMainInfoService innovateMainInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateMainInfoService.class);


    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        final ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        TaskInstance taskInstance = executionContext.getTaskInstance();
        //发送--专家创新组织奖评审流程
        //例如:三个专家,两个创新组织奖, 发送三个专家创新组织奖评审流程,六个创新组织奖专家评审
        if ("专家组长创新组织奖初评流程".equals(processInfo.getPdName())) {
            List<ExpertGroupAssign> expertGroupAssignData = expertGroupAssignService.getExpertGroupAssignData(processInfo.getId(),null);
            if (expertGroupAssignData.size() > 0) {
                List<AwardsExpert> expertListZZ = expertGroupAssignService.getAwardsExpert(expertGroupAssignData.get(0).getYear(), "创新组织奖", expertGroupAssignData.get(0).getDominicaldirection());

                ProcessLog processLogDistribute2 = null;
                StringBuffer logDistribute2 = new StringBuffer();
                List<ProcessLog> logListDistribute2 = innovateMainInfoService.findProcessesLogs(processInfo.getId());
                if (!logListDistribute2.isEmpty()) {
                    processLogDistribute2 = logListDistribute2.get(logListDistribute2.size() - 1);
                }


                if (expertListZZ.size() > 0) {
                    for (AwardsExpert awardsExpert : expertListZZ) {
                        //发送三个专家创新组织奖评审流程
                        HashMap<String, Object> processData = formDataService.getProcessData(Long.valueOf(expertGroupAssignData.get(0).getAwardProcessId()));
                        processData.put("awardType", "创新组织奖");
                        //专家组长
                        Staff staff = userCenterService.getStaff(expertGroupAssignData.get(0).getExpertCode());
                        if (staff != null) {
                            processData.put("reqUser", staff.getCode());
                            processData.put("reqDept", staff.getUserOrgs());
                            processData.put("reqPhone", staff.getMobilePhone());
                            processData.put("reqMail", staff.getEmail());
                            processData.put("reqTime", sdf.format(new Date()));
                        }
                        String title = expertGroupAssignData.get(0).getYear() + "年-专家创新组织奖评审";
                        processData.put("&title", title);
                        processData.put("expertCode", awardsExpert.getExpertAccount());
                        String zfxzjzzKey = expertGroupAssignService.createExpertReviewKey(processInfo.getKey(), "专家创新组织奖评审流程','专家优秀专利奖评审流程','主方向专家科学技术进步奖评审流程','次方向专家科学技术进步奖评审流程");
                        String processName = "专家创新组织奖评审流程";
                        Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                        logger.info("专家创新组织评审流程数据参数============"+processData);
                        Long newProcessId = processService.create(flowId, -1L, processData);
                        ProcessInfo info = processService.get(newProcessId);
                        info.setTitle(title);
                        info.setKey(zfxzjzzKey);
                        processService.save(info);
                        ExpertApproveTable expertApproveTable = new ExpertApproveTable();
                        expertApproveTable.setProcessId(newProcessId);
                        expertApproveTable.setPProcessId(processInfo.getId());
                        expertApproveTableService.save(expertApproveTable);

                        //添加创新组织奖流程日志
                        ProcessLog processLogDistribute = null;
                        StringBuffer logDistribute = new StringBuffer();
                        List<ProcessLog> logListDistribute = innovateMainInfoService.findProcessesLogs(newProcessId);
                        if (!logListDistribute.isEmpty()) {
                            processLogDistribute = logListDistribute.get(logListDistribute.size() - 1);
                        }
                        logDistribute.append("处理了【专家组长任务分配】任务，");
                        logDistribute.append("给专家");
                        logDistribute.append("【"+awardsExpert.getExpertName()+"】");
                        logDistribute.append("发起了专家创新组织奖评审流程，");
                        logDistribute.append("专家评审编号:");
                        logDistribute.append(zfxzjzzKey);
                        processLogDistribute.setOptMsg(logDistribute.toString());
                        processLogService.update(processLogDistribute);


                        //专家组长优秀专利初评流程
                        logDistribute2.append("给专家");
                        logDistribute2.append("【"+awardsExpert.getExpertName()+"】");
                        logDistribute2.append("发起了专家创新组织奖评审流程，");
                        logDistribute2.append("专家评审编号:");
                        logDistribute2.append(zfxzjzzKey);



                        //发起创新组织奖专家评审流程
                        for (int i = 0; i < expertGroupAssignData.size(); i++) {
                             ExpertGroupAssign expertGroupAssignDatum = expertGroupAssignData.get(i);
                            HashMap<String, Object> formData = formDataService.getProcessData(Long.valueOf(expertGroupAssignDatum.getNewProcessId()));
                            String title1 = expertGroupAssignData.get(0).getYear() + "年-创新组织奖专家评审";
                            formData.put("&title", title1);
                            String zfxzjzzKey1 = expertGroupAssignService.createExpertReviewDetailKey(info.getKey(), i);
                            String processName1 = "创新组织奖专家评审流程";
                            formData.put("expert", awardsExpert.getExpertAccount());
                            formData.put("reviewScore", "0");
                            Long flowId1 = flowService.getProcessDefinitionDTO(processName1).getId();
                            logger.info("创新组织奖专家评审流程数据参数============"+formData);
                            Long newProcessId1 = processService.create(flowId1, -1L, formData);
                             ProcessInfo info1 = processService.get(newProcessId1);
                            info1.setTitle(title1);
                            info1.setKey(zfxzjzzKey1);
                            processService.save(info1);
                            ExpertReviewCollect expertReviewCollect = new ExpertReviewCollect();
                            expertReviewCollect.setAwardProcessIdSon(expertGroupAssignDatum.getNewProcessId());
                            expertReviewCollect.setReviewStatus("未处理");
                            expertReviewCollect.setPProcessId(newProcessId);
                            expertReviewCollect.setProcessId(newProcessId1);
                            expertReviewCollect.setAwardType("创新组织奖");
                            expertReviewCollect.setExpertCode(awardsExpert.getExpertAccount());
                            expertReviewCollectService.save(expertReviewCollect);
                            expertGroupAssignService.syncData(newProcessId1,Long.valueOf(expertGroupAssignDatum.getNewProcessId()));
                            expertGroupAssignDatum.setExpertReviewStatus("评审中");
                            expertGroupAssignService.update(expertGroupAssignDatum);


                            //添加创新组织奖流程日志
                            ProcessLog processLogDistribute1 = null;
                            StringBuffer logDistribute1 = new StringBuffer();
                            List<ProcessLog> logListDistribute1 = innovateMainInfoService.findProcessesLogs(newProcessId1);
                            if (!logListDistribute1.isEmpty()) {
                                processLogDistribute1 = logListDistribute1.get(logListDistribute1.size() - 1);
                            }
                            logDistribute1.append("处理了【专家组长任务分配】任务，");
                            logDistribute1.append("给专家");
                            logDistribute1.append("【"+awardsExpert.getExpertName()+"】");
                            logDistribute1.append("发起了专家创新组织奖评审流程，");
                            logDistribute1.append("专家评审编号:");
                            logDistribute1.append(zfxzjzzKey);
                            logDistribute1.append("，同时给");
                            logDistribute1.append("【"+awardsExpert.getExpertName()+"】");
                            logDistribute1.append("发起了创新组织奖专家评审流程，专家评审子编号：");
                            logDistribute1.append(zfxzjzzKey1);
                            processLogDistribute1.setOptMsg(logDistribute1.toString());
                            processLogService.update(processLogDistribute1);
                        }
                        //保存专家数据
                        AwardScoringExperts awardScoringExperts = new AwardScoringExperts();
                        awardScoringExperts.setProcessId(newProcessId);
                        awardScoringExperts.setCreateTime(new Date());
                        awardScoringExperts.setExpertId(awardsExpert.getId_());
                        awardScoringExpertsService.save(awardScoringExperts);
                    }
                }

                processLogDistribute2.setOptMsg(logDistribute2.toString());
                processLogService.update(processLogDistribute2);
            }
        }

        if ("专家组长优秀专利初评流程".equals(processInfo.getPdName())) {
            List<ExpertGroupAssign> expertGroupAssignData = expertGroupAssignService.getExpertGroupAssignData(processInfo.getId(),null);
            if (expertGroupAssignData.size() > 0) {
                List<AwardsExpert> expertListZZ = expertGroupAssignService.getAwardsExpert(expertGroupAssignData.get(0).getYear(), "优秀专利奖", expertGroupAssignData.get(0).getDominicaldirection());

                ProcessLog processLogDistribute2 = null;
                StringBuffer logDistribute2 = new StringBuffer();
                List<ProcessLog> logListDistribute2 = innovateMainInfoService.findProcessesLogs(processInfo.getId());
                if (!logListDistribute2.isEmpty()) {
                    processLogDistribute2 = logListDistribute2.get(logListDistribute2.size() - 1);
                }

                if (expertListZZ.size() > 0) {
                    for (AwardsExpert awardsExpert : expertListZZ) {
                        //发送三个专家优秀专利奖奖评审流程
                        HashMap<String, Object> processData = formDataService.getProcessData(Long.valueOf(expertGroupAssignData.get(0).getAwardProcessId()));
                        processData.put("awardType", "优秀专利奖");
                        //专家组长
                        Staff staff = userCenterService.getStaff(expertGroupAssignData.get(0).getExpertCode());
                        if (staff != null) {
                            processData.put("reqUser", staff.getCode());
                            processData.put("reqDept", staff.getUserOrgs());
                            processData.put("reqPhone", staff.getMobilePhone());
                            processData.put("reqMail", staff.getEmail());
                            processData.put("reqTime", sdf.format(new Date()));
                        }
                        String title = expertGroupAssignData.get(0).getYear() + "年-专家优秀专利奖评审";
                        processData.put("&title", title);
                        processData.put("expertCode", awardsExpert.getExpertAccount());
                        String zfxzjzzKey = expertGroupAssignService.createExpertReviewKey(processInfo.getKey(), "专家创新组织奖评审流程','专家优秀专利奖评审流程','主方向专家科学技术进步奖评审流程','次方向专家科学技术进步奖评审流程");
                        String processName = "专家优秀专利奖评审流程";
                        Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                        logger.info("专家优秀专利奖评审流程数据参数============"+processData);
                        Long newProcessId = processService.create(flowId, -1L, processData);
                        ProcessInfo info = processService.get(newProcessId);
                        info.setTitle(title);
                        info.setKey(zfxzjzzKey);
                        processService.save(info);
                        ExpertApproveTable expertApproveTable = new ExpertApproveTable();
                        expertApproveTable.setProcessId(newProcessId);
                        expertApproveTable.setPProcessId(processInfo.getId());
                        expertApproveTableService.save(expertApproveTable);

                        //专家优秀专利奖评审流程添加优秀专利奖流程日志
                        ProcessLog processLogDistribute = null;
                        StringBuffer logDistribute = new StringBuffer();
                        List<ProcessLog> logListDistribute = innovateMainInfoService.findProcessesLogs(newProcessId);
                        if (!logListDistribute.isEmpty()) {
                            processLogDistribute = logListDistribute.get(logListDistribute.size() - 1);
                        }
                        logDistribute.append("处理了【专家组长任务分配】任务，");
                        logDistribute.append("给专家");
                        logDistribute.append("【"+awardsExpert.getExpertName()+"】");
                        logDistribute.append("发起了专家优秀专利奖评审流程，");
                        logDistribute.append("专家评审编号:");
                        logDistribute.append(zfxzjzzKey);
                        processLogDistribute.setOptMsg(logDistribute.toString());
                        processLogService.update(processLogDistribute);


                        //专家组长优秀专利初评流程
                        logDistribute2.append("给专家");
                        logDistribute2.append("【"+awardsExpert.getExpertName()+"】");
                        logDistribute2.append("发起了专家优秀专利奖评审流程，");
                        logDistribute2.append("专家评审编号:");
                        logDistribute2.append(zfxzjzzKey);

                        for (int i = 0; i < expertGroupAssignData.size(); i++) {
                            ExpertGroupAssign expertGroupAssignDatum = expertGroupAssignData.get(i);
                            HashMap<String, Object> formData = formDataService.getProcessData(Long.valueOf(expertGroupAssignDatum.getNewProcessId()));
                            String title1 = expertGroupAssignData.get(0).getYear() + "年-优秀专利奖专家评审流程";
                            formData.put("&title", title1);
                            String zfxzjzzKey1 = expertGroupAssignService.createExpertReviewDetailKey(info.getKey(), i);
                            String processName1 = "优秀专利奖专家评审流程";
                            formData.put("expert", awardsExpert.getExpertAccount());
                            formData.put("reviewScore", "0");
                            Long flowId1 = flowService.getProcessDefinitionDTO(processName1).getId();
                            logger.info("优秀专利奖专家评审流程数据参数============"+formData);
                            Long newProcessId1 = processService.create(flowId1, -1L, formData);
                            ProcessInfo info1 = processService.get(newProcessId1);
                            info1.setTitle(title1);
                            info1.setKey(zfxzjzzKey1);
                            processService.save(info1);
                            ExpertReviewCollect expertReviewCollect = new ExpertReviewCollect();
                            expertReviewCollect.setAwardProcessIdSon(expertGroupAssignDatum.getNewProcessId());
                            expertReviewCollect.setReviewStatus("未处理");
                            expertReviewCollect.setPProcessId(newProcessId);
                            expertReviewCollect.setProcessId(newProcessId1);
                            expertReviewCollect.setAwardType("优秀专利奖");
                            expertReviewCollect.setExpertCode(awardsExpert.getExpertAccount());
                            expertReviewCollectService.save(expertReviewCollect);
                            expertGroupAssignService.syncDataFine(newProcessId1,Long.valueOf(expertGroupAssignDatum.getNewProcessId()));
                            expertGroupAssignDatum.setExpertReviewStatus("评审中");
                            expertGroupAssignService.update(expertGroupAssignDatum);

                            //添加优秀专利奖流程日志
                            ProcessLog processLogDistribute1 = null;
                            StringBuffer logDistribute1 = new StringBuffer();
                            List<ProcessLog> logListDistribute1 = innovateMainInfoService.findProcessesLogs(newProcessId1);
                            if (!logListDistribute1.isEmpty()) {
                                processLogDistribute1 = logListDistribute1.get(logListDistribute1.size() - 1);
                            }
                            logDistribute1.append("处理了【专家组长任务分配】任务，");
                            logDistribute1.append("给专家");
                            logDistribute1.append("【"+awardsExpert.getExpertName()+"】");
                            logDistribute1.append("发起了专家优秀专利奖评审流程，");
                            logDistribute1.append("专家评审编号:");
                            logDistribute1.append(zfxzjzzKey);
                            logDistribute1.append("，同时给");
                            logDistribute1.append("【"+awardsExpert.getExpertName()+"】");
                            logDistribute1.append("发起了优秀专利奖专家评审流程，专家评审子编号：");
                            logDistribute1.append(zfxzjzzKey1);
                            processLogDistribute1.setOptMsg(logDistribute1.toString());
                            processLogService.update(processLogDistribute1);
                        }
                        //保存专家数据
                        AwardScoringExperts awardScoringExperts = new AwardScoringExperts();
                        awardScoringExperts.setProcessId(newProcessId);
                        awardScoringExperts.setCreateTime(new Date());
                        awardScoringExperts.setExpertId(awardsExpert.getId_());
                        awardScoringExpertsService.save(awardScoringExperts);
                    }
                }

                processLogDistribute2.setOptMsg(logDistribute2.toString());
                processLogService.update(processLogDistribute2);
            }
        }

        if ("主方向专家组长科学技术进步奖初评流程".equals(processInfo.getPdName())) {
            //查询到主方向数据,主方向数据-发起  主方向专家科学技术进步奖评审流程  科学技术进步奖专家评审流程
            List<ExpertGroupAssign> expertGroupAssignDataMain = expertGroupAssignService.getExpertGroupAssignData(processInfo.getId(),"主方向");
            if (expertGroupAssignDataMain.size() > 0) {
                //主方向所有专家
                List<AwardsExpert> expertListZZ = expertGroupAssignService.getAwardsExpert(expertGroupAssignDataMain.get(0).getYear(), "科学技术进步奖", expertGroupAssignDataMain.get(0).getDominicaldirection());

                ProcessLog processLogDistribute2 = null;
                StringBuffer logDistribute2 = new StringBuffer();
                List<ProcessLog> logListDistribute2 = innovateMainInfoService.findProcessesLogs(processInfo.getId());
                if (!logListDistribute2.isEmpty()) {
                    processLogDistribute2 = logListDistribute2.get(logListDistribute2.size() - 1);
                }

                if (expertListZZ.size() > 0) {
                    for (AwardsExpert awardsExpert : expertListZZ) {
                        //发送三个主方向专家科学技术进步奖评审流程
                        HashMap<String, Object> processData = formDataService.getProcessData(Long.valueOf(expertGroupAssignDataMain.get(0).getAwardProcessId()));
                        processData.put("awardType", "科学技术进步奖");
                        //专家组长
                        Staff staff = userCenterService.getStaff(expertGroupAssignDataMain.get(0).getExpertCode());
                        if (staff != null) {
                            processData.put("reqUser", staff.getCode());
                            processData.put("reqDept", staff.getUserOrgs());
                            processData.put("reqPhone", staff.getMobilePhone());
                            processData.put("reqMail", staff.getEmail());
                            processData.put("reqTime", "");
                        }
                        String title = expertGroupAssignDataMain.get(0).getYear() + "年-主方向专家科学技术进步奖评审";
                        processData.put("&title", title);
                        processData.put("expertCode", awardsExpert.getExpertAccount());
                        String zfxzjzzKey = expertGroupAssignService.createExpertReviewKey(processInfo.getKey(), "专家创新组织奖评审流程','专家优秀专利奖评审流程','主方向专家科学技术进步奖评审流程','次方向专家科学技术进步奖评审流程");
                        String processName = "主方向专家科学技术进步奖评审流程";
                        Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                        logger.info("主方向专家科学技术进步奖评审流程参数============"+processData);
                        Long newProcessId = processService.create(flowId, -1L, processData);
                        ProcessInfo info = processService.get(newProcessId);
                        info.setTitle(title);
                        info.setKey(zfxzjzzKey);
                        processService.save(info);
                        ExpertApproveTable expertApproveTable = new ExpertApproveTable();
                        expertApproveTable.setProcessId(newProcessId);
                        expertApproveTable.setPProcessId(processInfo.getId());
                        expertApproveTableService.save(expertApproveTable);

                        //添加科学技术进步奖流程日志
                        ProcessLog processLogDistribute = null;
                        StringBuffer logDistribute = new StringBuffer();
                        List<ProcessLog> logListDistribute = innovateMainInfoService.findProcessesLogs(newProcessId);
                        if (!logListDistribute.isEmpty()) {
                            processLogDistribute = logListDistribute.get(logListDistribute.size() - 1);
                        }
                        logDistribute.append("处理了【专家组长任务分配】任务，");
                        logDistribute.append("给专家");
                        logDistribute.append("【"+awardsExpert.getExpertName()+"】");
                        logDistribute.append("发起了主方向专家科学技术进步奖评审流程，");
                        logDistribute.append("专家评审编号:");
                        logDistribute.append(zfxzjzzKey);
                        processLogDistribute.setOptMsg(logDistribute.toString());
                        processLogService.update(processLogDistribute);


                        //主方向专家科学技术进步奖评审流程
                        logDistribute2.append("给专家");
                        logDistribute2.append("【"+awardsExpert.getExpertName()+"】");
                        logDistribute2.append("发起了主方向专家科学技术进步奖评审流程，");
                        logDistribute2.append("专家评审编号:");
                        logDistribute2.append(zfxzjzzKey);


                        //发起科学技术进步奖专家评审流程
                        for (int i = 0; i < expertGroupAssignDataMain.size(); i++) {
                            ExpertGroupAssign expertGroupAssignDatum = expertGroupAssignDataMain.get(i);
                            HashMap<String, Object> formData = formDataService.getProcessData(Long.valueOf(expertGroupAssignDatum.getNewProcessId()));
                            String title1 = expertGroupAssignDataMain.get(0).getYear() + "年-科学技术进步奖专家评审流程";
                            formData.put("&title", title1);
                            String zfxzjzzKey1 = expertGroupAssignService.createExpertReviewDetailKey(info.getKey(), i);
                            String processName1 = "科学技术进步奖专家评审流程";
                            formData.put("expert", awardsExpert.getExpertAccount());
                            formData.put("reviewScore", "0");
                            Long flowId1 = flowService.getProcessDefinitionDTO(processName1).getId();
                            logger.info("科学技术进步奖专家评审流程数据参数============"+formData);
                            Long newProcessId1 = processService.create(flowId1, -1L, formData);
                            ProcessInfo info1 = processService.get(newProcessId1);
                            info1.setTitle(title1);
                            info1.setKey(zfxzjzzKey1);
                            processService.save(info1);
                            ExpertReviewCollect expertReviewCollect = new ExpertReviewCollect();
                            expertReviewCollect.setAwardProcessIdSon(expertGroupAssignDatum.getNewProcessId());
                            expertReviewCollect.setReviewStatus("未处理");
                            expertReviewCollect.setPProcessId(newProcessId);
                            expertReviewCollect.setProcessId(newProcessId1);
                            expertReviewCollect.setAwardType("科学技术进步奖");
                            expertReviewCollect.setExpertCode(awardsExpert.getExpertAccount());
                            expertReviewCollectService.save(expertReviewCollect);
                            expertGroupAssignService.syncDataScience(newProcessId1,Long.valueOf(expertGroupAssignDatum.getNewProcessId()));
                            expertGroupAssignDatum.setExpertReviewStatus("评审中");
                            expertGroupAssignService.update(expertGroupAssignDatum);

                            //添加科学技术进步奖流程日志
                            ProcessLog processLogDistribute1 = null;
                            StringBuffer logDistribute1 = new StringBuffer();
                            List<ProcessLog> logListDistribute1 = innovateMainInfoService.findProcessesLogs(newProcessId1);
                            if (!logListDistribute1.isEmpty()) {
                                processLogDistribute1 = logListDistribute1.get(logListDistribute1.size() - 1);
                            }
                            logDistribute1.append("处理了【专家组长任务分配】任务，");
                            logDistribute1.append("给专家");
                            logDistribute1.append("【"+awardsExpert.getExpertName()+"】");
                            logDistribute1.append("发起了主方向专家科学技术进步奖评审流程，");
                            logDistribute1.append("专家评审编号:");
                            logDistribute1.append(zfxzjzzKey);
                            logDistribute1.append("，同时给");
                            logDistribute1.append("【"+awardsExpert.getExpertName()+"】");
                            logDistribute1.append("发起了科学技术进步奖专家评审流程，专家评审子编号：");
                            logDistribute1.append(zfxzjzzKey1);
                            processLogDistribute1.setOptMsg(logDistribute1.toString());
                            processLogService.update(processLogDistribute1);
                        }
                        //保存专家数据
                        AwardScoringExperts awardScoringExperts = new AwardScoringExperts();
                        awardScoringExperts.setProcessId(newProcessId);
                        awardScoringExperts.setCreateTime(new Date());
                        awardScoringExperts.setExpertId(awardsExpert.getId_());
                        awardScoringExpertsService.save(awardScoringExperts);
                    }

                }

                processLogDistribute2.setOptMsg(logDistribute2.toString());
                processLogService.update(processLogDistribute2);
            }else {
                //这个地方主的方向没有,所以将当前流程直接关单
                processService.closeProcess(processInfo.getId());

            }
            //次方向数据  发起  次方向专家组长科学技术进步奖初评流程
            List<ExpertGroupAssign> expertGroupAssignDataNext = expertGroupAssignService.getExpertGroupAssignData(processInfo.getId(),"次方向");
            //将重复专家组长去重
            HashSet<HashMap<String,Object>> expertSet = new HashSet<HashMap<String,Object>>();
            //次方向有数据
            if (expertGroupAssignDataNext.size()>0){
                for (ExpertGroupAssign expertGroupAssign : expertGroupAssignDataNext) {
                    HashMap<String, Object> hashMap = new HashMap<String, Object>();
                    AwardsExpert expert = awardPreliminaryService.getExpertByCondition("组长", "科学技术进步奖", expertGroupAssign.getSubalTerndirection(), expertGroupAssign.getYear());
                    if (expert!=null){
                        //去重专家组长
                        hashMap.put("expert",expert.getExpertAccount());
                        hashMap.put("subalTerndirection",expertGroupAssign.getSubalTerndirection());
                        expertSet.add(hashMap);
                        expertGroupAssign.setExpertCode(expert.getExpertAccount());
                    }
                }
                String processIdData = expertGroupAssignDataNext.get(0).getAwardProcessIdSon();

                if (expertSet.size() > 0) {
                    Iterator<HashMap<String, Object>> iterator = expertSet.iterator();
                    while (iterator.hasNext()) {
                        //遍历专家
                        HashMap<String, Object> next = iterator.next();
                        //发起次方向专家组长科学技术进步奖初评流程
                        String expertCode = (String) next.get("expert");
                        String subalTerndirection = (String) next.get("subalTerndirection");
                        //发起科学专家组长任务
                        String awardTaskYear = (String) formDataService.getProcessFieldValue(Long.valueOf(processIdData), "awardTaskYearText");
                        String awardTaskName = (String) formDataService.getProcessFieldValue(Long.valueOf(processIdData), "awardTaskName");
                        Object taskEndTime =  formDataService.getProcessFieldValue(Long.valueOf(processIdData), "taskEndTime");
                        String title = awardTaskYear.toString() + "年-专家组长科学技术进步奖初评";
                        String zfxzjzzKey = expertGroupAssignService.createDistributeKeyNext();
                        String processName = "次方向专家组长科学技术进步奖初评流程";
                        Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                        Map<String, Object> formData = new HashMap<String, Object>();
                        formData.put("awardTaskYearText",awardTaskYear);
                        formData.put("awardTaskName",awardTaskName);
                        formData.put("taskEndTimeActual",sdf.format(taskEndTime));
                        formData.put("awardType","科学技术进步奖");
                        formData.put("&title", title);
                        Staff staff = userCenterService.getStaff(expertCode);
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

                        //添加科学技术进步奖流程日志
                        ProcessLog processLogDistribute = null;
                        StringBuffer logDistribute = new StringBuffer();
                        List<ProcessLog> logListDistribute = innovateMainInfoService.findProcessesLogs(newProcessId);
                        if (!logListDistribute.isEmpty()) {
                            processLogDistribute = logListDistribute.get(logListDistribute.size() - 1);
                        }
                        logDistribute.append("处理了【专家组长任务分配】任务，");
                        logDistribute.append("给次方向专家组长");
                        logDistribute.append("【"+staff.getName()+"】");
                        logDistribute.append("发起次方向专家组长初评流程，");
                        logDistribute.append("专家组长初评编号:");
                        logDistribute.append(zfxzjzzKey);
                        processLogDistribute.setOptMsg(logDistribute.toString());
                        processLogService.update(processLogDistribute);

                        for (ExpertGroupAssign expertGroupAssign : expertGroupAssignDataNext) {
                            //专家账号相同的数据
                            if (expertCode.equals(expertGroupAssign.getExpertCode()) && subalTerndirection.equals(expertGroupAssign.getSubalTerndirection())){
                                ExpertGroupAssign expertGroupAssignNew = new ExpertGroupAssign();
                                BeanUtils.copyProperties(expertGroupAssign, expertGroupAssignNew);
                                expertGroupAssignNew.setId_(null);
                                expertGroupAssignNew.setProcessId(newProcessId);
                                expertGroupAssignNew.setParentId(processInfo.getId());
                                expertGroupAssignService.save(expertGroupAssignNew);
                            }
                        }
                    }
                    }
            }
        }

        if ("次方向专家组长科学技术进步奖初评流程".equals(processInfo.getPdName())) {
            List<ExpertGroupAssign> expertGroupAssignDataNext = expertGroupAssignService.getExpertGroupAssignData(processInfo.getId(),null);
            if (expertGroupAssignDataNext.size() > 0) {
                //次方向所有专家
                List<AwardsExpert> expertListZZ = expertGroupAssignService.getAwardsExpert(expertGroupAssignDataNext.get(0).getYear(), "科学技术进步奖", expertGroupAssignDataNext.get(0).getSubalTerndirection());

                ProcessLog processLogDistribute2 = null;
                StringBuffer logDistribute2 = new StringBuffer();
                List<ProcessLog> logListDistribute2 = innovateMainInfoService.findProcessesLogs(processInfo.getId());
                if (!logListDistribute2.isEmpty()) {
                    processLogDistribute2 = logListDistribute2.get(logListDistribute2.size() - 1);
                }


                if (expertListZZ.size() > 0) {
                    for (AwardsExpert awardsExpert : expertListZZ) {
                        //发送三个主方向专家科学技术进步奖评审流程
                        HashMap<String, Object> processData = formDataService.getProcessData(Long.valueOf(expertGroupAssignDataNext.get(0).getAwardProcessId()));
                        processData.put("awardType", "科学技术进步奖");
                        //专家组长
                        Staff staff = userCenterService.getStaff(expertGroupAssignDataNext.get(0).getExpertCode());
                        if (staff != null) {
                            processData.put("reqUser", staff.getCode());
                            processData.put("reqDept", staff.getUserOrgs());
                            processData.put("reqPhone", staff.getMobilePhone());
                            processData.put("reqMail", staff.getEmail());
                            processData.put("reqTime", sdf.format(new Date()));
                        }
                        String title = expertGroupAssignDataNext.get(0).getYear() + "年-次方向专家科学技术进步奖评审";
                        processData.put("&title", title);
                        processData.put("expertCode", awardsExpert.getExpertAccount());
                        String zfxzjzzKey = expertGroupAssignService.createExpertReviewKey(processInfo.getKey(), "专家创新组织奖评审流程','专家优秀专利奖评审流程','主方向专家科学技术进步奖评审流程','次方向专家科学技术进步奖评审流程");
                        String processName = "次方向专家科学技术进步奖评审流程";
                        Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                        logger.info("次方向专家科学技术进步奖评审流程参数============"+processData);
                        Long newProcessId = processService.create(flowId, -1L, processData);
                        ProcessInfo info = processService.get(newProcessId);
                        info.setTitle(title);
                        info.setKey(zfxzjzzKey);
                        processService.save(info);
                        ExpertApproveTable expertApproveTable = new ExpertApproveTable();
                        expertApproveTable.setProcessId(newProcessId);
                        expertApproveTable.setPProcessId(processInfo.getId());
                        expertApproveTableService.save(expertApproveTable);

                        //添加科学技术进步奖流程日志
                        ProcessLog processLogDistribute1 = null;
                        StringBuffer logDistribute1 = new StringBuffer();
                        List<ProcessLog> logListDistribute1 = innovateMainInfoService.findProcessesLogs(newProcessId);
                        if (!logListDistribute1.isEmpty()) {
                            processLogDistribute1 = logListDistribute1.get(logListDistribute1.size() - 1);
                        }
                        logDistribute1.append("处理了【专家组长任务分配】任务，");
                        logDistribute1.append("给专家");
                        logDistribute1.append("【"+staff.getName()+"】");
                        logDistribute1.append("发起了次方向专家科学技术进步奖评审流程，");
                        logDistribute1.append("专家评审编号:");
                        logDistribute1.append(zfxzjzzKey);
                        processLogDistribute1.setOptMsg(logDistribute1.toString());
                        processLogService.update(processLogDistribute1);


                        //专家组长优秀专利初评流程
                        logDistribute2.append("给专家");
                        logDistribute2.append("【"+awardsExpert.getExpertName()+"】");
                        logDistribute2.append("发起了次方向专家科学技术进步奖评审流程，");
                        logDistribute2.append("专家评审编号:");
                        logDistribute2.append(zfxzjzzKey);

                        //发起科学技术进步奖专家评审流程
                        for (int i = 0; i < expertGroupAssignDataNext.size(); i++) {
                            ExpertGroupAssign expertGroupAssignDatum = expertGroupAssignDataNext.get(i);
                            HashMap<String, Object> formData = formDataService.getProcessData(Long.valueOf(expertGroupAssignDatum.getNewProcessId()));
                            String title1 = expertGroupAssignDataNext.get(0).getYear() + "年-科学技术进步奖专家评审流程";
                            formData.put("&title", title1);
                            String zfxzjzzKey1 = expertGroupAssignService.createExpertReviewDetailKey(info.getKey(), i);
                            String processName1 = "科学技术进步奖专家评审流程";
                            formData.put("expert", awardsExpert.getExpertAccount());
                            formData.put("reviewScore", "0");
                            Long flowId1 = flowService.getProcessDefinitionDTO(processName1).getId();
                            logger.info("科学技术进步奖专家评审流程数据参数============"+formData);
                            Long newProcessId1 = processService.create(flowId1, -1L, formData);
                            ProcessInfo info1 = processService.get(newProcessId1);
                            info1.setTitle(title1);
                            info1.setKey(zfxzjzzKey1);
                            processService.save(info1);
                            ExpertReviewCollect expertReviewCollect = new ExpertReviewCollect();
                            expertReviewCollect.setAwardProcessIdSon(expertGroupAssignDatum.getNewProcessId());
                            expertReviewCollect.setReviewStatus("未处理");
                            expertReviewCollect.setPProcessId(newProcessId);
                            expertReviewCollect.setProcessId(newProcessId1);
                            expertReviewCollect.setAwardType("科学技术进步奖");
                            expertReviewCollect.setExpertCode(awardsExpert.getExpertAccount());
                            expertReviewCollectService.save(expertReviewCollect);
                            expertGroupAssignService.syncDataScience(newProcessId1,Long.valueOf(expertGroupAssignDatum.getNewProcessId()));
                            expertGroupAssignDatum.setExpertReviewStatus("评审中");
                            expertGroupAssignService.update(expertGroupAssignDatum);

                            //添加优秀专利奖流程日志
                            ProcessLog processLogDistribute = null;
                            StringBuffer logDistribute = new StringBuffer();
                            List<ProcessLog> logListDistribute = innovateMainInfoService.findProcessesLogs(newProcessId1);
                            if (!logListDistribute.isEmpty()) {
                                processLogDistribute = logListDistribute.get(logListDistribute.size() - 1);
                            }
                            logDistribute.append("处理了【专家组长任务分配】任务，");
                            logDistribute.append("给专家");
                            logDistribute.append("【"+awardsExpert.getExpertName()+"】");
                            logDistribute.append("发起了次方向专家科学技术进步奖评审流程，");
                            logDistribute.append("专家评审编号:");
                            logDistribute.append(zfxzjzzKey);
                            logDistribute.append("，同时给");
                            logDistribute.append("【"+awardsExpert.getExpertName()+"】");
                            logDistribute.append("发起了科学技术进步奖专家评审流程，专家评审子编号：");
                            logDistribute.append(zfxzjzzKey1);
                            processLogDistribute.setOptMsg(logDistribute.toString());
                            processLogService.update(processLogDistribute);
                        }
                        //保存专家数据
                        AwardScoringExperts awardScoringExperts = new AwardScoringExperts();
                        awardScoringExperts.setProcessId(newProcessId);
                        awardScoringExperts.setCreateTime(new Date());
                        awardScoringExperts.setExpertId(awardsExpert.getId_());
                        awardScoringExpertsService.save(awardScoringExperts);
                    }
                }

                processLogDistribute2.setOptMsg(logDistribute2.toString());
                processLogService.update(processLogDistribute2);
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
