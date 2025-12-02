package com.ultra.uflow.extend.innovatev4.achievementBase.controller;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.extrafunc.po.RspBody;
import com.ultra.uflow.extend.innovatev2.service.ZlTaskService;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.TecAchieveConfigTable;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.TecAchieveConfigTableService;
import com.ultra.uflow.integration.pasm.model.Staff4Sv;
import com.ultra.uflow.integration.pasm.service.StaffService;
import com.ultra.uflow.module.processConfig.model.ProcessConfig;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/innovateV4/tecAchieveConfigTable")
public class TecAchieveConfigTableController {
    private static Logger logger = Logger.getLogger(TecAchieveConfigTableController.class);
    @Autowired
    private TecAchieveConfigTableService tecAchieveConfigTableService;
    @Autowired
    private StaffService staffService;
    /**
     *  获取科技创新接口人配置列表
     * @param req
     * @param resp
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping("/listtecAchieveConfigTable.do")
    public  Map<String, Object>  listtecAchieveConfigTable(HttpServletRequest req, HttpServletResponse resp, int pageNo, int pageSize) throws NotLoginException {
        String deptId = req.getParameter("deptId");
        String expertCode = req.getParameter("expertCode");
        String type = req.getParameter("type");
        Staff4Sv staff = staffService.findUserByAccount(expertCode);
        Page page = tecAchieveConfigTableService.listtecAchieveConfigTable(deptId, expertCode, pageNo, pageSize,type);
        List<HashMap<String, Object>> ListData = page.getData();
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());

        map.put("rows", ListData);
        return map;

    }
    @ResponseBody
    @RequestMapping("/deleteConfig.do")
    public Map<String, Object> deleteExperts(String id) {
        Map<String, Object> result = new HashMap<String, Object>();
        String status = tecAchieveConfigTableService.deleteConfig(id);
        if ("0".equals(status)) {
            //成功
            result.put("success", "true");

        } else {
            result.put("success", "false");
        }

        return result;
    }
    /**
     * 保存配置
     * @param req
     * @param resp
     * @return
     * @throws Exception
     */
    @ResponseBody
    @RequestMapping("/saveConfig.do")
    public RspBody saveConfig(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        RspBody<Object> rspBody = null;
        String expertCode = req.getParameter("expertCode");
        String type = req.getParameter("type");
        String deptId = req.getParameter("deptId");
        if(!StringUtils.isNotBlank(expertCode)){
            rspBody = new RspBody<Object>(500, "请选择人员",null);
            return rspBody;
        }
        if(!StringUtils.isNotBlank(deptId)){
            rspBody = new RspBody<Object>(500, "请选择部门",null);
            return rspBody;
        }
        TecAchieveConfigTable tecAchieveConfigTable = new TecAchieveConfigTable();
        tecAchieveConfigTable.setExpertCode(expertCode);
        tecAchieveConfigTable.setDeptId(deptId);
        tecAchieveConfigTable.setType_(type);
        rspBody = tecAchieveConfigTableService.saveConfig(tecAchieveConfigTable);

        return rspBody;
    }
    /**
     * 保存配置
     * @param req
     * @param resp
     * @return
     * @throws Exception
     */
    @ResponseBody
    @RequestMapping("/update.do")
    public RspBody update(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        Map<String,String> map = new HashMap<String,String>();
        String expertCode = req.getParameter("expertCode");

        String deptId = req.getParameter("deptId");
        String type = req.getParameter("type");
        String id = req.getParameter("id");
        TecAchieveConfigTable tecAchieveConfigTable = new TecAchieveConfigTable();
        tecAchieveConfigTable.setExpertCode(expertCode);

        tecAchieveConfigTable.setDeptId(deptId);

        tecAchieveConfigTable.setType_(type);
        tecAchieveConfigTable.setId_(Long.parseLong(id));
        RspBody result = tecAchieveConfigTableService.updateConfig(tecAchieveConfigTable);
        return result;
    }
}
