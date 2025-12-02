package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.controller;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ResearchDeUnit;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.ResearchDeUnitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:总工库研发单位配置
 * </p>
 *
 * @author liZhiRong
 */
@Controller
@RequestMapping(value = "researchDeUnit.do")
public class ResearchDeUnitController {

    @Autowired
    private ResearchDeUnitService researchDeUnitService;

    @ResponseBody
    @RequestMapping(params = "method=getResearchDeUnitList")
    public List<Map<String, Object>> getResearchDeUnitList() {
        List<ResearchDeUnit> list = researchDeUnitService.getResearchDeUnitList();
        List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();

        if (list.size() > 0 && list != null) {
            for (int i = 0; i < list.size(); i++) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("id", list.get(i).getId());
                map.put("name", list.get(i).getUnitName());
                listMap.add(map);
            }
        }
        return listMap;
    }

    @ResponseBody
    @RequestMapping(params = "method=getZgkRdUnitConfig")
    public List<Map<String, Object>> getZgkRdUnitConfig(HttpServletRequest request, HttpServletResponse response) {
        String state = request.getParameter("state");
        return researchDeUnitService.getZgkRdUnitConfig(state);
    }

    /**
     * 总工信息审批查询-研发单位枚举值
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getResearchAndDeUnit")
    public List<Map<String, Object>> getResearchAndDeUnit() {
        List<Map<String, String>> mapList = researchDeUnitService.getResearchAndDeUnit();
        List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
        for (Map<String, String> map1 : mapList) {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("id", map1.get("UNITID"));
            map.put("name", map1.get("UNIT_NAME"));
            listMap.add(map);
        }
        return listMap;
    }

    /**
     * 修改总工库研发单位
     * @param request
     * @param response
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=updateResearchDeUnitConfig")
    public Map<String, Object> updateResearchDeUnitConfig(HttpServletRequest request){
        String data = request.getParameter("data");
        String isChecked = request.getParameter("isChecked");
        return researchDeUnitService.updateResearchDeUnitConfig(data,isChecked);
    }
}
