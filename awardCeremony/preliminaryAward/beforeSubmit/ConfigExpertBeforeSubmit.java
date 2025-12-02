package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.beforeSubmit;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.AwardFormalService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpert;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertGroupAssign;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.AwardPreliminaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.ExpertGroupAssignService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardTaskDeclareService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.module.file.model.Attach;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:是否配置专家提交校验
 * 专家组长优秀专利奖初评流程
 * 专家组长组织创新初评流程
 * 主方向专家组长科学技术进步奖初评流程--包含次方向是否配置专家组长,主方向是否配置专家
 * 次方向专家组长科学技术进步奖初评流程--判断次方向是否配置专家组长和专家
 * </p>
 *
 * @author lsl
 */
public class ConfigExpertBeforeSubmit implements IBeforeSubmit {

    private final ExpertGroupAssignService expertGroupAssignService = (ExpertGroupAssignService) Constants.WEB_APPLICATION_CONTEXT.getBean("expertGroupAssignService");
    private final AwardPreliminaryService awardPreliminaryService = (AwardPreliminaryService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardPreliminaryService");

    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {

        if ("专家组长优秀专利奖初评流程".equals(pi.getPdName())) {
            List<ExpertGroupAssign> workloadInfos = expertGroupAssignService.getExpertGroupAssignData(pi.getId(), null);

            if (workloadInfos.size()>0) {
                List<AwardsExpert> expertListZZ = expertGroupAssignService.getAwardsExpert(workloadInfos.get(0).getYear(), "优秀专利奖", workloadInfos.get(0).getDominicaldirection());
                if (expertListZZ.size() == 0) {
                    return workloadInfos.get(0).getYear() + "年优秀专利奖未配置专家,请先去评奖专家组管理中配置";
                }

            }
        }

            if ("专家组长组织创新初评流程".equals(pi.getPdName())) {
                List<ExpertGroupAssign> workloadInfos = expertGroupAssignService.getExpertGroupAssignData(pi.getId(), null);

                if (workloadInfos.size()>0) {
                    List<AwardsExpert> expertListZZ = expertGroupAssignService.getAwardsExpert(workloadInfos.get(0).getYear(), "组织创新奖", workloadInfos.get(0).getDominicaldirection());
                    if (expertListZZ.size() == 0) {
                        return workloadInfos.get(0).getYear() + "年组织创新奖未配置专家,请先去评奖专家组管理中配置";
                    }
                }
            }

            if ("主方向专家组长科学技术进步奖初评流程".equals(pi.getPdName())) {
                //判断主方向是否有主专家,
                //判断次方向是否有专家组长

                String mainSciExpeGroupCollect = (String) formData.get("mainSciExpeGroupCollect");
                Map<String, Object>  map = JSON.parseObject(mainSciExpeGroupCollect, Map.class);
                List<Map> values =(List) map.get("values");
                for (Map value : values) {
                    String id = value.get("id").toString();
                    ExpertGroupAssign expertGroupAssign = expertGroupAssignService.get(Long.valueOf(id));
                    if (expertGroupAssign!=null){
                        String applicationArea = value.get("applicationArea").toString();
                        if("主方向".equals(applicationArea)){
                            List<AwardsExpert> expertListZZ = expertGroupAssignService.getAwardsExpert(expertGroupAssign.getYear(), "科学技术进步奖", expertGroupAssign.getDominicaldirection());
                            if (expertListZZ.size() == 0) {
                                return expertGroupAssign.getYear() + "年科学技术进步奖的业务领域为:"+expertGroupAssign.getDominicaldirection()+"未配置专家,请先去评奖专家组管理中配置";
                            }
                        }else {
                            AwardsExpert expert = awardPreliminaryService.getExpertByCondition("组长", "科学技术进步奖", expertGroupAssign.getSubalTerndirection(), expertGroupAssign.getYear());
                            if (expert==null){
                                return expertGroupAssign.getYear() + "年科学技术进步奖的业务领域为:"+expertGroupAssign.getSubalTerndirection()+"未配置专家组长,请先去评奖专家组管理中配置";
                            }
                        }
                    }


                }

            }

            if ("次方向专家组长科学技术进步奖初评流程".equals(pi.getPdName())) {
                List<ExpertGroupAssign> workloadInfos = expertGroupAssignService.getExpertGroupAssignData(pi.getId(), null);

                if (workloadInfos.size()>0) {
                    List<AwardsExpert> expertListZZ = expertGroupAssignService.getAwardsExpert(workloadInfos.get(0).getYear(), "科学技术进步奖", workloadInfos.get(0).getSubalTerndirection());
                    if (expertListZZ.size() == 0) {
                        return workloadInfos.get(0).getYear() + "年科学技术进步奖的业务领域为:"+workloadInfos.get(0).getSubalTerndirection()+"未配置专家,请先去评奖专家组管理中配置";
                    }
                }
            }
        return null;
    }
}
