package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.controller;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.MessageMaintenanceService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.ProcessSelectedExpertService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.SelectedExpertService;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:入选专家
 * </p>
 *
 * @author liZhiRong
 */
@Controller
@RequestMapping(value = "selectedExperts.do")
public class SelectedExpertsController {

    @Autowired
    private SelectedExpertService selectedExpertService;
    @Autowired
    private ProcessSelectedExpertService processSelectedExpertService;
    @Autowired
    private MessageMaintenanceService messageMaintenanceService;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private ProcessService processService;

    @ResponseBody
    @RequestMapping(params = "method=getEffectiveExperts")
    public List<Map<String, Object>> getEffectiveExperts(HttpServletRequest req, HttpServletResponse resp){
        List<Map<String, Object>> mapList = selectedExpertService.getEffectiveExperts();
        return mapList;
    }

    @ResponseBody
    @RequestMapping(params = "method=getExpertsByProcessId")
    public List<Map<String, Object>> getExpertsByProcessId(HttpServletRequest req, HttpServletResponse resp){
        String processId = req.getParameter("processId");
        String pageType = req.getParameter("pageType");
        ProcessInfo processInfo = processService.get(Long.valueOf(processId));
        if (pageType.equals("0") || "总工信息预发起".equals(processInfo.getTaskName())){
            //说明是新建页面，那么需要把之前沉淀的数据回显 预发起环节也需要回显数据层
            String staffAccount = null;
            try {
                staffAccount = userCenterService.getCurrentStaffAccount();
            } catch (NotLoginException e) {
                e.printStackTrace();
            }
            List<Map<String, Object>> mapList = messageMaintenanceService.getExpertsByStaffCode(staffAccount);
            return mapList;
        }else {
            List<Map<String, Object>> mapList = processSelectedExpertService.getExpertsByProcessId(Long.valueOf(processId));
            return mapList;
        }
    }

    @ResponseBody
    @RequestMapping(params = "method=getSelectedExpertsConfig")
    public List<Map<String, Object>> getSelectedExpertsConfig(HttpServletRequest request, HttpServletResponse response) {
        String state = request.getParameter("state");
        return selectedExpertService.getSelectedExpertsConfig(state);
    }

    /**
     * 修改总工库研发单位
     * @param request
     * @param response
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=updateSelectedExpertsConfig")
    public Map<String, Object> updateSelectedExpertsConfig(HttpServletRequest request){
        String data = request.getParameter("data");
        String isChecked = request.getParameter("isChecked");
        return selectedExpertService.updateSelectedExpertsConfig(data,isChecked);
    }

}
