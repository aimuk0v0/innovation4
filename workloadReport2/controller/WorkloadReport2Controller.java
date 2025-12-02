package com.ultra.uflow.extend.innovatev4.workloadReport2.controller;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.workloadReport2.model.WorkloadReportData;
import com.ultra.uflow.extend.innovatev4.workloadReport2.model.WorkloadReportThresholdValue;
import com.ultra.uflow.extend.innovatev4.workloadReport2.service.WorkloadReportDataService;
import com.ultra.uflow.extend.innovatev4.workloadReport2.service.WorkloadReportThresholdValueService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.codehaus.jackson.map.JsonMappingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.*;
import java.util.regex.Pattern;

/**
 * @author lsl
 */
@Controller
@RequestMapping(value = "workloadReport2.do")
public class WorkloadReport2Controller {

    private static final Pattern pattern = Pattern.compile("-?[0-9]+(\\\\/[0-9]+)?");
    private final Logger logger = Logger.getLogger(WorkloadReport2Controller.class);
    @Autowired
    private InnovateBudgetSearchservice innovateBudgetSearchservice;
    @Autowired
    private WorkloadReportThresholdValueService workloadReportThresholdValueService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private WorkloadReportDataService workloadReportDataService;
    @Autowired
    private InnovateBudgetInfoService innovateBudgetInfoService;

    /**
     * 工作量上报阈值查询接口
     */
    @ResponseBody
    @RequestMapping(params = "method=queryWorkloadThresholdValue")
    public Map<String, Object> expertHomeQuery(HttpServletRequest request, int pageNo, int pageSize) {


        String year = request.getParameter("year");
        String month = request.getParameter("month");
        Map<String, String> params = new LinkedHashMap<String, String>();

        params.put("year", year);
        params.put("month", month);

        Page<HashMap<String, Object>> page = workloadReportThresholdValueService.preQuery(params, pageNo, pageSize);
        Map<String, Object> mapResult = new HashMap<String, Object>();
        List<HashMap<String, Object>> listData = page.getData();

        mapResult.put("total", page.getTotalLength());
        mapResult.put("page", page.getPageNo());
        mapResult.put("rows", listData);
        return mapResult;
    }

    /**
     * 通过id删除数据
     *
     * @param request
     * @param response
     */
    @ResponseBody
    @RequestMapping(params = "method=deleteValueById")
    public void deleteExpertById(HttpServletRequest request, HttpServletResponse response) {
        String id = request.getParameter("id");
        if (StringUtils.isNotEmpty(id)) {
            workloadReportThresholdValueService.deleteExpertById(Long.valueOf(id));
        }

    }

    /**
     * 通过id批量删除数据
     *
     * @param
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=deleteValuesByIds")
    public Map<String, Object> deleteExperts(HttpServletRequest request, HttpServletResponse response) {
        String ids = request.getParameter("ids");
        Map<String, Object> result = new HashMap<String, Object>();
        String status = workloadReportThresholdValueService.deleteExperts(ids);
        if ("0".equals(status)) {
            //成功
            result.put("success", "true");

        } else {
            result.put("success", "false");
        }

        return result;
    }

    /**
     * 查询所有数据(阈值工作量)
     *
     * @param
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=getAllData")
    public List<WorkloadReportThresholdValue> getAllData(HttpServletRequest req, HttpServletResponse resp) throws NotLoginException {
        String id = req.getParameter("id");
        if (StringUtils.isNotEmpty(id)) {
            return workloadReportThresholdValueService.getAllData(Long.valueOf(id));
        } else {
            return workloadReportThresholdValueService.getAllData(1L);
        }
    }

    /**
     * 批量添加
     *
     * @param req
     * @param resp
     * @return
     * @throws ParseException
     * @throws JsonMappingException
     * @throws IOException
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=saveData")
    public Map<String, Object> saveData(HttpServletRequest req, HttpServletResponse resp) throws ParseException, JsonMappingException, IOException, NotLoginException {
        String zjg = req.getParameter("sholdValue");
        JSONObject json = JSONObject.fromObject(zjg);
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        if (StringUtils.isNotEmpty(zjg)) {
            int num = 0;
            JSONArray array = json.getJSONArray("values");
            for (int i = 0; i < array.size(); i++) {
                JSONObject obj = array.getJSONObject(i);
                String id = obj.getString("id");//id
                String year = obj.getString("year");//年份
                String month = obj.getString("month");//月份
                String workloadValue = obj.getString("workloadValue");//阈值
                if (StringUtils.isEmpty(id)) {
                    WorkloadReportThresholdValue thresholdValue = new WorkloadReportThresholdValue();
                    thresholdValue.setYear(year);
                    thresholdValue.setMonth(month);
                    thresholdValue.setValue(workloadValue);
                    thresholdValue.setIsDelete(0L);
                    if (num < 100) {
                        workloadReportThresholdValueService.save(thresholdValue);
                        num++;
                    } else {
                        hashMap.put("result", "success");
                        hashMap.put("msg", "本次处理了" + num + "条数据");
                        return hashMap;
                    }

                } else {
                    //编辑
                    List<WorkloadReportThresholdValue> valueList = workloadReportThresholdValueService.getAllDataById(Long.valueOf(id));
                    if (valueList != null) {
                        WorkloadReportThresholdValue thresholdValue = valueList.get(0);
                        thresholdValue.setYear(year);
                        thresholdValue.setMonth(month);
                        thresholdValue.setValue(workloadValue);
                        thresholdValue.setIsDelete(0L);
                        workloadReportThresholdValueService.update(thresholdValue);
                    }
                }
            }

            hashMap.put("result", "success");
            hashMap.put("msg", "本次处理了" + num + "条数据");
            return hashMap;
        }
        return hashMap;
    }

    /**
     * 通过id查询所有数据(阈值工作量)
     *
     * @param
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=getAllDataById")
    public List<WorkloadReportThresholdValue> getAllDataById(HttpServletRequest req, HttpServletResponse resp) throws NotLoginException {
        String id = req.getParameter("id");
        return workloadReportThresholdValueService.getAllDataById(Long.valueOf(id));
    }


    @ResponseBody
    @RequestMapping(params = "method=createWorkLoad")
    public Map<String, Object> workloadReport(HttpServletRequest request) {
        Map<String, Object> map = new HashMap<String, Object>();
        try {
            map.put("code", 200);
            map.put("message", "success");
            workloadReportThresholdValueService.createWorkLoad();
        } catch (Exception e) {
            e.printStackTrace();
            map.put("code", 500);
            map.put("message", "fail");
        }
        return map;
    }

    /**
     * 工作量明细
     *
     * @param pageNo
     * @param pageSize
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getWokLoadReportDataDetails")
    public Page<HashMap<String, Object>> getProjectByGenerateWorkloadSelect(Long processId, String month, int pageNo, int pageSize) {
        Page<HashMap<String, Object>> workloadReviewPage = workloadReportThresholdValueService.findWorkload(processId, month, pageNo, pageSize);
        return workloadReviewPage;
    }

    /**
     * 下拉框上报月
     */
    @ResponseBody
    @RequestMapping(params = "method=getReportMonth")
    public List<Map<String, String>> getProvinces(Long processId) {
        List<Map<String, String>> list = new ArrayList<Map<String, String>>();
        List<String> month = workloadReportThresholdValueService.getReportMonth(processId);
        if (month != null && !month.isEmpty()) {
            for (String province : month) {
                Map<String, String> map = new HashMap<String, String>();
                if (StringUtils.isNotEmpty(province)) {
                    map.put("id", province);
                    map.put("name", province);
                    list.add(map);
                }

            }
        }
        return list;
    }

    /**
     * 查询创新项目的流程id
     *
     * @param processId
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getCxProcessId")
    public String getCxProcessId(Long processId) {
        String cxProcessId = workloadReportThresholdValueService.getCxProcessId(processId);
        return cxProcessId;
    }

    /**
     * 查询创新项目的剩余余额是否大于20000
     *
     * @param
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=queryCostCanCreateProcess")
    public String queryCostCanCreateProcess(HttpServletRequest request) {
        String processIds = request.getParameter("processIds");
        Boolean flag = true;
        if (processIds != null && !"".equals(processIds)) {
            String[] pids = processIds.split(",");
            for (String processId : pids) {
                InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(Long.valueOf(processId));//创新项目
                String laborCost = null;
                Double projectCostNumber = 0.0;
                Double laborCostNum = 0.0;
                if (StringUtils.isNotEmpty(innovativeInfo.getCostbudget())) {
                    String costbudget = innovativeInfo.getCostbudget();
                    Map<String, String> codeMap = new Gson().fromJson(costbudget, new TypeToken<HashMap<String, String>>() {
                    }.getType());
                    laborCost = codeMap.get("laborCost");
                    if (laborCost == null || laborCost.length() == 0) {
                        laborCost = "0";
                    }
                }
                String key = innovativeInfo.getKey();//创新项目编码
                List<Map<Object, Object>> maps = workloadReportThresholdValueService.queryWorkLoadManCostByKey(key);
                if (maps.size() > 0) {
                    for (Map<Object, Object> map : maps) {
                        String projectCost = map.get("PROJECT_COST").toString();
                        float numberNew = Float.parseFloat(projectCost);
                        BigDecimal bigDecimal = new BigDecimal(numberNew);
                        double value = bigDecimal.setScale(2, BigDecimal.ROUND_DOWN).doubleValue();
                        projectCostNumber = projectCostNumber + value;
                    }
                }
                if (StringUtils.isNotEmpty(laborCost)) {
                    float aFloat = Float.parseFloat(laborCost);
                    BigDecimal bigDecimal = new BigDecimal(aFloat);
                    laborCostNum = bigDecimal.setScale(2, BigDecimal.ROUND_DOWN).doubleValue();
                }
                if (laborCostNum - projectCostNumber < 20000L) {
                    flag = false;
                    break;
                } else {
                    flag = true;
                }
            }
        }


        if (flag == false) {
            return "0";
        } else {
            return "1";
        }
    }

    /**
     * 查询页面id
     *
     * @param
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getPageId")
    public Long getPageId() {
        return workloadReportDataService.getPageId();
    }

    /**
     * 批量添加
     * @return
     * @throws ParseException
     * @throws JsonMappingException
     * @throws IOException
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=saveWorkLoadData")
    public Map<String, Object> saveWorkLoadData(HttpServletRequest request, HttpServletResponse response) throws ParseException, JsonMappingException, IOException, NotLoginException {
        String value = request.getParameter("value");
        JSONObject json = JSONObject.fromObject(value);
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        if (StringUtils.isNotEmpty(value)) {
            int num = 0;
            JSONArray array = json.getJSONArray("values");
            for (int i = 0; i < array.size(); i++) {
                JSONObject obj = array.getJSONObject(i);
                String pageId = obj.getString("pageId");
                String projectCode = obj.getString("projectCode");
                //查询是否是正确的研发项目编码
                InnovativeInfo innovativeInfo = innovateBudgetInfoService.findInfoByKey(projectCode);
                //查询重复数据
                List<WorkloadReportData> list = workloadReportDataService.getDataByPageIdAndCode(Long.valueOf(pageId), projectCode);
                if (innovativeInfo == null || list != null) {
                    logger.info("项目编码"+projectCode+"为重复数据,不进行保存");
                    continue;
                }
                String researchAndDeUnit = null;
                if (innovativeInfo.getResearchanddeunit() == null) {
                    researchAndDeUnit = (String) formDataService.getProcessFieldValue(innovativeInfo.getProcessId(), "researchAndDeUnit");
                    if ("undefined".equals(researchAndDeUnit)) {
                        Staff staff = userCenterService.getStaff(innovativeInfo.getCreator());
                        if (staff != null) {
                            int index1 = staff.getUserOrgs().lastIndexOf(".");
                            String ss1 = staff.getUserOrgs().substring(index1 + 1);
                            researchAndDeUnit = ss1;
                        }
                    }
                } else {
                    //判断是否可以转换为数字类型
                    researchAndDeUnit = innovativeInfo.getResearchanddeunit();
                    if (pattern.matcher(researchAndDeUnit).matches()) {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    }else{
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    }
                }
                if (StringUtils.isEmpty(researchAndDeUnit)) {
                    Staff staff = userCenterService.getStaff(innovativeInfo.getCreator());
                    if (staff != null) {
                        int index1 = staff.getUserOrgs().lastIndexOf(".");
                        String ss1 = staff.getUserOrgs().substring(index1 + 1);
                        researchAndDeUnit = ss1;
                    }
                }
                String laborCost = null;
                //人力推送数据
                Double projectCostNumber = 0.0;
                //项目计划人工费用
                Double laborCostNum = 0.0;
                if (StringUtils.isNotEmpty(innovativeInfo.getCostbudget())) {
                    String costbudget = innovativeInfo.getCostbudget();
                    Map<String, String> codeMap = new Gson().fromJson(costbudget, new TypeToken<HashMap<String, String>>() {
                    }.getType());
                    laborCost = codeMap.get("laborCost");
                    if (laborCost == null || laborCost.length() == 0) {
                        laborCost = "0";
                    }
                }
                List<Map<Object, Object>> maps = workloadReportThresholdValueService.queryWorkLoadManCostByKey(projectCode);
                if (maps.size() > 0) {
                    for (Map<Object, Object> map : maps) {
                        String projectCost = map.get("PROJECT_COST").toString();
                        float numberNew = Float.parseFloat(projectCost);
                        BigDecimal bigDecimal = new BigDecimal(numberNew);
                        double value1 = bigDecimal.setScale(2, BigDecimal.ROUND_DOWN).doubleValue();
                        projectCostNumber = projectCostNumber + value1;
                    }
                }
                if (StringUtils.isNotEmpty(laborCost)) {
                    float aFloat = Float.parseFloat(laborCost);
                    BigDecimal bigDecimal = new BigDecimal(aFloat);
                    laborCostNum = bigDecimal.setScale(2, BigDecimal.ROUND_DOWN).doubleValue();
                }
                //项目计划人工费用
                double last = laborCostNum - projectCostNumber;
                float aFloat = Float.parseFloat(String.valueOf(last));
                BigDecimal bigDecimal = new BigDecimal(aFloat);
                double value2 = bigDecimal.setScale(2, BigDecimal.ROUND_DOWN).doubleValue();
                //剩余人工费用
                //保存数据
                WorkloadReportData workloadReportData = new WorkloadReportData();
                workloadReportData.setPageId(Long.valueOf(pageId));
                workloadReportData.setCompany(researchAndDeUnit);
                workloadReportData.setProjectName(innovativeInfo.getProjectname());
                workloadReportData.setPlanLabour((String.valueOf(laborCostNum)));
                workloadReportData.setResidue((String.valueOf(value2)));
                workloadReportData.setProjectCode(projectCode);
                workloadReportDataService.save(workloadReportData);
                num++;
            }
            hashMap.put("result", "success");
            hashMap.put("msg", "成功导入" + num + "条创新信息");
            return hashMap;
        } else {
            hashMap.put("result", "fail");
            hashMap.put("msg", "导入失败");
        }
        return hashMap;
    }

    /**
     * 导入数据查询
     *
     * @param pageNo
     * @param pageSize
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=findWorkLoadExportData")
    public Page<HashMap<String, Object>> findWorkLoadExportData(Long pageId, int pageNo, int pageSize) {
        Page<HashMap<String, Object>> workloadReviewPage = workloadReportThresholdValueService.findWorkLoadExportData(pageId, pageNo, pageSize);
        return workloadReviewPage;
    }
    /**
     * 根据id删除数据
     * @return map
     */
    @ResponseBody
    @RequestMapping(params = "method=deleteById")
    public Map<String, Object> deleteById(Long id,Long pageId, int pageNo, int pageSize) {
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        try {
            workloadReportDataService.delete(Long.valueOf(id));
        } catch (Exception e) {
            hashMap.put("result", "fail");
            e.printStackTrace();
        }
        Page<HashMap<String, Object>> workloadReviewPage = workloadReportThresholdValueService.findWorkLoadExportData(pageId,pageNo, pageSize);
        if (pageNo==1){
            hashMap.put("result", "success");
            hashMap.put("pageNo", pageNo);
            hashMap.put("total", workloadReviewPage.getTotalLength());
            hashMap.put("data",workloadReviewPage);
        }else {
            //如果当前页总数大于0 留在当前页
            //如果当前页总数为0 减去一页
            if (workloadReviewPage.getData().size()>0){
                hashMap.put("result", "success");
                hashMap.put("pageNo", pageNo);
                hashMap.put("total", workloadReviewPage.getTotalLength());
                hashMap.put("data",workloadReviewPage);
            }else {
                hashMap.put("result", "success");
                hashMap.put("pageNo", pageNo-1);
                hashMap.put("total", workloadReviewPage.getTotalLength());
                hashMap.put("data",workloadReviewPage);
            }
        }

        return hashMap;
    }

    /**
     * 批量发起工作量
     * @return map
     */
    @ResponseBody
    @RequestMapping(params = "method=createWorkLoadAll")
    public Map<String, Object> createWorkLoadAll(Long pageId) {
        Map<String, Object> workLoadAll = workloadReportDataService.createWorkLoadAll(pageId);
        return workLoadAll;
    }

    /**
     * 研发项目参与人员页面接口
     * @param resp
     * @param req
     * @return
     * @throws Exception
     */
    @ResponseBody
    @RequestMapping(params = "method=queryParticipantNumber")
    public List<Map<String, Object>> queryParticipantNumber(String processId) {
        return workloadReportThresholdValueService.queryParticipantNumber(Long.valueOf(processId));
    }

    /**
     * 查询当前登录人是否有上传附件的权限
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=isUploadFilePermission")
    public String isUploadFilePermission() throws NotLoginException {
        return workloadReportThresholdValueService.isUploadFilePermission();
    }


}
