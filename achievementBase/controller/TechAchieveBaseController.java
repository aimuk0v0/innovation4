package com.ultra.uflow.extend.innovatev4.achievementBase.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.cache.ProcessConfigCache;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.constants.UflowEnums;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.dto.ProcessInfoDTO;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.extrafunc.po.RspBody;
import com.ultra.uflow.extend.innovatev2.thesisMonograph.launchFlow.MonographEntryController;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchievementStatistics;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateAchieveTable;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateProjectAchieve;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.TecAchieveConfigTable;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.*;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.workloadReport2.service.WorkloadReportThresholdValueService;
import com.ultra.uflow.module.file.model.Attach;
import com.ultra.uflow.module.sys.model.DomainValue;
import com.ultra.uflow.util.JacksonJsonMapper;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.codehaus.jackson.JsonGenerationException;
import org.codehaus.jackson.map.JsonMappingException;
import org.codehaus.jackson.map.ObjectMapper;
import org.jbpm.graph.def.ProcessDefinition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.*;

/**
 * @author lsl
 * @version 1.0
 * @description: TODO
 * @date 2025/10/31 16:21
 */
@Controller
@RequestMapping(value = "techAchieveBase.do")
public class TechAchieveBaseController {
    private  static final Log log = LogFactory.getLog(TechAchieveBaseController.class);


    @Autowired
    private TecAchieveConfigTableService tecAchieveConfigTableService;
    @Autowired
    private InnovateProjectAchieveService innovateProjectAchieveService;
    @Autowired
    private InnovateBudgetInfoService innovateBudgetInfoService;
    @Autowired
    private InnovateBudgetSearchservice innovateBudgetSearchservice;
    @Autowired
    private InnovateAchieveTableService innovateAchieveTableService;
    @Autowired
    private AchievementStatisticsService achievementStatisticsService;
    @Autowired
    private AchieveMessageFileService achieveMessageFileService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FlowService flowService;


    @ResponseBody
    @RequestMapping(params = "method=getBaseDomainValueList")
    public List<HashMap<String, List<String>>> getBaseDomainValueList() {
        return tecAchieveConfigTableService.getData();
    }

    /**
     * 涉及系统树形结构
     *
     * @param request
     * @param response
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getNameTree")
    public List<Map<String, Object>> getNameTree(HttpServletRequest request, HttpServletResponse response) {
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        List<Map<String, String>> sysList = innovateProjectAchieveService.getProjectName();
        if (sysList != null) {
            for (int i = 0; i < sysList.size(); i++) {
                Map<String, Object> results = new HashMap<String, Object>();
                Map<String, String> map = sysList.get(i);
                String systemName = map.get("PROJECTNAME");
                String systemCode = map.get("PROCESS_ID") + "";
                results.put("id", systemCode);
                results.put("text", systemName);
                results.put("way", systemName);
                result.add(results);
            }
        }
        return result;
    }

    /**
     * 涉及系统下拉框搜索
     *
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getNameTreeByName")
    public List<Map<String, Object>> getNameTreeByName(HttpServletRequest request, HttpServletResponse response) {
        String text = request.getParameter("text");
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        List<Map<String, String>> systemlist = innovateProjectAchieveService.getProjectNameByName(text);
        if (systemlist != null && systemlist.size() != 0) {
            for (Map<String, String> system : systemlist) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("id", system.get("PROCESS_ID") + "");
                map.put("text", system.get("PROJECTNAME"));
                map.put("way", system.get("PROJECTNAME"));
                list.add(map);
            }
        }
        return list;
    }


    /**
     * 涉及系统树形结构
     *
     * @param request
     * @param response
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getNameTreeAchieve")
    public List<Map<String, Object>> getNameTreeAchieve(HttpServletRequest request, HttpServletResponse response) {
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        List<Map<String, String>> sysList = innovateProjectAchieveService.getNameTreeAchieve();
        if (sysList != null) {
            for (int i = 0; i < sysList.size(); i++) {
                Map<String, Object> results = new HashMap<String, Object>();
                Map<String, String> map = sysList.get(i);
                String systemName = map.get("PROJECTNAME");
                String systemCode = map.get("PROCESS_ID") + "";
                results.put("id", systemCode);
                results.put("text", systemName);
                results.put("way", systemName);
                result.add(results);
            }
        }
        return result;
    }

    /**
     * 涉及系统下拉框搜索
     *
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getNameTreeAchieveByName")
    public List<Map<String, Object>> getNameTreeAchieveByName(HttpServletRequest request, HttpServletResponse response) {
        String text = request.getParameter("text");
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        List<Map<String, String>> systemlist = innovateProjectAchieveService.getNameTreeAchieveByName(text);
        if (systemlist != null && systemlist.size() != 0) {
            for (Map<String, String> system : systemlist) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("id", system.get("PROCESS_ID") + "");
                map.put("text", system.get("PROJECTNAME"));
                map.put("way", system.get("PROJECTNAME"));
                list.add(map);
            }
        }
        return list;
    }

    /**
     * 查询创新项目相关数据
     *
     * @param processId
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getCxData")
    public HashMap<String, Object> getCxData(Long processId) {
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(processId);
        hashMap.put("PROCESS_ID", innovativeInfo.getProcessId());
        hashMap.put("key", innovativeInfo.getKey());
        hashMap.put("unitId", innovativeInfo.getResearchanddeunit());
        List<String> unit = innovateBudgetSearchservice.getUnit(innovativeInfo.getResearchanddeunit());
        if (unit.size() > 0) {
            hashMap.put("unitName", unit.get(0));
        } else {
            hashMap.put("unitName", "");
        }
        TecAchieveConfigTable tecAchieveConfigTable = tecAchieveConfigTableService.queryConfigPerson(innovativeInfo.getResearchanddeunit());
        if (tecAchieveConfigTable != null) {
            hashMap.put("interFace", tecAchieveConfigTable.getExpertCode());
            hashMap.put("interFaceName", tecAchieveConfigTable.getExpertName());
        } else {
            hashMap.put("interFace", "");
            hashMap.put("interFaceName", "");
        }

        return hashMap;
    }


    /**
     * 添加成果创新项目信息
     *
     * @param processId
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getNotCxData")
    public HashMap<String, Object> getNotCxData(Long processId) {
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        InnovateAchieveTable innovateAchieveTable = innovateAchieveTableService.findMainInfoByProcessId(processId);
        hashMap.put("key", innovateAchieveTable.getKey_());
        hashMap.put("PROCESS_ID", innovateAchieveTable.getId_());
        hashMap.put("unitId", innovateAchieveTable.getResearchanddeunit());
        List<String> unit = innovateBudgetSearchservice.getUnit(innovateAchieveTable.getResearchanddeunit());
        if (unit.size() > 0) {
            hashMap.put("unitName", unit.get(0));
        }
        TecAchieveConfigTable tecAchieveConfigTable = tecAchieveConfigTableService.queryConfigPerson(innovateAchieveTable.getResearchanddeunit());
        if (tecAchieveConfigTable != null) {
            hashMap.put("interFace", tecAchieveConfigTable.getExpertCode());
            hashMap.put("interFaceName", tecAchieveConfigTable.getExpertName());
        } else {
            hashMap.put("interFace", "");
            hashMap.put("interFaceName", "");
        }

        return hashMap;
    }

    @ResponseBody
    @RequestMapping(params = "method=query")
    public Map<String, Object> query(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {

        Map<String, String> params = new LinkedHashMap<String, String>();
        String projectName = request.getParameter("projectName");//研发项目名称
        String projectKey = request.getParameter("key");//研发项目编号
        String budgetCoding = request.getParameter("processKey");//预算项目编号
        String province = request.getParameter("province");//预算项目编号
        params.put("projectName", projectName);
        params.put("projectKey", projectKey);
        params.put("budgetCoding", budgetCoding);
        params.put("province", province);

        Page page = innovateProjectAchieveService.query(pageNo, pageSize, params);
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());
        map.put("rows", page.getData());
        return map;
    }


    /**
     * 查询接口人
     *
     * @param unitId
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getInterFacePerson")
    public HashMap<String, Object> getInterFacePerson(String unitId) {
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        TecAchieveConfigTable tecAchieveConfigTable = tecAchieveConfigTableService.queryConfigPerson(unitId);
        if (tecAchieveConfigTable != null) {
            hashMap.put("interFace", tecAchieveConfigTable.getExpertCode());
            hashMap.put("interFaceName", tecAchieveConfigTable.getExpertName());
        } else {
            hashMap.put("interFace", "");
            hashMap.put("interFaceName", "");
        }


        return hashMap;
    }


    /**
     * 查询项目数据
     *
     * @param processId
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getInnovate")
    public List<InnovateProjectAchieve> getInnovate(Long processId) {
        return innovateProjectAchieveService.getInnovate(processId);
    }

    @ResponseBody
    @RequestMapping(params = "method=getOrgTreeByUserZb")
    public List<Map<String, Object>> getOrgTreeByUser() {
        List<DomainValue> result = new ArrayList<DomainValue>();
        List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
        List<String> creatUnitCode = new ArrayList<String>();

        List<Map<String, Object>> mapList = innovateAchieveTableService.queryOrgZbById("100001");
        for (int i = 0; i < mapList.size(); i++) {
            DomainValue domainValue = new DomainValue();
            domainValue.setValue(mapList.get(i).get("ID_").toString());
            domainValue.setValueMeaning(mapList.get(i).get("ORG_NAME").toString());
            domainValue.setWay(mapList.get(i).get("ORG_NAME").toString());
            if (StringUtils.isNotEmpty(mapList.get(i).get("SUPER_ID").toString()) && "服务商及业务账号".equals(mapList.get(i).get("ORG_NAME").toString())) {
                continue;
            }
            if (StringUtils.isNotEmpty(mapList.get(i).get("SUPER_ID").toString())) {
                domainValue.setRemark(mapList.get(i).get("SUPER_ID").toString());
                result.add(domainValue);
            }
        }
        //将数据重构为树形结构
        List<DomainValue> domainValues = WorkloadReportThresholdValueService.buildTree(result, "100001");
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
     * 创建一个成果实体类
     *
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=createAchieveData")
    public AchievementStatistics createAchieveData(String key, String processId) {
        AchievementStatistics data = achievementStatisticsService.createData(key, processId);
        return data;
    }

    /**
     * 删除成果数据
     *
     * @param id
     */
    @ResponseBody
    @RequestMapping(params = "method=deleteAchieveData")
    public void deleteAchieveData(Long id) {
        achievementStatisticsService.delete(id);
    }

    /**
     * 查询状态数据,通过创新项目编码查询数据
     *
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getInnovateData")
    public List<AchievementStatistics> getInnovateData(String processKey,String processId) {
        return achievementStatisticsService.findMainInfoByProcessIdAndkey(processKey,processId);
    }

    /**
     * 保存成果
     *
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=saveAchieveData")
    public HashMap<String, Object> saveAchieveData(Long id, String data) {
        AchievementStatistics achievementStatistics = achievementStatisticsService.get(id);
        Calendar calendar = Calendar.getInstance();
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        ObjectMapper mapper = new ObjectMapper();
        try {
            // 解析为Map
            Map<String, Object> dataMap = mapper.readValue(data, Map.class);

            // 获取各个字段的值
            String gssfZbData = (String) dataMap.get("gssfZbData");
            String cgsslyData = (String) dataMap.get("cgsslyData");
            String cgzysylData = (String) dataMap.get("cgzysylxData");
            String cgjsnrjjData = (String) dataMap.get("cgjsnrjjData");
            String cgzycxdData = (String) dataMap.get("cgzycxdData");
            String cgjjdzywtData = (String) dataMap.get("cgjjdzywtData");
            String cgzyshcjData = (String) dataMap.get("cgzyshcjData");
            String kxjsjzData = (String) dataMap.get("kxjsjzData");
            String jjjzData = (String) dataMap.get("jjjzData");
            String shjzData = (String) dataMap.get("shjzData");
            String zljzData = (String) dataMap.get("zljzData");
            String zbywgkbmData = (String) dataMap.get("zbywgkbmData");
            String jscsdData = (String) dataMap.get("jscsdData");
            String bzData = (String) dataMap.get("bzData");

            achievementStatistics.setBelongProvinceDept(gssfZbData);
            List<String> unit = innovateBudgetSearchservice.getUnit(gssfZbData);
            if (unit.size() > 0) {
                achievementStatistics.setBelongProvinceName(unit.get(0));
            }
            achievementStatistics.setAchievementDomain(cgsslyData);
            achievementStatistics.setApplicableBizType(cgzysylData);
            achievementStatistics.setTechContentIntro(cgjsnrjjData);
            achievementStatistics.setMainInnovation(cgzycxdData);
            achievementStatistics.setMainProblems(cgjjdzywtData);
            achievementStatistics.setApplicableScenes(cgzyshcjData);
            achievementStatistics.setSciTechValue(kxjsjzData);
            achievementStatistics.setEconomicValue(jjjzData);
            achievementStatistics.setSocialValue(shjzData);
            achievementStatistics.setStrategicValue(zljzData);
            achievementStatistics.setBizDepartment(zbywgkbmData);
            achievementStatistics.setTechMaturity(jscsdData);
            achievementStatistics.setRemarks(bzData);
            achievementStatistics.setAchieveWriteStatus("已填报");
            achievementStatisticsService.save(achievementStatistics);

            List<Attach> attachList = achieveMessageFileService.getAttachByProcessInfo(id.toString());
            if (attachList.size()==0){
                hashMap.put("code", 500);
                hashMap.put("message", "请上传附件!!!");
                return hashMap;
            }
            hashMap.put("code", 200);
            hashMap.put("data", achievementStatistics);
            return hashMap;

        } catch (Exception e) {
            e.printStackTrace();
            hashMap.put("code", 500);
            hashMap.put("message", "请联系管理员!!!");
            return hashMap;
        }

    }

    /**
     * 通过流程id查询成果数据
     * @param processId
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getAchieveData")
    public List<AchievementStatistics> getAchieveData(String processId) {
        return achievementStatisticsService.findMainInfoByAchieveProcessId(processId);
    }

    /**
     * 审批信息查询
     * @param processId
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=queryResultMessage")
    public List<Map<String, Object>> queryResultMessage(String processId) {
        return achievementStatisticsService.queryResultMessage(Long.valueOf(processId));
    }

    @ResponseBody
    @RequestMapping(params = "method=getInnovateDataByProcessId")
    public List<AchievementStatistics> getInnovateDataByProcessId(String processId) {
        return achievementStatisticsService.findMainInfoByTb(processId);
    }


    @ResponseBody
    @RequestMapping(params = "method=getInnovateDataZbWorkProcessId")
    public List<AchievementStatistics> getInnovateDataZbWorkProcessId(String processId) {
        return achievementStatisticsService.getInnovateDataZbWorkProcessId(processId);
    }

    @ResponseBody
    @RequestMapping(params = "method=queryUpdatePeople")
    public RspBody queryUpdatePeople(String processId,String unit) {
        RspBody<Object> rspBody = null;
        try {
            List<AchievementStatistics> list = achievementStatisticsService.getInnovateDataZbWorkProcessId(processId);
            if (list.size()>0){
                TecAchieveConfigTable tecAchieveConfigTable = tecAchieveConfigTableService.findByDeptId(unit,"总部业务部门配置人");
                if (tecAchieveConfigTable!=null){
                    rspBody = new RspBody<Object>(200, "", tecAchieveConfigTable.getExpertCode());
                }else {
                    rspBody = new RspBody<Object>(500, "由于科创管理员尚未完成配置，请联系科创管理员处理", null);
                }
            }
        } catch (Exception e) {
            rspBody = new RspBody<Object>(500, "联系管理员!!!", null);
        }
        return rspBody;

    }

    @ResponseBody
    @RequestMapping(params = "method=getAchieveDataById")
    public AchievementStatistics getAchieveDataById(String id) {
        return achievementStatisticsService.get(Long.valueOf(id));
    }

    @ResponseBody
    @RequestMapping(params = "method=closeProcess")
    public RspBody techAchieveBase(String processId) {
        String projectKey = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "projectKey");
        List<AchievementStatistics> mainInfoByProcessId = achievementStatisticsService.findMainInfoByProcessId(projectKey);
        boolean flag=true;
        if (mainInfoByProcessId.size()>0){
            for (AchievementStatistics achievementStatistics : mainInfoByProcessId) {
                if ("已完成".equals(achievementStatistics.getAchieveStatus())){
                    flag=false;
                    break;
                }
            }
        }
        RspBody<Object> rspBody = null;
        if (flag){
            rspBody = new RspBody<Object>(500, "该项目下不存在成果,不允许关单!!!", null);
            return rspBody;
        }
        try {
            processService.closeProcess(Long.valueOf(processId));//关闭主流程
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        List<AchievementStatistics> mainInfoByTb = achievementStatisticsService.findMainInfoByTb(processId);
        if(mainInfoByTb.size()>0){
            for (AchievementStatistics achievementStatistics : mainInfoByTb) {
                achievementStatisticsService.delete(achievementStatistics.getId_());
            }
        }
        InnovateAchieveTable innovateAchieveTable = innovateAchieveTableService.findInfoByKey(projectKey);
        if (innovateAchieveTable!=null){
            innovateAchieveTable.setStatus("强制关闭");
            innovateAchieveTableService.update(innovateAchieveTable);
        }
        rspBody = new RspBody<Object>(200, "", null);
        return rspBody;
    }

    /**
     * 研发单位下拉框
     * @param
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=researchCompanyVale")
    public JSONArray researchCompanyVale(){
        JSONArray result = new JSONArray();
        List<Map<String, String>> list = innovateAchieveTableService.researchCompanyVale();
        for (Map<String, String> map:list) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("id", map.get("DOMAIN_VALUE"));
            jsonObject.put("name", map.get("VALUE_MEANING"));
            result.add(jsonObject);
        }
        return result;
    }

    /**
     * 查询是否能操作无需登记
     * @param
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getIsCanDj")
    public String getIsCanDj(String processKey) {
        return achievementStatisticsService.getIsCanDj(processKey);
    }

    @RequestMapping(params = "method=createAchieveBaseProcess")
    public ModelAndView createAchieveBaseProcess(HttpServletRequest request, HttpServletResponse response) throws UnsupportedEncodingException {
        String processName = "成果基础流程预发起";


        ProcessDefinition processDefinition = flowService.getJbpmProcess(processName);
        try {
            ProcessInfoDTO processInfoDto = processService.prepareCreate(processDefinition.getId());
            ObjectMapper objectMapper = JacksonJsonMapper.getInstance();
            String form = objectMapper.writeValueAsString(processInfoDto.getForm());
            String transitions = objectMapper.writeValueAsString(processInfoDto.getTransitions());
            String topButtons = objectMapper.writeValueAsString(processInfoDto.getTopButtons());

            request.setAttribute("flowId", processDefinition.getId());
            request.setAttribute("processId", processInfoDto.getId());
            request.setAttribute("form", form);
            request.setAttribute("transitions", transitions);
            request.setAttribute("topButtons", topButtons);
            request.setAttribute("flowName", processInfoDto.getPdName());
            request.setAttribute("overloadEvent", processInfoDto.getOverloadEvent());
            request.setAttribute("userAccount", processService.getCurrentStaffAccount());
            return new ModelAndView(ProcessConfigCache.getURL(processInfoDto.getPdName(), UflowEnums.ProcessPageType.CREATE));
        } catch (NotLoginException e) {
            log.info(e);
        } catch (JsonGenerationException e) {
            log.info(e);
        } catch (JsonMappingException e) {
            log.info(e);
        } catch (IOException e) {
            log.info(e);
        }
        return null;
    }

}
