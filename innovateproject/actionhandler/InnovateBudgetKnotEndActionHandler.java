/*
 * FileName: InnovateCityKnotEndActionHandler.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.innovateproject.actionhandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.constants.ProcessOperation;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateChildInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateChildInfoService;
import com.ultra.uflow.module.file.model.ProcessAttach;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * Description: 创新项目子流程结题
 * </p>
 *
 * @author liusl
 * @version 4.1

 * <p>
 * History: 
 *
 * Date                     Author         Version     Description
 * ---------------------------------------------------------------------------------
 * 2022-6 上午10:32:55          liusl        4.1         To create
 * </p>
 *
 * @since 
 * @see     
 */
public class InnovateBudgetKnotEndActionHandler implements ActionHandler {

    private static final long serialVersionUID = 1L;
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final ProcessLogService logService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);
    private final InnovateChildInfoService innovateChildInfoService = (InnovateChildInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateChildInfoService");
    private final InnovateBudgetInfoService innovateBudgetInfoService = (InnovateBudgetInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateBudgetInfoService");


    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        /**
         * 结束事件修改子任务的主表信息
         * 添加状态(本流程的状态记录为1)
         * 根据状态判断是否推主流程
         * (不包含自己，如果其他子流程的状态全部为1，则推主流程到发起人结题
         * 否则，不做任何处理)
         * */
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        TaskInstance taskInstance = executionContext.getTaskInstance();
        Long childPiid = processInfo.getId();

        InnovateChildInfo currentMember = innovateChildInfoService.findInnovateInfoByProcessId(childPiid);

        currentMember.setStatus("1"); //已完成
        innovateChildInfoService.update(currentMember);

        //获取主流程ID，通过主流程ID 获取多有的子流程主表，判断所有的子流程是都结束了
        Long mainProcessId = currentMember.getPrimaryProcessId();
        ProcessInfo mainProcess = processService.get(mainProcessId);
        List<InnovateChildInfo> members = innovateChildInfoService.getGroupMemberInfoByProcess(mainProcessId);
        Boolean isSignal = true;
        if (members != null && !members.isEmpty()) {
            for (int i = 0; i < members.size(); i++) {
                InnovateChildInfo member = members.get(i);
                //对本子流程不做判断
                if (member.getProcessId().longValue() == childPiid) {
                    continue;
                }
                    //如果有一个子流程没有完成，则不推主流程
                if ("0".equals(member.getStatus()) ) {
                    isSignal = false;
                }
            }
        }
        if (isSignal) {
            //推主流程到发起人结题
            processService.signal(mainProcessId, "提交至发起人结题");
            //修改主表状态
            InnovativeInfo innovateMainInfo = innovateBudgetInfoService.findMainInfoByProcessId(mainProcessId);
            innovateMainInfo.setCurrenTask("发起人结题");//当前任务
            innovateMainInfo.setCurrenHandler(innovateMainInfo.getCurrenHandler());//当前处理人即发起人
            innovateMainInfo.setCurrentLink("发起人结题");//当前环节
            innovateBudgetInfoService.update(innovateMainInfo);

        }

        //将子流程附件保存到主流程
        List<ProcessAttach> attachByInfoName = innovateChildInfoService.getProcessAttach(processInfo.getId());//子流程附件
        if(attachByInfoName.size()>0){
            for (int i = 0; i < attachByInfoName.size(); i++) {
                ProcessAttach processAttach = new ProcessAttach();
                processAttach.setProcessInfo(mainProcessId);
                processAttach.setFileName(attachByInfoName.get(i).getFileName());
                processAttach.setAttachId(attachByInfoName.get(i).getAttachId());
                processAttach.setMark(attachByInfoName.get(i).getMark());
                processAttach.setTaskName(attachByInfoName.get(i).getTaskName());
                processAttach.setStates(attachByInfoName.get(i).getStates());
                if(attachByInfoName.get(i).getTaskName().equals("承接")||attachByInfoName.get(i).getTaskName().equals("结题")){
                    innovateChildInfoService.saveAttach(processAttach);
                }

            }
        }
    }
}
