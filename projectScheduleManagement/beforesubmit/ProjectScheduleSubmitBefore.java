package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.beforesubmit;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractFile;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractInfo;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectManageFile;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ContractFileService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ContractInfoService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ProjectManageFileService;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:项目进度管理下所有流程通用的提交校验（主要是校验附件有没有上传）
 * </p>
 *
 * @author liZhiRong
 */
public class ProjectScheduleSubmitBefore implements IBeforeSubmit {

    private final ProjectManageFileService projectManageFileService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProjectManageFileService.class);
    private final ContractInfoService contractInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(ContractInfoService.class);
    private final ContractFileService contractFileService = Constants.WEB_APPLICATION_CONTEXT.getBean(ContractFileService.class);

    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {
        Long processId = pi.getId();
        String pdName = pi.getPdName();
        Object isItCompleted = formData.get("isItCompleted");//是否完成
        if (pdName.equals("实施方案进度填报任务流程")){
            if (isItCompleted.equals("是")){
                //当实施方案是否完成选择“是”提交，实施方案和实施方案评审记录为必传项
                ProjectManageFile pm1 = projectManageFileService.getProjectManageFileByProcessIdAndAttachType(processId, "实施方案");
                //需求调整实施方案评审记录为非必传
                //ProjectManageFile pm2 = projectManageFileService.getProjectManageFileByProcessIdAndAttachType(processId, "实施方案评审记录");
                if (pm1 == null){
                    return "当实施方案是否完成选择“是”提交，实施方案为必传项";
                }
            }
        }else if (pdName.equals("技术规范书进度填报任务流程")){
            if (isItCompleted.equals("是")){
                //当技术规范书是否完成选择“是”提交，技术规范书和技术规范书评审记录为必传项
                ProjectManageFile pm1 = projectManageFileService.getProjectManageFileByProcessIdAndAttachType(processId, "技术规范书");
                //需求调整技术规范书评审记录为非必传
                //ProjectManageFile pm2 = projectManageFileService.getProjectManageFileByProcessIdAndAttachType(processId, "技术规范书评审记录");
                if (pm1 == null){
                    return "当技术规范书是否完成选择“是”提交，技术规范书为必传项";
                }
            }
        }else if (pdName.equals("合同签订进度填报任务流程")){
            if (isItCompleted.equals("是")){
                //合同签订是否完成选择“是”时,每条合同后需上传合同扫描件，为上传附件组件，必传
                List<ContractInfo> contractInfoList = contractInfoService.getContractInfoByProcessId(processId);
                if (contractInfoList == null){
                    return "未添加合同信息";
                }else {
                    for (ContractInfo contractInfo : contractInfoList) {
                        List<ContractFile> contractFileList = contractFileService.getContractFileByContractId(contractInfo.getId_());
                        if (contractFileList.size()==0){
                            return "每条合同后需上传合同扫描件";
                        }
                    }
                }
            }
        }else if (pdName.equals("项目结项进度填报任务流程")){
            if (isItCompleted.equals("是")){
                //当技术规范书是否完成选择“是”提交，技术规范书和技术规范书评审记录为必传项
                ProjectManageFile pm1 = projectManageFileService.getProjectManageFileByProcessIdAndAttachType(processId, "项目结项评审书");
                ProjectManageFile pm2 = projectManageFileService.getProjectManageFileByProcessIdAndAttachType(processId, "项目结项评审意见");
                ProjectManageFile pm3 = projectManageFileService.getProjectManageFileByProcessIdAndAttachType(processId, "成果输出计划书");
                ProjectManageFile pm4 = projectManageFileService.getProjectManageFileByProcessIdAndAttachType(processId, "研发成果年度评价");
                ProjectManageFile pm5 = projectManageFileService.getProjectManageFileByProcessIdAndAttachType(processId, "合作伙伴评价");
                if (pm1 == null || pm2 == null || pm3 == null || pm4 == null || pm5 == null){
                    return "当项目结项是否完成选择“是”提交，所有附件信息为必传项";
                }
            }
        }
        return null;
    }
}
