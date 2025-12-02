package com.ultra.uflow.extend.innovatev4.workloadReport2.controller;

import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.workloadReport2.service.WorkloadReportThresholdValueService;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.WorkloadChildService;
import com.ultra.uflow.module.sys.model.DomainValue;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping(value = "soragnization.do")
public class SoragnizationController {

    @Autowired
    private ProcessLogService logService;

    @Autowired
    private WorkloadReportThresholdValueService workloadReportThresholdValueService;


    @Autowired
    private InnovateBudgetSearchservice innovateBudgetSearchservice;

    @Autowired
    private WorkloadChildService workloadChildService;

    @Autowired
    private InnovateBudgetInfoService innovateBudgetInfoService;



    @ResponseBody
    @RequestMapping(params = "method=getOrgTopTree")
    public List<Map<String, Object>> getOrgTopTree(String wxOrgId) {
        List<DomainValue> result = new ArrayList<DomainValue>();
        List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
        List<String> creatUnitCode = innovateBudgetSearchservice.getCreatUnitCode("组织机构");
        String id="1";
        if (creatUnitCode.size()>0){
            id=creatUnitCode.get(0);
        }
        List<Map<String, Object>> mapList = innovateBudgetSearchservice.getCreatUnitSuPid(id);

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
        List<DomainValue> domainValues = workloadReportThresholdValueService.buildTree(result, id);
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
	 * 获得下级组织机构
	 *
	 * @param
	 * @return
	 */
	@ResponseBody
	@RequestMapping(params = "method=getOrgTree")
	public List<Map<String, Object>> getOrgTree(String id) {

		List<DomainValue> result = new ArrayList<DomainValue>();
		List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
		List<Map<String, Object>> mapList = innovateBudgetSearchservice.getCreatUnitSuPid(id);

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


    /**
     * 铁塔
     * @param id
     * @return
     */
	@ResponseBody
	@RequestMapping(params = "method=getOrgTreeTieta")
	public List<Map<String, Object>> getOrgTreeTieta(String id) {

		List<DomainValue> result = new ArrayList<DomainValue>();
		List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
		List<Map<String, Object>> mapList = innovateBudgetSearchservice.getCreatUnitSuPid(id);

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
                if (StringUtils.isNotEmpty(mapList.get(i).get("SUPER_ID").toString())&&("服务商及业务账号".equals(mapList.get(i).get("ORG_NAME").toString())
                        || "铁塔能源有限公司".equals(mapList.get(i).get("ORG_NAME").toString())
                        || "铁塔能源有限公司（市场化）".equals(mapList.get(i).get("ORG_NAME").toString())
                        || "铁塔智联技术有限公司".equals(mapList.get(i).get("ORG_NAME").toString())
                        || "北京科塔企业管理有限公司".equals(mapList.get(i).get("ORG_NAME").toString())
                        || "东南亚铁塔有限责任公司".equals(mapList.get(i).get("ORG_NAME").toString())
                )) {
                    continue;
                }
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


