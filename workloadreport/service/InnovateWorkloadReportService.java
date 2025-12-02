package com.ultra.uflow.extend.innovatev4.workloadreport.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovate.extend.service.InnovateConfigRoleService;
import com.ultra.uflow.extend.innovate.orginnovate.model.WebServiceLog;
import com.ultra.uflow.extend.innovate.orginnovate.service.WebServiceLogService;
import com.ultra.uflow.extend.innovate.utils.PropertiesUtil;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.innovateproject.sync.SendSTIProjectBudgetData;
import com.ultra.uflow.extend.innovatev4.newinnovateproject.service.GetPersonMessageService;
import com.ultra.uflow.extend.innovatev4.workloadReport2.service.WorkloadReportThresholdValueService;
import com.ultra.uflow.extend.innovatev4.workloadreport.dao.InnovateWorkloadReportDao;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.InnovateWorkloadReport;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.util.DemandUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.xml.rpc.ServiceException;
import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Transactional
public class InnovateWorkloadReportService extends BaseService<InnovateWorkloadReport> {

    @Autowired
    private InnovateWorkloadReportDao innovateWorkloadReportDao;

    @Autowired
    private ProcessService processService;
    @Autowired
    private UserCenterService userCenterService;

    @Autowired
    private FormDataService formDataService;

    @Autowired
    private InnovateBudgetInfoService innovateBudgetInfoService;

    @Autowired
    private InnovateBudgetSearchservice innovateBudgetSearchservice;

    @Autowired
    private WorkloadReportThresholdValueService workloadReportThresholdValueService;

    @Autowired
    private WebServiceLogService webServiceLogService;
    @Autowired
    private InnovateConfigRoleService innovateConfigRoleService;

    @Autowired
    private GetPersonMessageService getPersonMessageService;


    private final Logger logger = Logger.getLogger(InnovateWorkloadReportService.class);

    private  static final Pattern pattern=Pattern.compile("-?[0-9]+(\\\\/[0-9]+)?");

    @Override
    protected BaseDao<InnovateWorkloadReport> getDao() {
        return innovateWorkloadReportDao;
    }

    /**
     * 根据工单id，获取工作量数据
     *
     * @param processId
     * @return
     */
    public List<InnovateWorkloadReport> getGroupMemberInfoByProcess(Long processId) {
        return innovateWorkloadReportDao.findWorkloadByProcess(processId);
    }

    public List<InnovateWorkloadReport> findWorkloadByProjectProcess(Long processId) {
        return innovateWorkloadReportDao.findWorkloadByProjectProcess(processId);
    }

    /**
     * 添加工作量记录
     *
     * @param processId
     * @param fieldName
     * @param value
     */
    @SuppressWarnings("unchecked")
    public void addWorkloadInfo(Long processId, String fieldName, String value) {
        boolean datas = StringUtils.contains(value, "datas");
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    innovateWorkloadReportDao.deleteOldWorkloads(processId);
                    for (Map<String, Object> values : valueList) {
                        String projectProcssId = (String) values.get("projectProcssId");
                        String projectName = (String) values.get("projectName");
                        if (StringUtils.isEmpty(projectName)) {
                            projectName = (String) formDataService.getProcessFieldValue(processId, "projectName");
                        }
                        String projectCode = (String) values.get("projectCode");
                        if (StringUtils.isEmpty(projectCode)) {
                            projectCode = (String) formDataService.getProcessFieldValue(processId, "projectCode");
                        }
                        String reportMonth = (String) values.get("reportMonth");
                        String staffName = (String) values.get("staffName");
                        String staffName_ = (String) values.get("staffName_");
                        if (StringUtils.isEmpty(staffName_)) {
                            Staff staff = userCenterService.getStaff(staffName);
                            if (staff != null) {
                                staffName_ = staff.getName();
                            }
                        }
                        String staffAccount = (String) values.get("staffAccount");
                        String projectLevel = (String) values.get("projectLevel");
                        String workload = (String) values.get("workload");
                        String projectContent = (String) values.get("projectContent");
                        String remarks = (String) values.get("remarks");
                        String major = (String) values.get("major");


                        InnovateWorkloadReport info = new InnovateWorkloadReport();
                        info.setProjectProcssId(Long.parseLong(projectProcssId));
                        info.setProjectName(projectName);
                        info.setProjectCode(projectCode);
                        info.setReportMonth(reportMonth);
                        info.setProcessId(processId);
                        info.setStaffName(staffName);
                        info.setStaffName_(staffName_);
                        info.setStaffAccount(staffAccount);
                        info.setProjectLevel(projectLevel);
                        info.setWorkload(workload);
                        info.setProjectContent(projectContent);
                        info.setRemarks(remarks);
                        info.setMajor(major);
                        innovateWorkloadReportDao.save(info);
                    }
                }
            }
        }


    }

    /**
     * 判断项目的工作量是否已上报
     *
     * @param projectCode
     * @param reportMonth
     * @return
     */
    public boolean isWorkloadReport(String projectCode, String reportMonth) {
        boolean flag = false;
        List<InnovateWorkloadReport> ls = innovateWorkloadReportDao.findWorkloadByCodeAndMonth(projectCode, reportMonth);
        if (ls != null && ls.size() > 0) {
            InnovateWorkloadReport workload = ls.get(0);
            ProcessInfo process = processService.get(workload.getProcessId());
            String taskName = process.getTaskName();
            if (!"项目经理提交".equals(taskName)) {
                flag = true;
            }
        }
        return flag;
    }

    public Object getWorkloadInfoJsons(Long processId) {
        List<InnovateWorkloadReport> workloadInfos = innovateWorkloadReportDao.findWorkloadByProcess(processId);
        if (workloadInfos != null) {
            return JSON.toJSONString(workloadInfos);
        }
        return workloadInfos;
    }

    public List<InnovateWorkloadReport> getWorkloadInfoList(Long processId) {
        List<InnovateWorkloadReport> workloadInfos = innovateWorkloadReportDao.findWorkloadByProcess(processId);

        return workloadInfos;
    }

    /**
     * 获取工作量流程待办
     *
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Page getTodoList(int pageNo, int pageSize) {
        String staffAccount = null;
        try {
            staffAccount = getCurrentStaffAccount();
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        return innovateWorkloadReportDao.getTodoList(staffAccount, pageNo, pageSize);
    }

    /**
     * 工作量上报列表查询
     *
     * @param pageNo
     * @param pageSize
     * @param params
     * @return
     */
    public Page getWorkloadReport(int pageNo, int pageSize, Map<String, String> params) throws NotLoginException {

        Staff staff = userCenterService.getCurrentStaff();
        logger.info("登录人账号："+staff.getCode()+",登录人省份："+staff.getProvince()+",登录人部门id："+staff.getDeptId());
        String loginAccount = staff.getCode();
        String loginProvince = "";
        String loginDeptId = "";

        List<String> manCostCanList = innovateBudgetInfoService.getManCostCanShow("创新项目综合查询");
        if(manCostCanList != null && manCostCanList.size()>0){
            for (String userCode : manCostCanList) {
                if(loginAccount.equals(userCode)){
                    loginAccount = "";
                    break;
                }
            }
        }
        if(StringUtils.isNotEmpty(loginAccount)){
            //创新项目立项各环节审批人
            List<InnovateConfigRole> innovateConfigRoleList2 = innovateConfigRoleService.getRole5("创新项目立项",loginAccount);
            if(innovateConfigRoleList2 != null){
                for(InnovateConfigRole innovateConfigRole : innovateConfigRoleList2){
                    if(StringUtils.isNotEmpty(innovateConfigRole.getAccount())){
                        String[] accounts = innovateConfigRole.getAccount().split(",");
                        for (String acc : accounts) {
                            if(loginAccount.equals(acc)){
                                loginProvince = staff.getProvince();
                                loginAccount = "";
                                break;
                            }
                        }
                    }
                    if(StringUtils.isNotEmpty(loginProvince)){
                        break;
                    }
                }
            }
        }

        if(StringUtils.isNotEmpty(loginProvince)){
            if("总部".equals(loginProvince)){
                loginDeptId = staff.getDeptId();
                loginProvince = "";
            }
        }

        params.put("loginAccount", loginAccount);
        params.put("loginProvince", loginProvince);
        params.put("loginDeptId", loginDeptId);
        params.put("currentAccount", staff.getCode());

        Page<HashMap<String, Object>> workloadReport = innovateWorkloadReportDao.getWorkloadReport(pageNo, pageSize, params);
        return workloadReport;
    }


    /**
     * 工作量明细列表查询
     *
     * @param pageNo
     * @param pageSize
     * @param params
     * @return
     */
    public Page getWorkloadReportDetail(int pageNo, int pageSize, Map<String, String> params) throws NotLoginException {
        //当前登录人
        /*String staffAccount = userCenterService.getCurrentStaffAccount();
        List<String> manCostCanShow = innovateBudgetInfoService.getManCostCanShow("工作量明细管理员");
        int num=0;
        for (int i = 0; i < manCostCanShow.size(); i++) {
            Staff nowStaff =  innovateBudgetInfoService.getNowStaff();//当前登录人
            if (nowStaff!=null){
                if (manCostCanShow.get(i).equals(nowStaff.getCode().trim())){
                    num++;
                }
            }
        }
        if (num>0){
            params.put("staff", null);
        }else {
            params.put("staff", staffAccount);
        }*/

        Staff staff = userCenterService.getCurrentStaff();
        logger.info("登录人账号："+staff.getCode()+",登录人省份："+staff.getProvince()+",登录人部门id："+staff.getDeptId());
        String loginAccount = staff.getCode();
        String loginProvince = "";
        String loginDeptId = "";

        List<String> manCostCanList = innovateBudgetInfoService.getManCostCanShow("创新项目综合查询");
        if(manCostCanList != null && manCostCanList.size()>0){
            for (String userCode : manCostCanList) {
                if(loginAccount.equals(userCode)){
                    loginAccount = "";
                    break;
                }
            }
        }
        if(StringUtils.isNotEmpty(loginAccount)){
            //创新项目立项各环节审批人
            List<InnovateConfigRole> innovateConfigRoleList2 = innovateConfigRoleService.getRole5("创新项目立项",loginAccount);
            if(innovateConfigRoleList2 != null){
                for(InnovateConfigRole innovateConfigRole : innovateConfigRoleList2){
                    if(StringUtils.isNotEmpty(innovateConfigRole.getAccount())){
                        String[] accounts = innovateConfigRole.getAccount().split(",");
                        for (String acc : accounts) {
                            if(loginAccount.equals(acc)){
                                loginProvince = staff.getProvince();
                                loginAccount = "";
                                break;
                            }
                        }
                    }
                    if(StringUtils.isNotEmpty(loginProvince)){
                        break;
                    }
                }
            }
        }

        if(StringUtils.isNotEmpty(loginProvince)){
            if("总部".equals(loginProvince)){
                loginDeptId = staff.getDeptId();
                loginProvince = "";
            }
        }

        params.put("loginAccount", loginAccount);
        params.put("loginProvince", loginProvince);
        params.put("loginDeptId", loginDeptId);
        params.put("currentAccount", staff.getCode());
        return innovateWorkloadReportDao.getWorkloadReportDetail(pageNo, pageSize, params);
    }

    /**
     * 工作量明细列表导出
     *
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<String, String>> getWorkloadReportDetailExcelExportData(Map<String, String> params, Integer pageNo, Integer pageSize) throws NotLoginException {
        //当前登录人
        /*String staffAccount = userCenterService.getCurrentStaffAccount();
        List<String> manCostCanShow = innovateBudgetInfoService.getManCostCanShow("工作量明细管理员");
        int num=0;
        for (int i = 0; i < manCostCanShow.size(); i++) {
            Staff nowStaff =  innovateBudgetInfoService.getNowStaff();//当前登录人
            if (nowStaff!=null){
                if (manCostCanShow.get(i).equals(nowStaff.getCode().trim())){
                    num++;
                }
            }
        }
        if (num>0){
            params.put("staff", null);
        }else {
            params.put("staff", staffAccount);
        }*/

        Staff staff = userCenterService.getCurrentStaff();
        logger.info("登录人账号："+staff.getCode()+",登录人省份："+staff.getProvince()+",登录人部门id："+staff.getDeptId());
        String loginAccount = staff.getCode();
        String loginProvince = "";
        String loginDeptId = "";

        List<String> manCostCanList = innovateBudgetInfoService.getManCostCanShow("创新项目综合查询");
        if(manCostCanList != null && manCostCanList.size()>0){
            for (String userCode : manCostCanList) {
                if(loginAccount.equals(userCode)){
                    loginAccount = "";
                    break;
                }
            }
        }
        if(StringUtils.isNotEmpty(loginAccount)){
            //创新项目立项各环节审批人
            List<InnovateConfigRole> innovateConfigRoleList2 = innovateConfigRoleService.getRole5("创新项目立项",loginAccount);
            if(innovateConfigRoleList2 != null){
                for(InnovateConfigRole innovateConfigRole : innovateConfigRoleList2){
                    if(StringUtils.isNotEmpty(innovateConfigRole.getAccount())){
                        String[] accounts = innovateConfigRole.getAccount().split(",");
                        for (String acc : accounts) {
                            if(loginAccount.equals(acc)){
                                loginProvince = staff.getProvince();
                                loginAccount = "";
                                break;
                            }
                        }
                    }
                    if(StringUtils.isNotEmpty(loginProvince)){
                        break;
                    }
                }
            }
        }

        if(StringUtils.isNotEmpty(loginProvince)){
            if("总部".equals(loginProvince)){
                loginDeptId = staff.getDeptId();
                loginProvince = "";
            }
        }

        params.put("loginAccount", loginAccount);
        params.put("loginProvince", loginProvince);
        params.put("loginDeptId", loginDeptId);
        params.put("currentAccount", staff.getCode());

        return innovateWorkloadReportDao.getWorkloadReportDetailExcelExportData(pageNo, pageSize, params);
    }

    /**
     * 人工费用列表查询
     *
     * @param pageNo
     * @param pageSize
     * @param params
     * @return
     */
    public Page getManCost(int pageNo, int pageSize, Map<String, String> params) throws NotLoginException {
        //当前登录人
        /*String staffAccount = userCenterService.getCurrentStaffAccount();
        List<String> manCostCanShow = innovateBudgetInfoService.getManCostCanShow("创新项目");
        int num=0;
        for (int i = 0; i < manCostCanShow.size(); i++) {
            Staff nowStaff =  innovateBudgetInfoService.getNowStaff();//当前登录人
            if (nowStaff!=null){
                if (manCostCanShow.get(i).equals(nowStaff.getCode().trim())){
                    num++;
                }
            }
        }
        if (num>0){
            params.put("staff", null);
        }else {
            params.put("staff", staffAccount);
        }*/

        Staff staff = userCenterService.getCurrentStaff();
        logger.info("登录人账号："+staff.getCode()+",登录人省份："+staff.getProvince()+",登录人部门id："+staff.getDeptId());
        String loginAccount = staff.getCode();
        String loginProvince = "";
        String loginDeptId = "";

        List<String> manCostCanList = innovateBudgetInfoService.getManCostCanShow("创新项目综合查询");
        if(manCostCanList != null && manCostCanList.size()>0){
            for (String userCode : manCostCanList) {
                if(loginAccount.equals(userCode)){
                    loginAccount = "";
                    break;
                }
            }
        }
        if(StringUtils.isNotEmpty(loginAccount)){
            //创新项目立项各环节审批人
            List<InnovateConfigRole> innovateConfigRoleList2 = innovateConfigRoleService.getRole5("创新项目立项",loginAccount);
            if(innovateConfigRoleList2 != null){
                for(InnovateConfigRole innovateConfigRole : innovateConfigRoleList2){
                    if(StringUtils.isNotEmpty(innovateConfigRole.getAccount())){
                        String[] accounts = innovateConfigRole.getAccount().split(",");
                        for (String acc : accounts) {
                            if(loginAccount.equals(acc)){
                                loginProvince = staff.getProvince();
                                loginAccount = "";
                                break;
                            }
                        }
                    }
                    if(StringUtils.isNotEmpty(loginProvince)){
                        break;
                    }
                }
            }
        }

        if(StringUtils.isNotEmpty(loginProvince)){
            if("总部".equals(loginProvince)){
                loginDeptId = staff.getDeptId();
                loginProvince = "";
            }
        }

        params.put("loginAccount", loginAccount);
        params.put("loginProvince", loginProvince);
        params.put("loginDeptId", loginDeptId);
        params.put("currentAccount", staff.getCode());

        Page manCost = innovateWorkloadReportDao.getManCost(pageNo, pageSize, params);
        List listData = manCost.getData();
            for (int i = 0; i < listData.size(); i++) {
                Map<String, Object> maps = (Map<String, Object>) listData.get(i);
                String projectCode = maps.get("PROJECT_CODE").toString();
                String reportMonth = maps.get("REPORT_DATE").toString();
                String month = reportMonth.replace("-", "年");
                month=month+"月";
                List<InnovateWorkloadReport> ls = innovateWorkloadReportDao.findWorkloadByCodeAndMonth(projectCode, month);
                if (ls!=null){
                    maps.put("CYRS",ls.size());
                }else {
                    maps.put("CYRS",null);
                }
            }
        return manCost;
    }

    /**
     * 人工费用导出
     *
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<String, String>> getManCostExcelExportData(Map<String, String> params, Integer pageNo, Integer pageSize) throws NotLoginException {
        pageSize = 30000;
        //当前登录人
        /*String staffAccount = userCenterService.getCurrentStaffAccount();
        List<String> manCostCanShow = innovateBudgetInfoService.getManCostCanShow("创新项目");
        int num=0;
        for (int i = 0; i < manCostCanShow.size(); i++) {
            Staff nowStaff =  innovateBudgetInfoService.getNowStaff();//当前登录人
            if (nowStaff!=null){
                if (manCostCanShow.get(i).equals(nowStaff.getCode().trim())){
                    num++;
                }
            }
        }
        if (num>0){
            params.put("staff", null);
        }else {
            params.put("staff", staffAccount);
        }*/
        Staff staff = userCenterService.getCurrentStaff();
        logger.info("登录人账号："+staff.getCode()+",登录人省份："+staff.getProvince()+",登录人部门id："+staff.getDeptId());
        String loginAccount = staff.getCode();
        String loginProvince = "";
        String loginDeptId = "";

        List<String> manCostCanList = innovateBudgetInfoService.getManCostCanShow("创新项目综合查询");
        if(manCostCanList != null && manCostCanList.size()>0){
            for (String userCode : manCostCanList) {
                if(loginAccount.equals(userCode)){
                    loginAccount = "";
                    break;
                }
            }
        }
        if(StringUtils.isNotEmpty(loginAccount)){
            //创新项目立项各环节审批人
            List<InnovateConfigRole> innovateConfigRoleList2 = innovateConfigRoleService.getRole5("创新项目立项",loginAccount);
            if(innovateConfigRoleList2 != null){
                for(InnovateConfigRole innovateConfigRole : innovateConfigRoleList2){
                    if(StringUtils.isNotEmpty(innovateConfigRole.getAccount())){
                        String[] accounts = innovateConfigRole.getAccount().split(",");
                        for (String acc : accounts) {
                            if(loginAccount.equals(acc)){
                                loginProvince = staff.getProvince();
                                loginAccount = "";
                                break;
                            }
                        }
                    }
                    if(StringUtils.isNotEmpty(loginProvince)){
                        break;
                    }
                }
            }
        }

        if(StringUtils.isNotEmpty(loginProvince)){
            if("总部".equals(loginProvince)){
                loginDeptId = staff.getDeptId();
                loginProvince = "";
            }
        }

        params.put("loginAccount", loginAccount);
        params.put("loginProvince", loginProvince);
        params.put("loginDeptId", loginDeptId);
        params.put("currentAccount", staff.getCode());
        List<Map<String, String>> manCostExcelExportData = innovateWorkloadReportDao.getManCostExcelExportData(pageNo, pageSize, params);

        Page manCost = innovateWorkloadReportDao.getManCost(pageNo, pageSize, params);
        List listData = manCost.getData();
        for (Map<String, String> manCostExcelExportDatum : manCostExcelExportData) {




            for (int i = 0; i < listData.size(); i++) {
                Map<String, Object> maps = (Map<String, Object>) listData.get(i);
                Object id_ = manCostExcelExportDatum.get("ID_");
                String id_1 = maps.get("ID_").toString();
                if (id_.toString().equals(id_1)) {
                    manCostExcelExportDatum.put("PROJECT_COST", maps.get("PROJECT_COST").toString());
                }
            }

        }
        return manCostExcelExportData;

    }

    /**
     * 人工费用按月份导出
     *
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<String, String>> getManCostExcelExportDataByMonth(Map<String, String> params, Integer pageNo, Integer pageSize) throws NotLoginException {
        pageSize = 30000;
        //当前登录人
        /*String staffAccount = userCenterService.getCurrentStaffAccount();
        List<String> manCostCanShow = innovateBudgetInfoService.getManCostCanShow("创新项目");
        int num=0;
        for (int i = 0; i < manCostCanShow.size(); i++) {
            Staff nowStaff =  innovateBudgetInfoService.getNowStaff();//当前登录人
            if (nowStaff!=null){
                if (manCostCanShow.get(i).equals(nowStaff.getCode().trim())){
                    num++;
                }
            }
        }
        if (num>0){
            params.put("staff", null);
        }else {
            params.put("staff", staffAccount);
        }*/
        Staff staff = userCenterService.getCurrentStaff();
        logger.info("登录人账号："+staff.getCode()+",登录人省份："+staff.getProvince()+",登录人部门id："+staff.getDeptId());
        String loginAccount = staff.getCode();
        String loginProvince = "";
        String loginDeptId = "";

        List<String> manCostCanList = innovateBudgetInfoService.getManCostCanShow("创新项目综合查询");
        if(manCostCanList != null && manCostCanList.size()>0){
            for (String userCode : manCostCanList) {
                if(loginAccount.equals(userCode)){
                    loginAccount = "";
                    break;
                }
            }
        }
        if(StringUtils.isNotEmpty(loginAccount)){
            //创新项目立项各环节审批人
            List<InnovateConfigRole> innovateConfigRoleList2 = innovateConfigRoleService.getRole5("创新项目立项",loginAccount);
            if(innovateConfigRoleList2 != null){
                for(InnovateConfigRole innovateConfigRole : innovateConfigRoleList2){
                    if(StringUtils.isNotEmpty(innovateConfigRole.getAccount())){
                        String[] accounts = innovateConfigRole.getAccount().split(",");
                        for (String acc : accounts) {
                            if(loginAccount.equals(acc)){
                                loginProvince = staff.getProvince();
                                loginAccount = "";
                                break;
                            }
                        }
                    }
                    if(StringUtils.isNotEmpty(loginProvince)){
                        break;
                    }
                }
            }
        }

        if(StringUtils.isNotEmpty(loginProvince)){
            if("总部".equals(loginProvince)){
                loginDeptId = staff.getDeptId();
                loginProvince = "";
            }
        }

        params.put("loginAccount", loginAccount);
        params.put("loginProvince", loginProvince);
        params.put("loginDeptId", loginDeptId);
        params.put("currentAccount", staff.getCode());
        return innovateWorkloadReportDao.getManCostExcelExportDataByMonth(pageNo, pageSize, params);
    }

    public List<Map<String, String>> newTrees(List<Map<String, String>> trees){
        List<Map<String, String>> mapList=new ArrayList<Map<String, String>>();
        Map map=new HashMap();
        for (Map<String, String> tree : trees) {
            String you= (String ) tree.get("PROJECT_CODE");
            if (!map.containsKey(you)){
                // map不包含此key
                map.put(you,you);
                mapList.add(tree);
            }
        }
        return mapList;
    }
    /**
     * 剩余人工费用导出
     *
     * @param params   参数
     * @param pageNo   当前页码
     * @param pageSize 每页个数
     * @return
     */
    public List<Map<String, String>> getSurplusLabourExcelExportDataByMonth(Map<String, String> params, Integer pageNo, Integer pageSize) throws NotLoginException {
        //当前登录人
        pageSize=30000;
        /*String staffAccount = userCenterService.getCurrentStaffAccount();
        List<String> manCostCanShow = innovateBudgetInfoService.getManCostCanShow("创新项目");
        int num=0;
        for (int i = 0; i < manCostCanShow.size(); i++) {
            Staff nowStaff =  innovateBudgetInfoService.getNowStaff();//当前登录人
            if (nowStaff!=null){
                if (manCostCanShow.get(i).equals(nowStaff.getCode().trim())){
                    num++;
                }
            }
        }
        if (num>0){
            params.put("staff", null);
        }else {
            params.put("staff", staffAccount);
        }*/
        Staff currentStaff = userCenterService.getCurrentStaff();
        logger.info("登录人账号："+currentStaff.getCode()+",登录人省份："+currentStaff.getProvince()+",登录人部门id："+currentStaff.getDeptId());
        String loginAccount = currentStaff.getCode();
        String loginProvince = "";
        String loginDeptId = "";

        List<String> manCostCanList = innovateBudgetInfoService.getManCostCanShow("创新项目综合查询");
        if(manCostCanList != null && manCostCanList.size()>0){
            for (String userCode : manCostCanList) {
                if(loginAccount.equals(userCode)){
                    loginAccount = "";
                    break;
                }
            }
        }
        if(StringUtils.isNotEmpty(loginAccount)){
            //创新项目立项各环节审批人
            List<InnovateConfigRole> innovateConfigRoleList2 = innovateConfigRoleService.getRole5("创新项目立项",loginAccount);
            if(innovateConfigRoleList2 != null){
                for(InnovateConfigRole innovateConfigRole : innovateConfigRoleList2){
                    if(StringUtils.isNotEmpty(innovateConfigRole.getAccount())){
                        String[] accounts = innovateConfigRole.getAccount().split(",");
                        for (String acc : accounts) {
                            if(loginAccount.equals(acc)){
                                loginProvince = currentStaff.getProvince();
                                loginAccount = "";
                                break;
                            }
                        }
                    }
                    if(StringUtils.isNotEmpty(loginProvince)){
                        break;
                    }
                }
            }
        }

        if(StringUtils.isNotEmpty(loginProvince)){
            if("总部".equals(loginProvince)){
                loginDeptId = currentStaff.getDeptId();
                loginProvince = "";
            }
        }

        params.put("loginAccount", loginAccount);
        params.put("loginProvince", loginProvince);
        params.put("loginDeptId", loginDeptId);
        params.put("currentAccount", currentStaff.getCode());
        //查询结果数据
        List<Map<String, String>> manCostExcelExportData = innovateWorkloadReportDao.getManCostExcelExportData(pageNo, pageSize, params);
        List<Map<String, String>> newTrees = this.newTrees(manCostExcelExportData);
        for (Map<String, String> dataMap : newTrees) {
//            分成三种情况:
//            1如果研发单位是空,去底层表查询
//            2如果研发不是空,并且查不出来,不是数字,就用当前研发单位
//            2如果研发单位不是空,并且是数字,查询出来,用研发单位,如果查不出来,从推送表查询
            //研发项目编码
            String projectCode = dataMap.get("PROJECT_CODE");
            InnovativeInfo innovativeInfo = innovateBudgetInfoService.findInfoByKey(projectCode);
            String researchAndDeUnit=null;
            if (innovativeInfo!=null){
                if (innovativeInfo.getResearchanddeunit()==null){
                    if ("否".equals(innovativeInfo.getFormtemplate_())){
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(innovativeInfo.getProcessId(), "researchAndDeUnit1");
                    }else {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(innovativeInfo.getProcessId(), "researchAndDeUnit");
                    }

                     if ("undefined".equals(researchAndDeUnit)){
                         Staff staff = userCenterService.getStaff(innovativeInfo.getCreator());
                         if (staff!=null){
                             int index1 = staff.getUserOrgs().lastIndexOf(".");
                             String ss1 = staff.getUserOrgs().substring(index1+1);
                             researchAndDeUnit=ss1;
                         }
                     }
                }else {
                    //判断是否可以转换为数字类型
                    researchAndDeUnit = innovativeInfo.getResearchanddeunit();
                    if (pattern.matcher(researchAndDeUnit).matches()){
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size()>0){
                            researchAndDeUnit=unit.get(0);
                        }
                    }else {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size()>0){
                            researchAndDeUnit=unit.get(0);
                        }
                    }
                }
                if (StringUtils.isEmpty(researchAndDeUnit)){
                    Staff staff = userCenterService.getStaff(innovativeInfo.getCreator());
                    if (staff!=null){
                        int index1 = staff.getUserOrgs().lastIndexOf(".");
                        String ss1 = staff.getUserOrgs().substring(index1+1);
                        researchAndDeUnit=ss1;

                    }
                }
                //预算编码
                dataMap.put("BUDGET",innovativeInfo.getBudgetcoding());
                //研发单位
                if (StringUtils.isEmpty(researchAndDeUnit)){
                    Staff staff = userCenterService.getStaff(innovativeInfo.getCreator());
                    if (staff!=null){
                        int index1 = staff.getUserOrgs().lastIndexOf(".");
                        String ss1 = staff.getUserOrgs().substring(index1+1);
                        researchAndDeUnit=ss1;
                    }
                }
            }
            dataMap.put("UNIT",researchAndDeUnit);
            String laborCost = null;
            //人力推送数据(人力推送所有的数据)
            BigDecimal projectCostNumber =new BigDecimal(0.0).setScale(2, BigDecimal.ROUND_HALF_UP);;
            //项目计划人工费用
            BigDecimal laborCostNum =new BigDecimal(0.0).setScale(2, BigDecimal.ROUND_HALF_UP);;
            if(innovativeInfo!=null){
                if (StringUtils.isNotEmpty(innovativeInfo.getCostbudget())) {
                    String costbudget = innovativeInfo.getCostbudget();
                    Map<String, String> codeMap = new Gson().fromJson(costbudget, new TypeToken<HashMap<String, String>>() {
                    }.getType());
                    laborCost = codeMap.get("laborCost");
                    if (laborCost == null || laborCost.length() == 0) {
                        laborCost = "0";
                    }
                }
            }
            List<Map<Object, Object>> maps = workloadReportThresholdValueService.queryWorkLoadManCostSumByKey(projectCode);
            if (maps.size() > 0) {
                String sum = maps.get(0).get("PROJECT_COSTSUM").toString();
                BigDecimal bd = new BigDecimal(sum).setScale(2, BigDecimal.ROUND_HALF_UP);
                projectCostNumber =bd;
            }
            if (StringUtils.isNotEmpty(laborCost)) {
                BigDecimal bd = new BigDecimal(laborCost).setScale(2, BigDecimal.ROUND_HALF_UP);
                laborCostNum =bd;
            }
            //项目计划人工费用
            dataMap.put("LabourCost",String.valueOf(laborCostNum));
            //剩余人工费用
            BigDecimal last = laborCostNum.subtract(projectCostNumber);
            dataMap.put("manCostResidue", String.valueOf(last));
            Date date = new Date();
            //得到日历的实例
            Calendar calendar = Calendar.getInstance();
            //将现在的时间赋值给Calendar对象
            calendar.setTime(date);
            //取得年份
            int c_year = calendar.get(Calendar.YEAR);
            int c_month = calendar.get(Calendar.MONTH)+1;
            //每月
            List<Map<Object, Object>> maps1 = workloadReportThresholdValueService.queryWorkLoadManCostByKey(projectCode, String.valueOf(c_year));
            if (maps1.size()>0){
                for (Map<Object, Object> map : maps1) {
                    if ((String.valueOf(c_year)+"-01").equals(map.get("REPORT_DATE"))){
                        dataMap.put("January", map.get("PROJECT_COST").toString());
                    }
                    if ((String.valueOf(c_year)+"-02").equals(map.get("REPORT_DATE"))){
                        dataMap.put("February", map.get("PROJECT_COST").toString());
                    }
                    if ((String.valueOf(c_year)+"-03").equals(map.get("REPORT_DATE"))){
                        dataMap.put("March", map.get("PROJECT_COST").toString());
                    }
                    if ((String.valueOf(c_year)+"-04").equals(map.get("REPORT_DATE"))){
                        dataMap.put("April", map.get("PROJECT_COST").toString());
                    }
                    if ((String.valueOf(c_year)+"-05").equals(map.get("REPORT_DATE"))){
                        dataMap.put("May", map.get("PROJECT_COST").toString());
                    }
                    if ((String.valueOf(c_year)+"-06").equals(map.get("REPORT_DATE"))){
                        dataMap.put("June", map.get("PROJECT_COST").toString());
                    }
                    if ((String.valueOf(c_year)+"-07").equals(map.get("REPORT_DATE"))){
                        dataMap.put("July", map.get("PROJECT_COST").toString());
                    }
                    if ((String.valueOf(c_year)+"-08").equals(map.get("REPORT_DATE"))){
                        dataMap.put("August", map.get("PROJECT_COST").toString());
                    }
                    if ((String.valueOf(c_year)+"-09").equals(map.get("REPORT_DATE"))){
                        dataMap.put("September", map.get("PROJECT_COST").toString());
                    }
                    if ((String.valueOf(c_year)+"-10").equals(map.get("REPORT_DATE"))){
                        dataMap.put("October", map.get("PROJECT_COST").toString());
                    }
                    if ((String.valueOf(c_year)+"-11").equals(map.get("REPORT_DATE"))){
                        dataMap.put("November", map.get("PROJECT_COST").toString());
                    }
                    if ((String.valueOf(c_year)+"-12").equals(map.get("REPORT_DATE"))){
                        dataMap.put("December", map.get("PROJECT_COST").toString());
                    }
                }
            }else {
                dataMap.put("January", "");
                dataMap.put("February", "");
                dataMap.put("March", "");
                dataMap.put("April", "");
                dataMap.put("May", "");
                dataMap.put("June", "");
                dataMap.put("July", "");
                dataMap.put("August", "");
                dataMap.put("September", "");
                dataMap.put("October", "");
                dataMap.put("November", "");
                dataMap.put("December", "");
            }


            //本年人工费用合计
            List<Map<Object, Object>> maps2 = workloadReportThresholdValueService.queryWorkLoadManCostByKeySum(projectCode, String.valueOf(c_year));
            String sum = maps2.get(0).get("SUM").toString();
            BigDecimal nowYearSum =new BigDecimal(0.0).setScale(2, BigDecimal.ROUND_HALF_UP);;
            BigDecimal bd = new BigDecimal(sum).setScale(2, BigDecimal.ROUND_HALF_UP);
            nowYearSum=bd;
            if (maps2.size()>0){
                dataMap.put("NowYearManCost", String.valueOf(nowYearSum));
            }
            //非本年人工费用合计
            BigDecimal v = projectCostNumber.subtract(nowYearSum);
            dataMap.put("NotNowYearManCost", String.valueOf(v));
            //本项目本年人数
            if (innovativeInfo!=null){
                //所有的人员信息
                List<InnovateWorkloadReport> listAllPerson = this.findWorkloadByProjectProcess(innovativeInfo.getProcessId());
                //本年人数集合
                HashSet<String> yearAccoutListAll = new HashSet<String>();
                if (listAllPerson!=null){
                    for (InnovateWorkloadReport allPerson : listAllPerson) {
                        if (String.valueOf(c_year).equals(allPerson.getReportMonth().substring(0,4))){
                            yearAccoutListAll.add(allPerson.getStaffAccount());
                        }
                    }
                }
                dataMap.put("YEAR_NUMBER",String.valueOf(yearAccoutListAll.size()!=0 ?yearAccoutListAll.size() :""));
            }


            //参与人数
            for (int i1 = 1; i1 <13;i1++){
                //本年月份
                StringBuffer reportMonth = new StringBuffer();
                reportMonth.append(c_year+"年");
                if (i1<10){
                    reportMonth.append("0"+i1+"月");
                }else {
                    reportMonth.append(i1+"月");
                }

                List<InnovateWorkloadReport> ls = innovateWorkloadReportDao.findWorkloadByCodeAndMonth(projectCode, reportMonth.toString());
                String cyrs="CYRS"+i1;
                if (ls!=null){
                    dataMap.put(cyrs,ls.size()+"");
                }else {
                    dataMap.put(cyrs,null);
                }
            }
            //本月新增人数
            //本年月份
            StringBuffer reportMonth = new StringBuffer();
            reportMonth.append(c_year+"年");
            if (c_month<10){
                reportMonth.append("0"+c_month+"月");
            }else {
                reportMonth.append(c_month+"月");
            }
            //本月的人
            List<InnovateWorkloadReport> ls = innovateWorkloadReportDao.findWorkloadByCodeAndMonth(projectCode, reportMonth.toString());
            if (innovativeInfo!=null){
                //所有的人员信息
                List<InnovateWorkloadReport> list = this.findWorkloadByProjectProcess(innovativeInfo.getProcessId());
                //所有账号集合(不重复)-不包含本月数据
                HashSet<String> accoutListAll = new HashSet<String>();
                //当月所有账号集合(不重复)
                HashSet<String> monthList = new HashSet<String>();
                if (ls!=null){
                    for (InnovateWorkloadReport innovateWorkloadReport : list) {
                        if (!reportMonth.toString().equals(innovateWorkloadReport.getReportMonth())){
                            accoutListAll.add(innovateWorkloadReport.getStaffAccount());
                        }

                    }
                    for (InnovateWorkloadReport innovateWorkloadReport : ls) {
                        monthList.add(innovateWorkloadReport.getStaffAccount());
                    }

                    Iterator<String> iterator = monthList.iterator();

                    while (iterator.hasNext()) {
                        String monthP = (String) iterator.next();
                        for (String allP : accoutListAll) {
                            if (monthP.equals(allP)){
                                iterator.remove();
                                break;
                            }
                        }
                    }

                    dataMap.put("insertPerson",(monthList.size()!=0 ? monthList.size()+"":""));
                }else {
                    dataMap.put("insertPerson","");
                }
            }


        }
        return newTrees;
    }

    /**
     * 获取下拉列表
     *
     * @param domainCode
     * @return
     */
    public List<Map<String, String>> getDomainValue(String domainCode) {
        return innovateWorkloadReportDao.getDomainValue(domainCode);
    }

    /**
     * 获取预算的流程id
     *
     * @param id
     * @return
     */
    public Long getBudgetProcessId(Long id) {
        if (innovateWorkloadReportDao.getBudgetProcessId(id).size() > 0) {
            BigDecimal process = innovateWorkloadReportDao.getBudgetProcessId(id).get(0);
            BigDecimal bigDecimal = new BigDecimal(String.valueOf(process));
            long l = bigDecimal.longValue();
            return l;
        }
        return null;
    }
    public String getNumberByPProcessId(Long PProcessId) {
        String numberByPProcessId = innovateWorkloadReportDao.getNumberByPProcessId(PProcessId);
        return numberByPProcessId;
    }


    public void deleteByProcessId(Long processId) {
        innovateWorkloadReportDao.deleteByProcessId(processId);
    }


    /**
     * 获取下拉列表
     *
     * @param
     * @return
     */
    public List<Map<String, String>> researchCompanyVale() {
        return innovateWorkloadReportDao.researchCompanyVale();
    }

    public String queryRole(String type) throws NotLoginException {
        //工作量明细管理员
        if ("工作量明细管理员".equals(type)){
            List<String> manCostCanShow = innovateBudgetInfoService.getManCostCanShow(type);
            int num=0;
            for (int i = 0; i < manCostCanShow.size(); i++) {
                Staff nowStaff =  innovateBudgetInfoService.getNowStaff();//当前登录人
                if (nowStaff!=null){
                    if (manCostCanShow.get(i).equals(nowStaff.getCode().trim())){
                        num++;
                    }
                }
            }
            if (num>0){
                return "true";
            }else {
                HashMap<String, String> params = new HashMap<String, String>();
                Staff nowStaff =  innovateBudgetInfoService.getNowStaff();//当前登录人
                params.put("staff", nowStaff.getCode());
                //查询当前人有没有负责的项目
                Page manCost = innovateWorkloadReportDao.getWorkloadReportDetail(1, 10, params);
                List listData = manCost.getData();
                if (listData.size()>0){
                    return "true";
                }else {
                    return "false";
                }
            }
        }else {
            List<String> manCostCanShow = innovateBudgetInfoService.getManCostCanShow(type);
            int num=0;
            for (int i = 0; i < manCostCanShow.size(); i++) {
                Staff nowStaff =  innovateBudgetInfoService.getNowStaff();//当前登录人
                if (nowStaff!=null){
                    if (manCostCanShow.get(i).equals(nowStaff.getCode().trim())){
                        num++;
                    }
                }
            }
            //是管理员角色,返回
            if (num>0){
                return "true";
            }else {
                HashMap<String, String> params = new HashMap<String, String>();
                Staff nowStaff =  innovateBudgetInfoService.getNowStaff();//当前登录人
                params.put("staff", nowStaff.getCode());
                //查询当前人有没有负责的项目
                Page manCost = innovateWorkloadReportDao.getManCost(1, 10, params);
                List listData = manCost.getData();
                if (listData.size()>0){
                    return "true";
                }else {
                    return "false";
                }
            }
        }
    }

    /**
     * 重新推送人力数据
     * @param month
     * @param projectCode
     * @return
     */
    public HashMap<String, Object> pushManpowerAgain(String month,String projectCode) {
        HashMap<String, Object> result = new HashMap<String, Object>();
        try {
            if (StringUtils.isEmpty(month)){
                result.put("code",500);
                result.put("message","month IS NULL !!!!");
                return result;
            }
            if (StringUtils.isEmpty(projectCode)){
                //进行月份推送(必须流程已经结束的,进行推送)
                List<Map<Object, Object>> workloadDataByMonth = innovateWorkloadReportDao.getWorkloadDataByMonth(month);
                //当月已经推送的数据
                if (workloadDataByMonth.size()>0){
                    for (Map<Object, Object> reportData : workloadDataByMonth) {
                        String project_code = (String) reportData.get("PROJECT_CODE");
                        //根据月份和项目编码
                        List<InnovateWorkloadReport> workloadList = innovateWorkloadReportDao.findWorkloadByCodeAndMonth(project_code, month);
                        if (workloadList!=null){
                            //创新项目数据
                            InnovativeInfo innovativeInfo = innovateBudgetInfoService.findInfoByKey(project_code);
                            ProcessInfo projectProcss = processService.get(innovativeInfo.getProcessId());
                            String key = projectProcss.getKey();
                            String title = innovativeInfo.getProjectnamebudget();
                            String projectName = innovativeInfo.getProjectnamebudget();
                            String professionalline = innovativeInfo.getProfessionalline();
                            String profession = innovativeInfo.getProfession();
                            //年份
                            String year = month.substring(0, month.indexOf("年"));
                            //月份
                            String monthNew = month.substring(month.indexOf("年") + 1, month.indexOf("月"));

                            Map<String, Object> map = new HashMap<String, Object>();
                            map.put("key", key);
                            map.put("title", title);
                            map.put("projectName", projectName);
                            map.put("projectCode", project_code);
                            map.put("specialityLine", professionalline);
                            map.put("speciality", profession);
                            map.put("year", year);
                            map.put("month", monthNew);
                            List<Map<String, Object>> empList = new ArrayList<Map<String, Object>>();
                            for (InnovateWorkloadReport info : workloadList) {
                                Map<String, Object> emp = new HashMap<String, Object>();
                                String account = info.getStaffName();
                                Staff staff = userCenterService.getStaff(account);
                                emp.put("empName", staff.getName());
                                emp.put("empAccount", staff.getCode());
                                emp.put("region", info.getProjectLevel());
                                emp.put("inputDays", info.getWorkload());
                                emp.put("devContent", info.getProjectContent());
                                emp.put("remark", info.getRemarks());
                                empList.add(emp);
                            }
                            map.put("empList", empList);

                            String json = new Gson().toJson(map);
                            ArrayList<String> list1 = new ArrayList<String>();
                            list1.add(json);
                            HashMap<String, ArrayList<String>> hashMap = new HashMap<String, ArrayList<String>>();
                            hashMap.put("param",list1);
                            String jsonLast = new Gson().toJson(hashMap);
                            String getWay = DemandUtil.getAppUrl("getWay.url");
                            String ReveUrl = DemandUtil.getAppUrl("pushDataHr.url");
                            //String jsonParam=JSON.toJSONString(map);//参数
                            logger.info("推送财务管理系统json数据"+jsonLast);
                            String data= getPersonMessageService.httpUpdateGatewayPostRl(getWay+ReveUrl, jsonLast);

                            //String retMsgStr = responseMap.get("retMsg");
                            String decode = this.unicodeDecode(data);
                            //String s =  webServiceClientSynInnovationProjectInfoNew(json);
                            logger.info("给hr推送日志链接返回----------");
                            logger.info("返回的报文" + decode);
                            //12人力推送数据
                            WebServiceLog webServiceLog = new WebServiceLog(workloadList.get(0).getProcessId(), jsonLast, decode, 12);
                            webServiceLogService.save(webServiceLog);
                            result.put("code",200);
                            result.put("message","SUCCEED");
                        }else {
                            result.put("code",500);
                            result.put("message","NOT DATA PUSH!");
                            return result;
                        }
                    }
                }
            }else {
                //根据月份和项目编码
                List<InnovateWorkloadReport> workloadList = innovateWorkloadReportDao.findWorkloadByCodeAndMonth(projectCode, month);
                if (workloadList!=null){
                    //创新项目数据
                    InnovativeInfo innovativeInfo = innovateBudgetInfoService.findInfoByKey(projectCode);
                    ProcessInfo projectProcss = processService.get(innovativeInfo.getProcessId());
                    String key = projectProcss.getKey();
                    String title = innovativeInfo.getProjectnamebudget();
                    String projectName = innovativeInfo.getProjectnamebudget();
                    String professionalline = innovativeInfo.getProfessionalline();
                    String profession = innovativeInfo.getProfession();
                     //年份
                    String year = month.substring(0, month.indexOf("年"));
                    //月份
                    String monthNew = month.substring(month.indexOf("年") + 1, month.indexOf("月"));

                    Map<String, Object> map = new HashMap<String, Object>();
                    map.put("key", key);
                    map.put("title", title);
                    map.put("projectName", projectName);
                    map.put("projectCode", projectCode);
                    map.put("specialityLine", professionalline);
                    map.put("speciality", profession);
                    map.put("year", year);
                    map.put("month", monthNew);
                    List<Map<String, Object>> empList = new ArrayList<Map<String, Object>>();
                    for (InnovateWorkloadReport info : workloadList) {
                        Map<String, Object> emp = new HashMap<String, Object>();
                        String account = info.getStaffName();
                        Staff staff = userCenterService.getStaff(account);
                        emp.put("empName", staff.getName());
                        emp.put("empAccount", staff.getCode());
                        emp.put("region", info.getProjectLevel());
                        emp.put("inputDays", info.getWorkload());
                        emp.put("devContent", info.getProjectContent());
                        emp.put("remark", info.getRemarks());
                        empList.add(emp);
                    }
                    map.put("empList", empList);
                    String json = new Gson().toJson(map);
                    ArrayList<String> list1 = new ArrayList<String>();
                    list1.add(json);
                    HashMap<String, ArrayList<String>> hashMap = new HashMap<String, ArrayList<String>>();
                    hashMap.put("param",list1);
                    String jsonLast = new Gson().toJson(hashMap);
                    String getWay = DemandUtil.getAppUrl("getWay.url");
                    String ReveUrl = DemandUtil.getAppUrl("pushDataHr.url");
                    //String jsonParam=JSON.toJSONString(map);//参数
                    logger.info("推送财务管理系统json数据"+jsonLast);
                    String data= getPersonMessageService.httpUpdateGatewayPostRl(getWay+ReveUrl, jsonLast);

                    //String retMsgStr = responseMap.get("retMsg");
                    String decode = this.unicodeDecode(data);
                    //String s =  webServiceClientSynInnovationProjectInfoNew(json);
                    logger.info("给hr推送日志链接返回----------");
                    logger.info("返回的报文" + decode);
                    //12人力推送数据
                    WebServiceLog webServiceLog = new WebServiceLog(workloadList.get(0).getProcessId(), jsonLast, decode, 12);
                    webServiceLogService.save(webServiceLog);
                    result.put("code",200);
                    result.put("message","SUCCEED");
                }else {
                    result.put("code",500);
                    result.put("message","NOT DATA PUSH!");
                    return result;
                }
            }

        } catch (Exception e) {
            result.put("code",500);
            result.put("message","HAVE ERROR,PLEASE CONTACT ADMINISTRATOR!");
            e.printStackTrace();
        }
        return result;
    }

    public String unicodeDecode(String string) {
        Pattern pattern = Pattern.compile("(\\\\u(\\p{XDigit}{4}))");
        Matcher matcher = pattern.matcher(string);
        char ch;
        while (matcher.find()) {
            ch = (char) Integer.parseInt(matcher.group(2), 16);
            string = string.replace(matcher.group(1), ch + "");
        }
        return string;
    }

    public List<HashMap<String , Object>> getWorkloadDataByCodeAndMonth(String projectCode, String reportMonth) {
      return innovateWorkloadReportDao.getWorkloadDataByCodeAndMonth(projectCode, reportMonth);
    }

    public List<Map<Object, Object>> queryWorkLoadManCostSumByKey(String key,String reportDate) {
        return innovateWorkloadReportDao.queryWorkLoadManCostSumByKey(key, reportDate);
    }


}
