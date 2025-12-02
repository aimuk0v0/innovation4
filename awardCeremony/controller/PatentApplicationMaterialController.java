package com.ultra.uflow.extend.innovatev4.awardCeremony.controller;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.PatentApplicationMaterialService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.PromotionStatusTechnologicalAchievementsService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.workloadReport2.service.WorkloadReportThresholdValueService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.sys.model.DomainValue;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lizhancheng
 * @date 2024 11 04 上午 10:05
 */
@Controller
@RequestMapping(value = "/PatentApplicationMaterial.do")
public class PatentApplicationMaterialController {
    @Autowired
    private PatentApplicationMaterialService patentApplicationMaterialService;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private InnovateBudgetSearchservice innovateBudgetSearchservice;
    @Autowired
    private PromotionStatusTechnologicalAchievementsService promotionStatusTechnologicalAchievementsService;


    @ResponseBody
    @RequestMapping(params = "method=selectUserCity")
    public Map<String,String> selectUserCity(HttpServletRequest request, HttpServletResponse response)throws NotLoginException {
        Map<String,String> map = patentApplicationMaterialService.selectUserCity();
        return map;
    }


    @ResponseBody
    @RequestMapping(params = "method=promotionInnovativeAchievements")
    public Map<String,Object> promotionInnovativeAchievements(HttpServletRequest request, HttpServletResponse response){
        String processId = request.getParameter("processId");
        return promotionStatusTechnologicalAchievementsService.promotionInnovativeAchievements(processId);
    }


    /**
     * 查询省份下多少个地市
     * @param request
     * @param response
     */
    @ResponseBody
    @RequestMapping(params = "method=selectNum")
    public Map<String,Object> selectNum(HttpServletRequest request, HttpServletResponse response) {
        String deptId = request.getParameter("deptId");
        return patentApplicationMaterialService.selectNum(deptId);
    }


    /**
     * 查询评奖配置-地市分公司数量
     * @param request
     * @param response
     */
    @ResponseBody
    @RequestMapping(params = "method=getAwardConfigurationCity")
    public Map<String,Object> getAwardConfigurationCity(HttpServletRequest request, HttpServletResponse response) {
        String deptId = request.getParameter("deptId");
        return patentApplicationMaterialService.getAwardConfigurationCity(deptId);
    }


    /**
     * 获取中国铁塔下31个省分公司或地市公司
     * @param sign  标记
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getOrgTreeByUser")
    public List<Map<String, Object>> getOrgTreeByUser(String sign) {
        List<DomainValue> result = new ArrayList<DomainValue>();
        List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
        List<String> creatUnitCode = new ArrayList<String>();
        Staff staff = null;
        try {
            staff = userCenterService.getCurrentStaff();
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        String id="1";
        if (staff!=null) {
            if("sf".equals(sign)){
                //中国铁塔下面的
               id="100000";
            }else {
                String deptId = staff.getDeptId();
                creatUnitCode = patentApplicationMaterialService.getCreatUnitCodeById(deptId);
            }
        }

        if (creatUnitCode.size()>0){
            id=creatUnitCode.get(0);
        }
        List<Map<String, Object>> mapList = null;
        if ("sf".equals(sign)){
            mapList = patentApplicationMaterialService.queryOrgSFById(id);
        }else {
            mapList = patentApplicationMaterialService.queryOrgDSById(id);
        }
        for (int i = 0; i < mapList.size(); i++) {
            DomainValue domainValue = new DomainValue();
            domainValue.setValue(mapList.get(i).get("ID_").toString());
            domainValue.setValueMeaning(mapList.get(i).get("ORG_NAME").toString());
            domainValue.setWay(mapList.get(i).get("ORG_NAME").toString());
            if (StringUtils.isNotEmpty(mapList.get(i).get("SUPER_ID").toString())&&"服务商及业务账号".equals(mapList.get(i).get("ORG_NAME").toString())) {
                continue;
            }
            if (StringUtils.isNotEmpty(mapList.get(i).get("SUPER_ID").toString())) {
                domainValue.setRemark(mapList.get(i).get("SUPER_ID").toString());
                result.add(domainValue);
            }
        }
        //将数据重构为树形结构
        List<DomainValue> domainValues = WorkloadReportThresholdValueService.buildTree(result, id);
        for (DomainValue domainValue : domainValues) {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("id", domainValue.getValue());
            map.put("text", domainValue.getValueMeaning());
            map.put("way", domainValue.getValueMeaning());
            if (!domainValue.getChildren().isEmpty()) {
                map.put("state", "closed");
                map.put("isclick", false);
                map.put("checkbox", "false");
                map.put("hasChild", true);
            }
            listMap.add(map);
        }
        return listMap;
    }


    /**
     * 获得下级组织机构（去除省份公司）
     *
     * @param
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getOrgTreeDS")
    public List<Map<String, Object>> getOrgTreeDS(String id) {
        List<DomainValue> result = new ArrayList<DomainValue>();
        List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
        List<Map<String, Object>> mapList = patentApplicationMaterialService.queryOrgDSById(id);

        for (int i = 0; i < mapList.size(); i++) {
            DomainValue domainValue = new DomainValue();
            domainValue.setValue(mapList.get(i).get("ID_").toString());
            domainValue.setValueMeaning(mapList.get(i).get("ORG_NAME").toString());
            domainValue.setWay(mapList.get(i).get("ORG_NAME").toString());
            String org_dnname = (String) mapList.get(i).get("ORG_DNNAME");
            String[] split = org_dnname.split("");
            int length = split.length;
            String s2=".";
            //int i1 = countKey(org_dnname, ".");
            int oldCount = org_dnname.length();
            // 将 ab 替换为空之后字符串的长度
            int newCount = org_dnname.replace(s2, "").length();
            // 由于统计的字符串长度是2，所以出现的次数要除以要统计字符串的长度
            int i1 = (oldCount - newCount) / s2.length();

            if (i1<=4 &&StringUtils.isNotEmpty(mapList.get(i).get("SUPER_ID").toString())) {
                domainValue.setRemark(mapList.get(i).get("SUPER_ID").toString());
                result.add(domainValue);
            }

        }
        List<DomainValue> domainValues = WorkloadReportThresholdValueService.buildTree(result, id);
        for (DomainValue domainValue : domainValues) {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("id", domainValue.getValue());
            map.put("text", domainValue.getValueMeaning());
            map.put("way", domainValue.getValueMeaning());
            if (!domainValue.getChildren().isEmpty()) {
                map.put("state", "closed");
                map.put("isclick", false);
                map.put("checkbox", "false");
                map.put("hasChild", true);
            }
            listMap.add(map);

        }
        return listMap;
    }
}
