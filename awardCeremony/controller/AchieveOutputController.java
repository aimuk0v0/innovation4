package com.ultra.uflow.extend.innovatev4.awardCeremony.controller;

import com.ultra.uflow.extend.innovatev4.awardCeremony.model.ScienceProjectRateListTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AchieveOutputService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.PromotionStatusTechnologicalAchievementsService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.ReserchProjectListService;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.List;

/**
 * @author lizhancheng
 * @date 2024 11 21 上午 09:44
 */
@Controller
@RequestMapping(value = "achieveOutputController.do")
public class AchieveOutputController {

    @Autowired
    private AchieveOutputService achieveOutputService;
    @Autowired
    private ReserchProjectListService reserchProjectListService;
    @Autowired
    private PromotionStatusTechnologicalAchievementsService promotionStatusTechnologicalAchievementsService;
    @ResponseBody
    @RequestMapping(params = "method=getAwardSituationTableProjectName")
    public List<HashMap<String, Object>> getAwardSituationTableProjectName(Long processId) {
        String pProcessId = promotionStatusTechnologicalAchievementsService.pProcessIdByProcessId(processId);
        return reserchProjectListService.getSelect(Long.valueOf(pProcessId));
    }


    @ResponseBody
    @RequestMapping(params = "method=awardProjectName")
    public HashMap<String,Object> awardProjectName(Long processId, String name) {
        return achieveOutputService.awardProjectName(processId, name);
    }

}
