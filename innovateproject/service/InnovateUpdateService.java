package com.ultra.uflow.extend.innovatev4.innovateproject.service;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.model.WebServiceLog;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateBudgetInfodao;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateBudgetSearchdao;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateSiteDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateUpdateDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.*;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectScheduleManage;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.codehaus.jackson.map.ObjectMapper;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * Description: 类名
 * </p>
 *
 * @author LiuSL
 *
 *
 * <p>
 * History:
 * <p>
 * Date                         Author            Description
 * ---------------------------------------------------------------------------------
 * 2025年 08 月 06日   22:17         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class InnovateUpdateService extends BaseService<InnovateUpdate> {
    @Autowired
    private InnovateUpdateDao innovateUpdateDao;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private Innovatev4Projectservice innovatev4Projectservice;
    @Autowired
    private InnovateBudgetSearchservice innovateBudgetSearchservice;
    @Autowired
    private InnovateBudgetInfodao innovateBudgetInfodao;
    @Autowired
    private PublicLibraryInterfaceService publicLibraryInterfaceService;
    @Autowired
    private InnovateBudgetSearchdao innovateBudgetSearchdao;
    @Autowired
    private InnovateSiteService innovateSiteService;
    @Autowired
    private ProcessService processService;

    @Override
    protected BaseDao<InnovateUpdate> getDao() {
        return innovateUpdateDao;
    }


    public Object getInnovateSiteJsons(Long processId) {
        List<InnovateUpdate> workloadInfos = innovateUpdateDao.getDataByProcessId(processId);
        if (workloadInfos.size() > 0) {
            return JSON.toJSONString(workloadInfos);
        }
        return null;
    }

    public InnovateUpdate getData(Long processId) {
        List<InnovateUpdate> workloadInfos = innovateUpdateDao.getDataByProcessId(processId);
        if (workloadInfos.size() > 0) {
            return workloadInfos.get(0);
        } else {
            return null;
        }
    }


    /***
     * @author LiuSL
     *查询创新项目可变更项目
     */
    public List<HashMap<String, Object>> getInnovateUpdate() {
        String staffAccount = null;
        try {
            staffAccount = userCenterService.getCurrentStaffAccount();

        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        return innovateUpdateDao.getInnovateUpdate(staffAccount);
    }

    public List<HashMap<String, Object>> getInnovateUpdate(String search) {
        String staffAccount = null;
        try {
            staffAccount = userCenterService.getCurrentStaffAccount();

        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        return innovateUpdateDao.getInnovateUpdate(staffAccount, search);
    }

    public JSONObject findInfoByProjectName(String projectName,String  processId) {
        ProcessInfo processInfo = processService.get(Long.valueOf(processId));
        InnovativeInfo innovativeInfo = innovateUpdateDao.findInfoByProjectName(projectName);
        String isInvolveSite=null;
        if (innovativeInfo != null) {
            HashMap<String, Object> data = formDataService.getProcessData(innovativeInfo.getProcessId());
            String expendType = data.get("expendType") + "";
            String budgetLeader = data.get("budgetLeader") + "";
            Object involveSite = formDataService.getProcessFieldValue(innovativeInfo.getProcessId(), "involveSite");
            JSONObject json = JSONObject.parseObject(JSONObject.toJSONString(data));
            String  status="0";
            if (processInfo!=null){
                Object involveSiteBg = formDataService.getProcessFieldValue(processInfo.getId(), "involveSite");
                if ("".equals(involveSiteBg) || involveSiteBg==null){
                    involveSite="否";
                }else {
                    involveSite= involveSiteBg;
                }
            }
            if ("".equals(involveSite) || involveSite==null){
                //是否涉及多个站址为否
                json.put("involveSite","否");
                isInvolveSite="否";
            }
            //没有站址
            if ("否".equals(isInvolveSite)){
                WebServiceLog webServiceLog = innovateBudgetSearchdao.getPushToPmsFailByPatentProcessId(innovativeInfo.getProcessId());
                if (webServiceLog!=null) {
                    String request = webServiceLog.getRequest();
                    if (!"1".equals(webServiceLog.getVersion())) {

                        net.sf.json.JSONObject jsonPMS = net.sf.json.JSONObject.fromObject(request);
                        Object requestId = jsonPMS.get("requestId");
                        if (!"".equals(requestId)) {
                            String projectAcceptanceStatus = publicLibraryInterfaceService.getProjectAcceptanceStatus(requestId.toString());
                            net.sf.json.JSONObject pmsStatus = net.sf.json.JSONObject.fromObject(projectAcceptanceStatus);
                            Object returnCode = pmsStatus.get("returnCode");
                            if (!"".equals(returnCode) && "000".equals(returnCode)) {
                                Object dataC = pmsStatus.get("data");
                                net.sf.json.JSONObject dataS = net.sf.json.JSONObject.fromObject(dataC.toString());
                                String prjStatus = (String) dataS.get("prjStatus");
                                //-1：需求单未领单立项
                                //0：已领单立项且项目未内验
                                //1：项目已内验完成但未关闭
                                //2：项目已关闭
                                //3：项目已销项
                                if ("-1".equals(prjStatus)) {
                                    //修改所有数据
                                    status = "0";
                                }
                                if ("0".equals(prjStatus)) {
                                    status = "1";
                                }
                                if ("1".equals(prjStatus) || "2".equals(prjStatus) || "3".equals(prjStatus)) {
                                    //站址可操作
                                    status = "2";
                                }
                            }
                        }
                    } else {
                        int number1=0;//0的情况计数
                        ObjectMapper objectMapper = new ObjectMapper();

                        // 方式1：直接解析为Map
                        Map<String, Object> jsonMap = null;
                        try {
                            jsonMap = objectMapper.readValue(request, Map.class);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                        List<Map<String, String>> list = (List<Map<String, String>>) jsonMap.get("params");
                        if (list.size()>0){
                            for (Map<String, String> map : list) {
                                String requestId = map.get("requestId");
                                if (!"".equals(requestId)) {
                                    String projectAcceptanceStatus = publicLibraryInterfaceService.getProjectAcceptanceStatus(requestId.toString());
                                    net.sf.json.JSONObject pmsStatus = net.sf.json.JSONObject.fromObject(projectAcceptanceStatus);
                                    Object returnCode = pmsStatus.get("returnCode");
                                    if (!"".equals(returnCode) && "000".equals(returnCode)) {
                                        Object dataC = pmsStatus.get("data");
                                        net.sf.json.JSONObject dataS = net.sf.json.JSONObject.fromObject(dataC.toString());
                                        String prjStatus = (String) dataS.get("prjStatus");
                                        //-1：需求单未领单立项
                                        //0：已领单立项且项目未内验
                                        //1：项目已内验完成但未关闭
                                        //2：项目已关闭
                                        //3：项目已销项
                                        if ("1".equals(prjStatus) || "2".equals(prjStatus) || "3".equals(prjStatus)) {
                                            //站址可操作
                                            status = "2";
                                            break;
                                        }else {
                                            //全是0 可以修改是否按钮
                                            //全是-1,可以修改全部数据
                                            //包含一个0 ,可以修改是否按钮
                                            if ("0".equals(prjStatus)) {
                                                number1 =number1+1;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (number1!=0 && !"2".equals(status)){//可以修改是否按钮
                            status = "1";
                        }
                    }
                }
            }else {
                //有站址的情况
                List<InnovateSite> innovateSiteList ;
                if (processInfo==null){
                    innovateSiteList = innovateSiteService.getDataByProcessId(innovativeInfo.getProcessId(), "1");
                }else {
                    innovateSiteList = innovateSiteService.getDataByProcessId(Long.valueOf(processId), "1");
                }

                boolean flag=true;
                int number1=0;//0的情况计数
                if (innovateSiteList.size()>0){
                    for (InnovateSite innovateSite : innovateSiteList) {
                        if (innovateSite.getRequestId()!=null){
                            String projectAcceptanceStatus = publicLibraryInterfaceService.getProjectAcceptanceStatus(innovateSite.getRequestId());
                            net.sf.json.JSONObject pmsStatus = net.sf.json.JSONObject.fromObject(projectAcceptanceStatus);
                            Object returnCode = pmsStatus.get("returnCode");
                            if (!"".equals(returnCode) && "000".equals(returnCode)) {
                                Object dataC = pmsStatus.get("data");
                                net.sf.json.JSONObject dataS = net.sf.json.JSONObject.fromObject(dataC.toString());
                                String prjStatus = (String) dataS.get("prjStatus");
                                //-1：需求单未领单立项
                                //0：已领单立项且项目未内验
                                //1：项目已内验完成但未关闭
                                //2：项目已关闭
                                //3：项目已销项
                                if ("1".equals(prjStatus) || "2".equals(prjStatus) || "3".equals(prjStatus)) {
                                    //站址可操作
                                    status = "2";
                                    break;
                                }else {
                                    //全是0 可以修改是否按钮
                                    //全是-1,可以修改全部数据
                                    //包含一个0 ,可以修改是否按钮
                                    if ("0".equals(prjStatus)) {
                                        number1 =number1+1;
                                    }
                                }
                            }
                        }

                    }
                }
                logger.info("number1:==================="+number1);
                logger.info("status:==================="+status);
                if (number1!=0 && !"2".equals(status)){//可以修改是否按钮
                    status = "1";
                }
            }
            json.put("status",status);

            json.put("cxProcessId", innovativeInfo.getProcessId());

            json.put("ID", innovativeInfo.getResearchanddeunit());
            List<String> unit = innovateBudgetSearchservice.getUnit(innovativeInfo.getResearchanddeunit());
            if (unit.size() > 0) {
                json.put("DW", unit.get(0));
            }
            json.put("expendTypeLabel", "资本性支出类");
            if ("01".equals(expendType)) {
                json.put("expendTypeLabel", "资本性支出类");
            } else {
                json.put("expendTypeLabel", "管理支出类");
            }
            Staff staff = userCenterService.getStaff(budgetLeader);
            if (staff != null) {
                json.put("budgetLeadeName", staff.getName());
            }
            Innovatev4Project innovatev4Project = innovatev4Projectservice.getDataBudgetByBudcoding(innovativeInfo.getBudgetcoding());
            if (innovatev4Project != null) {
                // 总预算（元）
                json.put("zys", innovatev4Project.getTotalinvest() != null ? innovatev4Project.getTotalinvest() + "" : "");

// 人工费用（元）--总预算
                json.put("zysrgfy", innovatev4Project.getLaborCost() != null ? innovatev4Project.getLaborCost() + "" : "");

// 直接投入费用小计（元）--总预算
                json.put("zyszjtrxj", innovatev4Project.getDirectinputCost() != null ? innovatev4Project.getDirectinputCost() + "" : "");

// 总预算：直接投入费用-资本类（元）
                json.put("zyszjtrfyzb", innovatev4Project.getDirectInputCostCapitalAll() != null ? innovatev4Project.getDirectInputCostCapitalAll() + "" : "");

// 总预算：直接投入费用-成本类（元）
                json.put("zyszjtrfycb", innovatev4Project.getDirectInputCostAll() != null ? innovatev4Project.getDirectInputCostAll() + "" : "");

// 其中：委托研发费用小计（元）--总预算
                json.put("zyswtfyxj", innovatev4Project.getDevelopmentCost() != null ? innovatev4Project.getDevelopmentCost() + "" : "");

// 总预算：委托研发费用-成本类（元）
                json.put("zyswtfycbl", innovatev4Project.getDevelopmentCostAll() != null ? innovatev4Project.getDevelopmentCostAll() + "" : "");

// 总预算：委托研发费用-资本类（元）
                json.put("zyswtfyzbl", innovatev4Project.getDevelopmentCostCapitalAll() != null ? innovatev4Project.getDevelopmentCostCapitalAll() + "" : "");

// 总预算其他费用
                json.put("zysOther", innovatev4Project.getOtherCost() != null ? innovatev4Project.getOtherCost() + "" : "");

// 本年总预算(元)
                json.put("yearZys", innovatev4Project.getFieldSumBudget() != null ? innovatev4Project.getFieldSumBudget() + "" : "");

// 本年度预算:人工费用
                json.put("yearZysLabor", innovatev4Project.getLaborCostYear() != null ? innovatev4Project.getLaborCostYear() + "" : "");

// 本年度预算:其他费用
                json.put("otherCostYear", innovatev4Project.getOtherCostYear() != null ? innovatev4Project.getOtherCostYear() + "" : "");

// 本年度预算：直接投入费用-资本类
                json.put("directInputCostCapitalYear", innovatev4Project.getDirectInputCostCapitalYear() != null ? innovatev4Project.getDirectInputCostCapitalYear() + "" : "");

// 本年度预算：直接投入费用-成本类
                json.put("directInputCostYear", innovatev4Project.getDirectInputCostYear() != null ? innovatev4Project.getDirectInputCostYear() + "" : "");

// 本年度预算：直接投入费用小计
                json.put("directInputCostSubYear", innovatev4Project.getDirectInputCostSubYear() != null ? innovatev4Project.getDirectInputCostSubYear() + "" : "");

// 本年度预算：委托研发费用-成本类
                json.put("developmentCostYear", innovatev4Project.getDevelopmentCostYear() != null ? innovatev4Project.getDevelopmentCostYear() + "" : "");

// 本年度预算：委托研发费用-资本类
                json.put("developmentCostCapitalYear", innovatev4Project.getDevelopmentCostCapitalYear() != null ? innovatev4Project.getDevelopmentCostCapitalYear() + "" : "");

// 本年度预算：委托研发费用小计
                json.put("developmentCostSubYear", innovatev4Project.getDevelopmentCostSubYear() != null ? innovatev4Project.getDevelopmentCostSubYear() + "" : "");

            }
            return json;
        }
        return null;
    }

    public List<InnovateUpdate> getInnovateUpdate(Long cxProcessId) {
        return innovateUpdateDao.getInnovateUpdate(cxProcessId);
    }

    public List<ProjectScheduleManage> getProjectScheduleManageList(String cxProcessId) {
        return innovateUpdateDao.AllProjectScheduleManage(cxProcessId);
    }

    //查询
    public Page projectUpdateQuery(int pageNo, int pageSize, Map<String, String> params) {
        String province = params.get("dept");
        if (StringUtils.isNotEmpty(province)) {
            // 将逗号分隔的字符串转换为List
            List<String> provinceList = Arrays.asList(province.split(","));

            List<String> allChildOrgIds = new ArrayList<String>();

            // 遍历每个省份，查询对应的子组织ID
            for (String prov : provinceList) {
                List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(prov.trim());
                if (childOrgId != null && !childOrgId.isEmpty()) {
                    allChildOrgIds.addAll(childOrgId);
                }
            }

            // 如果有查询到子组织ID，则生成SQL条件
            if (!allChildOrgIds.isEmpty()) {
                String condition = GetWhereInValuesSql("iu.RESEARCH_UNIT", allChildOrgIds, 1000);
                params.put("dept", condition);
            } else {
                // 如果没有子组织ID，可以处理为空情况
                params.put("dept", "1=0"); // 或者其他的默认处理
            }
        }
        Page<HashMap<String, Object>> projectUpdateData = innovateUpdateDao.projectUpdateQuery(params, pageNo, pageSize);

        return projectUpdateData;
    }

    //导出
    public List<Map<Object, Object>> projectUpdateQueryExportData(Map<String, String> params, Integer pageNo, Integer pageSize) {
        pageNo = 1;
        pageSize = 100000;
        return this.projectUpdateQuery(pageNo, pageSize, params).getData();
    }

    String GetWhereInValuesSql(String column, List<String> values, int num) {
        Staff staff = null;
        try {
            staff = userCenterService.getCurrentStaff();
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        // sql语句
        String sql = "(";
        // 值的个数
        int valueSize = values.size();
        // 批次数
        int batchSize = valueSize / num + (valueSize % num == 0 ? 0 : 1);
        for (int i = 0; i < batchSize; i++) {
            if (i > 0) {
                sql += ") or ";
            }
            sql += column + " in (";
            for (int j = i * num; (j < (i + 1) * num) && j < valueSize; j++) {
                if (j > i * num) {
                    sql += ",";
                }
                sql += "'" + values.get(j) + "'";
            }
        }
        sql += "))";
        return sql;
    }

    public Map<String, Object> getCreatUnit(String code) {
        return innovateUpdateDao.getCreatUnit(code);
    }


    public static void main(String[] args) {

        String da="[{\"sysFlg\":\"CHNTZCP\",\"actionType\":\"ADD\",\"requestId\":\"CHNTZCP20250819145729952161\",\"isNew\":\"1\",\"budgetCode\":\"2024FY0250206201230003081425\",\"budgetName\":\"基于结构检测的拉线塔加固技术研究ces-20250814\",\"budgetYear\":\"2023\",\"professionLine\":\"Z0\",\"primaryType\":\"01\",\"busiType\":\"06\",\"orderType\":\"Y\",\"builtType\":\"01\",\"researchType\":\"04\",\"createUnit\":\"1000010100\",\"subjectNumber\":\"CX-ZZ-20250814-0-08929\",\"totalInvest\":850000.12,\"laborCost\":90000.12,\"directInputCost\":50000,\"developmentCost\":550000,\"otherCost\":160000,\"constructionContent\":\"1\",\"remarks\":\"无\",\"directInputCostK\":20000,\"directInputCostC\":30000,\"developmentCostK\":50000,\"developmentCostC\":500000,\"secondaryType\":\"15\",\"currentInvest\":850000.12,\"uesdInvest\":0,\"remainInvest\":0,\"siteId\":\"发生的发斯蒂芬\"},{\"sysFlg\":\"CHNTZCP\",\"actionType\":\"ADD\",\"requestId\":\"CHNTZCP20250819145729952161\",\"isNew\":\"1\",\"budgetCode\":\"2024FY0250206201230003081425\",\"budgetName\":\"基于结构检测的拉线塔加固技术研究ces-20250814\",\"budgetYear\":\"2023\",\"professionLine\":\"Z0\",\"primaryType\":\"01\",\"busiType\":\"06\",\"orderType\":\"Y\",\"builtType\":\"01\",\"researchType\":\"04\",\"createUnit\":\"1000010100\",\"subjectNumber\":\"CX-ZZ-20250814-0-08929\",\"totalInvest\":850000.12,\"laborCost\":90000.12,\"directInputCost\":50000,\"developmentCost\":550000,\"otherCost\":160000,\"constructionContent\":\"1\",\"remarks\":\"无\",\"directInputCostK\":20000,\"directInputCostC\":30000,\"developmentCostK\":50000,\"developmentCostC\":500000,\"secondaryType\":\"15\",\"currentInvest\":850000.12,\"uesdInvest\":0,\"remainInvest\":0,\"siteId\":\"发生的发斯蒂芬\"}]";

        Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm").create();

        List<BudgetSearchBudgetRequestParam> list = gson.fromJson(
                da,
                new TypeToken<List<BudgetSearchBudgetRequestParam>>() {}.getType()
        );
        String paramNews = gson.toJson(list);
        for (BudgetSearchBudgetRequestParam budgetSearchBudgetRequestParam : list) {
            System.out.println(budgetSearchBudgetRequestParam.getActionType());
        }
        System.out.println(paramNews);
    }

}
