package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service;

import com.alibaba.fastjson.JSONObject;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.dao.ProcessLogDao;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.email.model.SendMailMessage;
import com.ultra.uflow.email.service.EmailMessageLogService;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovate.extend.service.InnovateConfigRoleService;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateBudgetInfodao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.dao.ProjectScheduleManagementDao;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectScheduleManage;
import com.ultra.uflow.integration.pasm.dao.OrganizationDao;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.model.Organise4Sv;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
@Service
public class ProjectScheduleManagementService extends BaseService<ProjectScheduleManage> {

    private static final Log log = LogFactory.getLog(ProjectScheduleManagementService.class);
    private static final Pattern pattern = Pattern.compile("-?[0-9]+(\\\\/[0-9]+)?");
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private final SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
    @Autowired
    private InnovateBudgetInfoService innovateBudgetInfoService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private ProcessService processService;
    @Autowired
    private ProjectScheduleManagementDao projectScheduleManagementDao;
    @Autowired
    private InnovateBudgetSearchservice innovateBudgetSearchservice;
    @Autowired
    private InnovateBudgetInfodao innovateBudgetInfodao;
    @Autowired
    private ProcessLogDao processLogDao;
    @Autowired
    private InnovateConfigRoleService innovateConfigRoleService;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private EmailMessageLogService emailMessageLogService;
    @Autowired
    private ContractMessageService contractMessageService;
    @Autowired
    private OrganizationDao organizationDao;


    @Override
    protected BaseDao<ProjectScheduleManage> getDao() {
        return projectScheduleManagementDao;
    }

    /**
     * 实施方案进度管理查询
     * @param pageNo
     * @param pageSize
     * @param params
     * @return
     */
    public Page embodimentQuery(int pageNo, int pageSize, Map<String, String> params) {
        Staff staff = null;
        try {
            staff = userCenterService.getCurrentStaff();
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        //研发单位处理
        String province = params.get("dept");
        if (StringUtils.isNotEmpty(province)) {
            List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(province);
            if (childOrgId != null) {
                province = GetWhereInValuesSql("info.RESEARCHANDDEUNIT", childOrgId, 1000);
            }
            params.put("dept", province);
        }
        //查询角色
        HashMap<String, Object> role = this.role();
        String roleCode = (String) role.get("role");
        String queryData = (String) role.get("params");
        if (StringUtils.isEmpty(roleCode)) {
            pageSize = 0;
        } else {
            params.put("roleCode", roleCode);
            if (StringUtils.isNotEmpty(queryData) && "2".equals(roleCode)){
                List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(queryData);
                if (childOrgId != null) {
                    queryData = GetWhereInValuesSqlNew("info.RESEARCHANDDEUNIT", childOrgId, 1000);
                }else {
                    queryData="(info.RESEARCHANDDEUNIT in ('"+ queryData+"') " +
                            "or (select  id_ from  innovativeProjectNew j where j.item_=t.id_ and j.budgetLeader='" + staff.getCode() + "' ) is not null)";
                }
            }
            params.put("queryData", queryData);
        }
        Page<HashMap<String, Object>> workloadReport = projectScheduleManagementDao.embodimentQuery(params, pageNo, pageSize);
        if (StringUtils.isEmpty(roleCode)) {
            workloadReport.setTotalLength(0);
        }
        List<HashMap<String, Object>> list = workloadReport.getData();
        if (list.size() > 0) {
            for (Map<String, Object> map : list) {
                String researchanddeunitData = (String) map.get("RESEARCHANDDEUNIT");
                String formtemplate_ = (String) map.get("FORMTEMPLATE_");
                String projectManagerCode = (String) map.get("PROJECTMANAGERCODE");
                String processId = map.get("PROCESS_ID") + "";
                String researchAndDeUnit = null;
                if (researchanddeunitData == null) {
                    if ("否".equals(formtemplate_)) {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit1");
                    } else {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit");
                    }
                } else {
                    //判断是否可以转换为数字类型
                    researchAndDeUnit = researchanddeunitData;
                    if (pattern.matcher(researchAndDeUnit).matches()) {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    } else {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    }
                }
                map.put("YFDW", researchAndDeUnit);
                try {
                    String currentStaffAccount = userCenterService.getCurrentStaffAccount();
                    if (!currentStaffAccount.equals(projectManagerCode)) {
                        map.put("STATUS", "0");
                    }
                } catch (NotLoginException e) {
                    e.printStackTrace();
                }
            }
        }
        return workloadReport;
    }

    /**
     * 实施方案进度管理导出
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> embodimentExcelExportData(Map<String, String> params, Integer pageNo, Integer pageSize){
        pageNo=1;
        pageSize=100000;
        return this.embodimentQuery(pageNo, pageSize, params).getData();
    }

    /**
     * 技术规范书进度管理查询
     * @param pageNo
     * @param pageSize
     * @param params
     * @return
     */
    public Page technicalSpecificationsQuery(int pageNo, int pageSize, Map<String, String> params) {
        Staff staff = null;
        try {
            staff = userCenterService.getCurrentStaff();
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        String province = params.get("dept");
        if (StringUtils.isNotEmpty(province)) {
            List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(province);
            if (childOrgId != null) {
                province = GetWhereInValuesSql("info.RESEARCHANDDEUNIT", childOrgId, 1000);
            }
            params.put("dept", province);
        }
        //查询角色
        HashMap<String, Object> role = this.role();
        String roleCode = (String) role.get("role");
        String queryData = (String) role.get("params");
        if (StringUtils.isEmpty(roleCode)) {
            pageSize = 0;
        }  else {
            params.put("roleCode", roleCode);
            if (StringUtils.isNotEmpty(queryData) && "2".equals(roleCode)){
                List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(queryData);
                if (childOrgId != null) {
                    queryData = GetWhereInValuesSqlNew("info.RESEARCHANDDEUNIT", childOrgId, 1000);
                }else {
                     queryData="(info.RESEARCHANDDEUNIT in ('"+ queryData+"') " +
                            "or (select  id_ from  innovativeProjectNew j where j.item_=t.id_ and j.budgetLeader='" + staff.getCode() + "' ) is not null)";
                }
            }
            params.put("queryData", queryData);
        }
        Page<HashMap<String, Object>> workloadReport = projectScheduleManagementDao.technicalSpecificationsQuery(params, pageNo, pageSize);
        if (StringUtils.isEmpty(roleCode)) {
            workloadReport.setTotalLength(0);
        }
        List<HashMap<String, Object>> list = workloadReport.getData();
        if (list.size() > 0) {
            for (Map<String, Object> map : list) {
                String researchanddeunitData = (String) map.get("RESEARCHANDDEUNIT");
                String formtemplate_ = (String) map.get("FORMTEMPLATE_");
                String projectManagerCode = (String) map.get("PROJECTMANAGERCODE");
                String processId = map.get("PROCESS_ID") + "";
                String researchAndDeUnit = null;
                if (researchanddeunitData == null) {
                    if ("否".equals(formtemplate_)) {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit1");
                    } else {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit");
                    }
                } else {
                    //判断是否可以转换为数字类型
                    researchAndDeUnit = researchanddeunitData;
                    if (pattern.matcher(researchAndDeUnit).matches()) {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    } else {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    }
                }
                map.put("YFDW", researchAndDeUnit);
                try {
                    String currentStaffAccount = userCenterService.getCurrentStaffAccount();
                    if (!currentStaffAccount.equals(projectManagerCode)) {
                        map.put("STATUS", "0");
                    }
                } catch (NotLoginException e) {
                    e.printStackTrace();
                }
            }
        }
        return workloadReport;
    }

    /**
     * 技术规范书进度管理导出
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> technicalSpecificationsExcelExportData(Map<String, String> params, Integer pageNo, Integer pageSize) {
        pageNo=1;
        pageSize=100000;
        return this.technicalSpecificationsQuery(pageNo, pageSize, params).getData();
    }

    /**
     * 合同签订进度管理查询
     * @param pageNo
     * @param pageSize
     * @param params
     * @return
     */
    public Page contractSigningQuery(int pageNo, int pageSize, Map<String, String> params) {
        Staff staff = null;
        try {
            staff = userCenterService.getCurrentStaff();
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        String province = params.get("dept");
        if (StringUtils.isNotEmpty(province)) {
            List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(province);
            if (childOrgId != null) {
                province = GetWhereInValuesSql("info.RESEARCHANDDEUNIT", childOrgId, 1000);
            }
            params.put("dept", province);
        }
        //查询角色
        HashMap<String, Object> role = this.role();
        String roleCode = (String) role.get("role");
        String queryData = (String) role.get("params");
        if (StringUtils.isEmpty(roleCode)) {
            pageSize = 0;
        }  else {
            params.put("roleCode", roleCode);
            if (StringUtils.isNotEmpty(queryData) && "2".equals(roleCode)){
                List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(queryData);
                if (childOrgId != null) {
                    queryData = GetWhereInValuesSqlNew("info.RESEARCHANDDEUNIT", childOrgId, 1000);
                }else {
                     queryData="(info.RESEARCHANDDEUNIT in ('"+ queryData+"') " +
                            "or (select  id_ from  innovativeProjectNew j where j.item_=t.id_ and j.budgetLeader='" + staff.getCode() + "' ) is not null)";
                }
            }
            params.put("queryData", queryData);
        }
        Page<HashMap<String, Object>> workloadReport = projectScheduleManagementDao.contractSigningQuery(params, pageNo, pageSize);
        if (StringUtils.isEmpty(roleCode)) {
            workloadReport.setTotalLength(0);
        }
        List<HashMap<String, Object>> list = workloadReport.getData();
        if (list.size() > 0) {
            for (Map<String, Object> map : list) {
                String researchanddeunitData = (String) map.get("RESEARCHANDDEUNIT");
                String formtemplate_ = (String) map.get("FORMTEMPLATE_");
                String projectManagerCode = (String) map.get("PROJECTMANAGERCODE");
                String processId = map.get("PROCESS_ID") + "";
                String researchAndDeUnit = null;
                if (researchanddeunitData == null) {
                    if ("否".equals(formtemplate_)) {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit1");
                    } else {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit");
                    }
                } else {
                    //判断是否可以转换为数字类型
                    researchAndDeUnit = researchanddeunitData;
                    if (pattern.matcher(researchAndDeUnit).matches()) {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    } else {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    }
                }
                map.put("YFDW", researchAndDeUnit);
                try {
                    String currentStaffAccount = userCenterService.getCurrentStaffAccount();
                    if (!currentStaffAccount.equals(projectManagerCode)) {
                        map.put("STATUS", "0");
                    }
                } catch (NotLoginException e) {
                    e.printStackTrace();
                }
            }
        }
        return workloadReport;
    }

    /**
     * 合同签订进度管理导出
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> contractSigningExcelExportData(Map<String, String> params, Integer pageNo, Integer pageSize) {
        pageNo=1;
        pageSize=100000;
        return this.contractSigningQuery(pageNo, pageSize, params).getData();
    }

    /**
     * 方案设计进度管理查询
     * @param pageNo
     * @param pageSize
     * @param params
     * @return
     */
    public Page schemeDesignQuery(int pageNo, int pageSize, Map<String, String> params) {
        Staff staff = null;
        try {
            staff = userCenterService.getCurrentStaff();
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        String province = params.get("dept");
        if (StringUtils.isNotEmpty(province)) {
            List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(province);
            if (childOrgId != null) {
                province = GetWhereInValuesSql("info.RESEARCHANDDEUNIT", childOrgId, 1000);
            }
            params.put("dept", province);
        }
        //查询角色
        HashMap<String, Object> role = this.role();
        String roleCode = (String) role.get("role");
        String queryData = (String) role.get("params");
        if (StringUtils.isEmpty(roleCode)) {
            pageSize = 0;
        }  else {
            params.put("roleCode", roleCode);
            if (StringUtils.isNotEmpty(queryData) && "2".equals(roleCode)){
                List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(queryData);
                if (childOrgId != null) {
                    queryData = GetWhereInValuesSqlNew("info.RESEARCHANDDEUNIT", childOrgId, 1000);
                }else {
                     queryData="(info.RESEARCHANDDEUNIT in ('"+ queryData+"') " +
                            "or (select  id_ from  innovativeProjectNew j where j.item_=t.id_ and j.budgetLeader='" + staff.getCode() + "' ) is not null)";
                }
            }
            params.put("queryData", queryData);
        }
        Page<HashMap<String, Object>> workloadReport = projectScheduleManagementDao.schemeDesignQuery(params, pageNo, pageSize);
        if (StringUtils.isEmpty(roleCode)) {
            workloadReport.setTotalLength(0);
        }
        List<HashMap<String, Object>> list = workloadReport.getData();
        if (list.size() > 0) {
            for (Map<String, Object> map : list) {
                String researchanddeunitData = (String) map.get("RESEARCHANDDEUNIT");
                String formtemplate_ = (String) map.get("FORMTEMPLATE_");
                String projectManagerCode = (String) map.get("PROJECTMANAGERCODE");
                String processId = map.get("PROCESS_ID") + "";
                String researchAndDeUnit = null;
                if (researchanddeunitData == null) {
                    if ("否".equals(formtemplate_)) {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit1");
                    } else {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit");
                    }
                } else {
                    //判断是否可以转换为数字类型
                    researchAndDeUnit = researchanddeunitData;
                    if (pattern.matcher(researchAndDeUnit).matches()) {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    } else {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    }
                }
                map.put("YFDW", researchAndDeUnit);
                try {
                    String currentStaffAccount = userCenterService.getCurrentStaffAccount();
                    if (!currentStaffAccount.equals(projectManagerCode)) {
                        map.put("STATUS", "0");
                    }
                } catch (NotLoginException e) {
                    e.printStackTrace();
                }
            }
        }
        return workloadReport;
    }

    /**
     * 方案设计进度管理导出
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> schemeDesignExcelExportData(Map<String, String> params, Integer pageNo, Integer pageSize) {
        pageNo=1;
        pageSize=100000;
        return this.schemeDesignQuery(pageNo, pageSize, params).getData();
    }

    /**
     * 研究开发进度管理查询
     * @param pageNo
     * @param pageSize
     * @param params
     * @return
     */
    public Page researchDevelopmentQuery(int pageNo, int pageSize, Map<String, String> params) {
        Staff staff = null;
        try {
            staff = userCenterService.getCurrentStaff();
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        String province = params.get("dept");
        if (StringUtils.isNotEmpty(province)) {
            List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(province);
            if (childOrgId != null) {
                province = GetWhereInValuesSql("info.RESEARCHANDDEUNIT", childOrgId, 1000);
            }
            params.put("dept", province);
        }
        //查询角色
        HashMap<String, Object> role = this.role();
        String roleCode = (String) role.get("role");
        String queryData = (String) role.get("params");
        if (StringUtils.isEmpty(roleCode)) {
            pageSize = 0;
        }  else {
            params.put("roleCode", roleCode);
            if (StringUtils.isNotEmpty(queryData) && "2".equals(roleCode)){
                List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(queryData);
                if (childOrgId != null) {
                    queryData = GetWhereInValuesSqlNew("info.RESEARCHANDDEUNIT", childOrgId, 1000);
                }else {
                     queryData="(info.RESEARCHANDDEUNIT in ('"+ queryData+"') " +
                            "or (select  id_ from  innovativeProjectNew j where j.item_=t.id_ and j.budgetLeader='" + staff.getCode() + "' ) is not null)";
                }
            }
            params.put("queryData", queryData);
        }
        Page<HashMap<String, Object>> workloadReport = projectScheduleManagementDao.researchDevelopmentQuery(params, pageNo, pageSize);
        if (StringUtils.isEmpty(roleCode)) {
            workloadReport.setTotalLength(0);
        }
        List<HashMap<String, Object>> list = workloadReport.getData();
        if (list.size() > 0) {
            for (Map<String, Object> map : list) {
                String researchanddeunitData = (String) map.get("RESEARCHANDDEUNIT");
                String formtemplate_ = (String) map.get("FORMTEMPLATE_");
                String projectManagerCode = (String) map.get("PROJECTMANAGERCODE");
                String processId = map.get("PROCESS_ID") + "";
                String researchAndDeUnit = null;
                if (researchanddeunitData == null) {
                    if ("否".equals(formtemplate_)) {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit1");
                    } else {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit");
                    }
                } else {
                    //判断是否可以转换为数字类型
                    researchAndDeUnit = researchanddeunitData;
                    if (pattern.matcher(researchAndDeUnit).matches()) {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    } else {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    }
                }
                map.put("YFDW", researchAndDeUnit);
                try {
                    String currentStaffAccount = userCenterService.getCurrentStaffAccount();
                    if (!currentStaffAccount.equals(projectManagerCode)) {
                        map.put("STATUS", "0");
                    }
                } catch (NotLoginException e) {
                    e.printStackTrace();
                }
            }
        }
        return workloadReport;
    }

    /**
     * 研究开发进度管理导出
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> researchDevelopmentExcelExportData(Map<String, String> params, Integer pageNo, Integer pageSize) {
        pageNo=1;
        pageSize=100000;
        return this.researchDevelopmentQuery(pageNo, pageSize, params).getData();
    }

    /**
     * 验证测试查询
     * @param pageNo
     * @param pageSize
     * @param params
     * @return
     */
    public Page verificationTestingQuery(int pageNo, int pageSize, Map<String, String> params) {
        Staff staff = null;
        try {
            staff = userCenterService.getCurrentStaff();
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        String province = params.get("dept");
        if (StringUtils.isNotEmpty(province)) {
            List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(province);
            if (childOrgId != null) {
                province = GetWhereInValuesSql("info.RESEARCHANDDEUNIT", childOrgId, 1000);
            }
            params.put("dept", province);
        }
        //查询角色
        HashMap<String, Object> role = this.role();
        String roleCode = (String) role.get("role");
        String queryData = (String) role.get("params");
        if (StringUtils.isEmpty(roleCode)) {
            pageSize = 0;
        }  else {
            params.put("roleCode", roleCode);
            if (StringUtils.isNotEmpty(queryData) && "2".equals(roleCode)){
                List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(queryData);
                if (childOrgId != null) {
                    queryData = GetWhereInValuesSqlNew("info.RESEARCHANDDEUNIT", childOrgId, 1000);
                }else {
                     queryData="(info.RESEARCHANDDEUNIT in ('"+ queryData+"') " +
                            "or (select  id_ from  innovativeProjectNew j where j.item_=t.id_ and j.budgetLeader='" + staff.getCode() + "' ) is not null)";
                }
            }
            params.put("queryData", queryData);
        }
        Page<HashMap<String, Object>> workloadReport = projectScheduleManagementDao.verificationTestingQuery(params, pageNo, pageSize);
        if (StringUtils.isEmpty(roleCode)) {
            workloadReport.setTotalLength(0);
        }
        List<HashMap<String, Object>> list = workloadReport.getData();
        if (list.size() > 0) {
            for (Map<String, Object> map : list) {
                String researchanddeunitData = (String) map.get("RESEARCHANDDEUNIT");
                String formtemplate_ = (String) map.get("FORMTEMPLATE_");
                String projectManagerCode = (String) map.get("PROJECTMANAGERCODE");
                String processId = map.get("PROCESS_ID") + "";
                String researchAndDeUnit = null;
                if (researchanddeunitData == null) {
                    if ("否".equals(formtemplate_)) {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit1");
                    } else {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit");
                    }
                } else {
                    //判断是否可以转换为数字类型
                    researchAndDeUnit = researchanddeunitData;
                    if (pattern.matcher(researchAndDeUnit).matches()) {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    } else {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    }
                }
                map.put("YFDW", researchAndDeUnit);
                try {
                    String currentStaffAccount = userCenterService.getCurrentStaffAccount();
                    if (!currentStaffAccount.equals(projectManagerCode)) {
                        map.put("STATUS", "0");
                    }
                } catch (NotLoginException e) {
                    e.printStackTrace();
                }
            }
        }
        return workloadReport;
    }

    /**
     * 验证测试导出
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> verificationTestingExcelExportData(Map<String, String> params, Integer pageNo, Integer pageSize) {
        pageNo=1;
        pageSize=100000;
        return this.verificationTestingQuery(pageNo, pageSize, params).getData();
    }

    /**
     * 项目结项查询
     * @param pageNo
     * @param pageSize
     * @param params
     * @return
     */
    public Page projectCompletionQuery(int pageNo, int pageSize, Map<String, String> params) {
        Staff staff = null;
        try {
            staff = userCenterService.getCurrentStaff();
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        String province = params.get("dept");
        if (StringUtils.isNotEmpty(province)) {
            List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(province);
            if (childOrgId != null) {
                province = GetWhereInValuesSql("info.RESEARCHANDDEUNIT", childOrgId, 1000);
            }
            params.put("dept", province);
        }
        //查询角色
        HashMap<String, Object> role = this.role();
        String roleCode = (String) role.get("role");
        String queryData = (String) role.get("params");
        if (StringUtils.isEmpty(roleCode)) {
            pageSize = 0;
        }  else {
            params.put("roleCode", roleCode);
            if (StringUtils.isNotEmpty(queryData) && "2".equals(roleCode)){
                List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(queryData);
                if (childOrgId != null) {
                    queryData = GetWhereInValuesSqlNew("info.RESEARCHANDDEUNIT", childOrgId, 1000);
                }else {
                     queryData="(info.RESEARCHANDDEUNIT in ('"+ queryData+"') " +
                            "or (select  id_ from  innovativeProjectNew j where j.item_=t.id_ and j.budgetLeader='" + staff.getCode() + "' ) is not null)";
                }
            }
            params.put("queryData", queryData);
        }
        Page<HashMap<String, Object>> workloadReport = projectScheduleManagementDao.projectCompletionQuery(params, pageNo, pageSize);
        if (StringUtils.isEmpty(roleCode)) {
            workloadReport.setTotalLength(0);
        }
        List<HashMap<String, Object>> list = workloadReport.getData();
        if (list.size() > 0) {
            for (Map<String, Object> map : list) {
                String researchanddeunitData = (String) map.get("RESEARCHANDDEUNIT");
                String formtemplate_ = (String) map.get("FORMTEMPLATE_");
                String projectManagerCode = (String) map.get("PROJECTMANAGERCODE");
                String processId = map.get("PROCESS_ID") + "";
                String researchAndDeUnit = null;
                if (researchanddeunitData == null) {
                    if ("否".equals(formtemplate_)) {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit1");
                    } else {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit");
                    }
                } else {
                    //判断是否可以转换为数字类型
                    researchAndDeUnit = researchanddeunitData;
                    if (pattern.matcher(researchAndDeUnit).matches()) {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    } else {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    }
                }
                map.put("YFDW", researchAndDeUnit);
                try {
                    String currentStaffAccount = userCenterService.getCurrentStaffAccount();
                    if (!currentStaffAccount.equals(projectManagerCode)) {
                        map.put("STATUS", "0");
                    }
                } catch (NotLoginException e) {
                    e.printStackTrace();
                }
            }
        }
        return workloadReport;
    }

    /**
     * 项目结项导出
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> projectCompletionExcelExportData(Map<String, String> params, Integer pageNo, Integer pageSize) {
        pageNo=1;
        pageSize=100000;
        return this.projectCompletionQuery(pageNo, pageSize, params).getData();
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

    String GetWhereInValuesSqlNew(String column, List<String> values, int num) {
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
        sql += ") or (select  id_ from  innovativeProjectNew j where j.item_=t.id_ and j.budgetLeader='" + staff.getCode() + "' ) is not null)";
        return sql;
    }

    /**
     * 查询角色
     *
     * @return
     */
    public HashMap<String, Object> role() {
        HashMap<String, Object> role = new HashMap<String, Object>();
        //判断当前人角色
        Staff staff = null;
        try {
            staff = userCenterService.getCurrentStaff();
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        InnovateConfigRole icr = this.getInnovateConfigRoleByFlow("总部", "总部", "科技创新部主管", "项目进度管理权限");
        List<InnovateConfigRole> innovateConfigRoleCompany = innovateConfigRoleService.getRole4("研发单位接口人", "项目进度管理权限");
        List<InnovateConfigRole> approvalPerson = innovateConfigRoleService.getApprovalPerson("项目经理");

        if (icr != null){
            String roleAccount = icr.getAccount();
            String[] accout = roleAccount.split(",");
            for (int i = 0; i < accout.length; i++) {
                if (staff.getCode().equals(accout[i])) {
                    //科技创新部主管角色,查询全国
                    role.put("role", "1");
                    role.put("params", "");
                    return role;
                }
            }
        }
        if (innovateConfigRoleCompany.size() > 0) {
            for (InnovateConfigRole innovateConfigRole : innovateConfigRoleCompany) {
                String roleAccount = innovateConfigRole.getAccount();
                String[] accout = roleAccount.split(",");
                for (int i = 0; i < accout.length; i++) {
                    if (staff.getCode().equals(accout[i])) {
                        //研发接口负责人,查询全国
                        role.put("role", "2");
                        role.put("params", innovateConfigRole.getDept());
                        return role;
                    }
                }
            }
        }
        if (approvalPerson.size()>0) {
            for (InnovateConfigRole person : approvalPerson) {
                String roleAccount = person.getAccount();
                String[] accout = roleAccount.split(",");
                for (int i = 0; i < accout.length; i++) {
                    if (staff.getCode().equals(accout[i])) {
                        //负责人角色
                        role.put("role", "3");
                        role.put("params", staff.getCode());
                        return role;
                    }
                }
            }

        } else {
            role.put("role", "");
            role.put("province", "");
            return role;
        }
        return role;
    }

    /**
     * 催办
     * @param flowName
     * @param processIds
     * @param yfdw
     * @return
     */
    public JSONObject creatProject(String flowName,String processIds,String yfdw){
        JSONObject result = new JSONObject();
        log.info("flowType=" + flowName + "processIds=" + processIds);
        String[] split = processIds.split(",");
        String[] yfdwSplit = yfdw.split(",");
        Long newProcessId = null;
        ProcessInfo pi = null;
        //信息拼接
        StringBuffer messageError = new StringBuffer();
        result.put("message", "");
        try {
            for (int i = 0; i < split.length; i++) {
                String processId = split[i];
                String researchUnit = yfdwSplit[i];
                InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(Long.valueOf(processId));//当前单子
                String projectNameBudget = innovativeInfo.getProjectnamebudget();//项目名称
                String innovativeProjectkey = innovativeInfo.getKey();//创新项目编号
                String budgetcoding = innovativeInfo.getBudgetcoding();//预算编码
                String researchanddeunit = innovativeInfo.getResearchanddeunit();//研发单位
                String insertreserve = innovativeInfo.getInsertreserve();//新增结转
                Object projectApprovalDate = formDataService.getProcessFieldValue(Long.valueOf(processId), "projectApprovalDate");//立项批复日期
                Long cooperationNumber = innovativeInfo.getCooperationNumber();//拟合作伙伴数量
                String budgetLeader = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "budgetLeader");//项目经理
                Map<String, Object> formData = new HashMap<String, Object>();
                formData.put("projectName", projectNameBudget);
                formData.put("budgetCoding", budgetcoding);
                formData.put("researchAndDeUnit", researchanddeunit);
                formData.put("insertReserve", insertreserve);
                formData.put("projectApprovalDate", sdf.format(projectApprovalDate));
                    if (StringUtils.isBlank(projectNameBudget)) {
                        formData.put("projectName", "");
                    } else {
                        formData.put("projectName", projectNameBudget);
                    }

                    if (StringUtils.isBlank(budgetcoding)) {
                        formData.put("budgetCoding", "");
                    } else {
                        formData.put("budgetCoding", budgetcoding);
                    }

                    if (StringUtils.isBlank(researchUnit)) {
                        formData.put("researchAndDeUnit", "");
                    } else {
                        formData.put("researchAndDeUnit", researchUnit);
                    }

                    if (StringUtils.isBlank(insertreserve)) {
                        formData.put("insertReserve", "");
                    } else {
                        formData.put("insertReserve", insertreserve);
                    }

                    if (projectApprovalDate == null) {
                        formData.put("projectApprovalDate", "");
                    } else {
                        formData.put("projectApprovalDate", sdf.format(projectApprovalDate));
                    }

                    if (cooperationNumber == null) {
                        formData.put("cooperationNumber", "");
                    } else {
                        formData.put("cooperationNumber", cooperationNumber.toString());
                    }
                    formData.put("processingPersonnel", budgetLeader);
                    formData.put("innovativeProjectkey", innovativeProjectkey);
                     String returnKey ="";
                    if ("实施方案进度填报任务流程".equals(flowName)) {
                        HashMap<String, Object> process = projectScheduleManagementDao.findByProcessIdAndProcess(Long.valueOf(processId), flowName);
                        if (process!=null){
                            String isItCompleted = (String) process.get("IS_IT_COMPLETED");
                            if ("否".equals(isItCompleted)){
                                returnKey = maxProjectScheduleManage(innovativeProjectkey, flowName, processId);
                            }else {
                               continue;
                            }
                        }else {
                            returnKey = maxProjectScheduleManage(innovativeProjectkey, flowName, processId);
                        }
                        returnKey = "SS-" + returnKey;
                        formData.put("implementKey", returnKey);
                        formData.put("&title", projectNameBudget + "-实施方案进度填报任务");
                        formData.put("FlagNewOld", "是");
                        Object implementPlanDate = formDataService.getProcessFieldValue(Long.valueOf(processId), "implementPlanDate");//实施方案确定计划完成日期
                        formData.put("implementPlanDate", sdf.format(implementPlanDate));
                        newProcessId = processService.create(flowName, -1L, formData);
                        //生成新的流程时，需要保存数据入业务表
                        insertProjectScheduleManage(newProcessId, flowName, returnKey, processId, budgetLeader);
                        pi = processService.get(newProcessId);
                        //修改流程编号
                        pi.setTitle(projectNameBudget + "-实施方案进度填报任务");
                        pi.setKey(returnKey);
                        processService.update(pi);
                        //修改流转日志
                        List<ProcessLog> logs = processLogDao.findProcessesLogs(newProcessId);
                        if (logs != null && logs.size() > 0) {
                            ProcessLog processLog = logs.get(0);
                            String test = "发起了创新项目实施方案进度填报任务，创新项目实施方案进度填报任务编号：" + returnKey;
                            processLog.setOptMsg(test);
                            processLogDao.update(processLog);
                        }
                    } else if ("技术规范书进度填报任务流程".equals(flowName)) {
                        HashMap<String, Object> hashMap = this.checkLast(flowName, Long.valueOf(processId));
                        Boolean flag = (Boolean) hashMap.get("flag");
                        String message = (String) hashMap.get("message");
                        if (!flag){
                            messageError.append(innovativeInfo.getKey()+",");
                            result.put("flow","实施方案进度填报任务");
                            continue;
                        }
                        HashMap<String, Object> process = projectScheduleManagementDao.findByProcessIdAndProcess(Long.valueOf(processId), flowName);
                        if (process!=null){
                            String isItCompleted = (String) process.get("IS_IT_COMPLETED");
                            if ("否".equals(isItCompleted)){
                                returnKey = maxProjectScheduleManage(innovativeProjectkey, flowName, processId);
                            }else {
                               continue;
                            }
                        }else {
                            returnKey = maxProjectScheduleManage(innovativeProjectkey, flowName, processId);
                        }
                        returnKey = "GF-" + returnKey;
                        formData.put("implementKey", returnKey);
                        formData.put("&title", projectNameBudget + "-技术规范书进度填报任务");
                        newProcessId = processService.create(flowName, -1L, formData);
                        //生成新的流程时，需要保存数据入业务表
                        insertProjectScheduleManage(newProcessId, flowName, returnKey, processId, budgetLeader);
                        pi = processService.get(newProcessId);
                        //修改流程编号
                        pi.setTitle(projectNameBudget + "-技术规范书进度填报任务");
                        pi.setKey(returnKey);
                        processService.update(pi);
                        //修改流转日志
                        List<ProcessLog> logs = processLogDao.findProcessesLogs(newProcessId);
                        if (logs != null && logs.size() > 0) {
                            ProcessLog processLog = logs.get(0);
                            String test = "发起了创新项目技术规范书进度填报任务，创新项目技术规范书进度填报任务编号：" + returnKey;
                            processLog.setOptMsg(test);
                            processLogDao.update(processLog);
                        }
                    } else if ("合同签订进度填报任务流程".equals(flowName)) {
                        HashMap<String, Object> hashMap = this.checkLast(flowName, Long.valueOf(processId));
                        Boolean flag = (Boolean) hashMap.get("flag");
                        String message = (String) hashMap.get("message");
                        if (!flag){
                            messageError.append(innovativeInfo.getKey()+",");
                            result.put("flow","技术规范书进度填报任务");
                            continue;
                        }
                        HashMap<String, Object> process = projectScheduleManagementDao.findByProcessIdAndProcess(Long.valueOf(processId), flowName);
                        if (process!=null){
                            String isItCompleted = (String) process.get("IS_IT_COMPLETED");
                            if ("否".equals(isItCompleted)){
                                returnKey = maxProjectScheduleManage(innovativeProjectkey, flowName, processId);
                            }else {
                               continue;
                            }
                        }else {
                            returnKey = maxProjectScheduleManage(innovativeProjectkey, flowName, processId);
                        }
                        returnKey = "HT-" + returnKey;
                        formData.put("implementKey", returnKey);
                        formData.put("FlagNewOld", "是");
                        formData.put("&title", projectNameBudget + "-合同签订进度填报任务");
                        Object cooperationSignDate = formDataService.getProcessFieldValue(Long.valueOf(processId), "cooperationSignDate");//合作伙伴合同签订计划完成日期
                        formData.put("contractPlanDate", sdf.format(cooperationSignDate));
                        newProcessId = processService.create(flowName, -1L, formData);
                        //生成新的流程时，需要保存数据入业务表
                        insertProjectScheduleManage(newProcessId, flowName, returnKey, processId, budgetLeader);
                        pi = processService.get(newProcessId);
                        //修改流程编号
                        pi.setTitle(projectNameBudget + "-合同签订进度填报任务");
                        pi.setKey(returnKey);
                        processService.update(pi);
                        //修改流转日志
                        List<ProcessLog> logs = processLogDao.findProcessesLogs(newProcessId);
                        if (logs != null && logs.size() > 0) {
                            ProcessLog processLog = logs.get(0);
                            String test = "发起了创新项目合同签订进度填报任务，合同签订进度填报任务编号：" + returnKey;
                            processLog.setOptMsg(test);
                            processLogDao.update(processLog);
                        }
                    } else if ("方案设计进度填报任务流程".equals(flowName)) {
                        HashMap<String, Object> hashMap = this.checkLast(flowName, Long.valueOf(processId));
                        Boolean flag = (Boolean) hashMap.get("flag");
                        String message = (String) hashMap.get("message");
                        if (!flag){
                            messageError.append(innovativeInfo.getKey()+",");
                            result.put("flow","合同签订进度填报任务");
                            continue;
                        }
                        HashMap<String, Object> process = projectScheduleManagementDao.findByProcessIdAndProcess(Long.valueOf(processId), flowName);
                        if (process!=null){
                            String isItCompleted = (String) process.get("IS_IT_COMPLETED");
                            if ("否".equals(isItCompleted)){
                                returnKey = maxProjectScheduleManage(innovativeProjectkey, flowName, processId);
                            }else {
                               continue;
                            }
                        }else {
                            returnKey = maxProjectScheduleManage(innovativeProjectkey, flowName, processId);
                        }
                        returnKey = "FA-" + returnKey;
                        formData.put("implementKey", returnKey);
                        formData.put("&title", projectNameBudget + "-方案设计进度填报任务");
                        Object planDesignDate = formDataService.getProcessFieldValue(Long.valueOf(processId), "planDesignDate");//方案设计计划完成日期
                        formData.put("projectPlanDate", sdf.format(planDesignDate));
                        newProcessId = processService.create(flowName, -1L, formData);
                        //生成新的流程时，需要保存数据入业务表
                        insertProjectScheduleManage(newProcessId, flowName, returnKey, processId, budgetLeader);
                        pi = processService.get(newProcessId);
                        //修改流程编号
                        pi.setTitle(projectNameBudget + "-方案设计进度填报任务");
                        pi.setKey(returnKey);
                        processService.update(pi);
                        //修改流转日志
                        List<ProcessLog> logs = processLogDao.findProcessesLogs(newProcessId);
                        if (logs != null && logs.size() > 0) {
                            ProcessLog processLog = logs.get(0);
                            String test = "发起了创新项目方案设计进度填报任务，方案设计进度填报任务编号：" + returnKey;
                            processLog.setOptMsg(test);
                            processLogDao.update(processLog);
                        }
                    } else if ("研究开发进度填报任务流程".equals(flowName)) {
                        HashMap<String, Object> hashMap = this.checkLast(flowName, Long.valueOf(processId));
                        Boolean flag = (Boolean) hashMap.get("flag");
                        String message = (String) hashMap.get("message");
                        if (!flag){
                            messageError.append(innovativeInfo.getKey()+",");
                            result.put("flow","方案设计进度填报任务");
                            continue;
                        }
                        HashMap<String, Object> process = projectScheduleManagementDao.findByProcessIdAndProcess(Long.valueOf(processId), flowName);
                        if (process!=null){
                            String isItCompleted = (String) process.get("IS_IT_COMPLETED");
                            if ("否".equals(isItCompleted)){
                                returnKey = maxProjectScheduleManage(innovativeProjectkey, flowName, processId);
                            }else {
                               continue;
                            }
                        }else {
                            returnKey = maxProjectScheduleManage(innovativeProjectkey, flowName, processId);
                        }
                        returnKey = "KF-" + returnKey;
                        formData.put("implementKey", returnKey);
                        formData.put("&title", projectNameBudget + "-研究开发进度填报任务");
                        Object studyDevelopDate = formDataService.getProcessFieldValue(Long.valueOf(processId), "studyDevelopDate");//研究开发计划完成日期
                        formData.put("projectPlanDate", sdf.format(studyDevelopDate));
                        newProcessId = processService.create(flowName, -1L, formData);
                        //生成新的流程时，需要保存数据入业务表
                        insertProjectScheduleManage(newProcessId, flowName, returnKey, processId, budgetLeader);
                        pi = processService.get(newProcessId);
                        //修改流程编号
                        pi.setTitle(projectNameBudget + "-研究开发进度填报任务");
                        pi.setKey(returnKey);
                        processService.update(pi);
                        //修改流转日志
                        List<ProcessLog> logs = processLogDao.findProcessesLogs(newProcessId);
                        if (logs != null && logs.size() > 0) {
                            ProcessLog processLog = logs.get(0);
                            String test = "发起了创新项目研究开发进度填报任务，研究开发进度填报任务编号：" + returnKey;
                            processLog.setOptMsg(test);
                            processLogDao.update(processLog);
                        }
                    } else if ("验证测试进度填报任务流程".equals(flowName)) {
                        HashMap<String, Object> hashMap = this.checkLast(flowName, Long.valueOf(processId));
                        Boolean flag = (Boolean) hashMap.get("flag");
                        String message = (String) hashMap.get("message");
                        if (!flag){
                            messageError.append(innovativeInfo.getKey()+",");
                            result.put("flow","研究开发进度填报任务");
                            continue;
                        }
                        HashMap<String, Object> process = projectScheduleManagementDao.findByProcessIdAndProcess(Long.valueOf(processId), flowName);
                        if (process!=null){
                            String isItCompleted = (String) process.get("IS_IT_COMPLETED");
                            if ("否".equals(isItCompleted)){
                                returnKey = maxProjectScheduleManage(innovativeProjectkey, flowName, processId);
                            }else {
                               continue;
                            }
                        }else {
                            returnKey = maxProjectScheduleManage(innovativeProjectkey, flowName, processId);
                        }
                        returnKey = "CS-" + returnKey;
                        formData.put("implementKey", returnKey);
                        formData.put("&title", projectNameBudget + "-验证测试进度填报任务");
                        Object verificationTestDate = formDataService.getProcessFieldValue(Long.valueOf(processId), "verificationTestDate");//验证测试计划完成日期
                        formData.put("projectPlanDate", sdf.format(verificationTestDate));
                        newProcessId = processService.create(flowName, -1L, formData);
                        //生成新的流程时，需要保存数据入业务表
                        insertProjectScheduleManage(newProcessId, flowName, returnKey, processId, budgetLeader);
                        pi = processService.get(newProcessId);
                        //修改流程编号
                        pi.setTitle(projectNameBudget + "-验证测试进度填报任务");
                        pi.setKey(returnKey);
                        processService.update(pi);
                        //修改流转日志
                        List<ProcessLog> logs = processLogDao.findProcessesLogs(newProcessId);
                        if (logs != null && logs.size() > 0) {
                            ProcessLog processLog = logs.get(0);
                            String test = "发起了创新项目验证测试进度填报任务，验证测试进度填报任务编号：" + returnKey;
                            processLog.setOptMsg(test);
                            processLogDao.update(processLog);
                        }
                    } else if ("项目结项进度填报任务流程".equals(flowName)) {
                        HashMap<String, Object> hashMap = this.checkLast(flowName, Long.valueOf(processId));
                        Boolean flag = (Boolean) hashMap.get("flag");
                        String message = (String) hashMap.get("message");
                        if (!flag){
                            messageError.append(innovativeInfo.getKey()+",");
                            result.put("flow","验证测试进度填报任务");
                            continue;
                        }
                        HashMap<String, Object> process = projectScheduleManagementDao.findByProcessIdAndProcess(Long.valueOf(processId), flowName);
                        if (process!=null){
                            String isItCompleted = (String) process.get("IS_IT_COMPLETED");
                            if ("否".equals(isItCompleted)){
                                returnKey = maxProjectScheduleManage(innovativeProjectkey, flowName, processId);
                            }else {
                               continue;
                            }
                        }else {
                            returnKey = maxProjectScheduleManage(innovativeProjectkey, flowName, processId);
                        }
                        returnKey = "JX-" + returnKey;
                        formData.put("implementKey", returnKey);
                        formData.put("&title", projectNameBudget + "-项目结项进度填报任务");
                        formData.put("FlagNewOld", "是");
                        Object projectEndDate = formDataService.getProcessFieldValue(Long.valueOf(processId), "projectEndDate");//项目结项计划完成日期
                        formData.put("projectPlanDate", sdf.format(projectEndDate));
                        newProcessId = processService.create(flowName, -1L, formData);
                        //生成新的流程时，需要保存数据入业务表
                        insertProjectScheduleManage(newProcessId, flowName, returnKey, processId, budgetLeader);
                        pi = processService.get(newProcessId);
                        //修改流程编号
                        pi.setTitle(projectNameBudget + "-项目结项进度填报任务");
                        pi.setKey(returnKey);
                        processService.update(pi);
                        //修改流转日志
                        List<ProcessLog> logs = processLogDao.findProcessesLogs(newProcessId);
                        if (logs != null && logs.size() > 0) {
                            ProcessLog processLog = logs.get(0);
                            String test = "发起了创新项目项目结项进度填报任务，项目结项进度填报任务编号：" + returnKey;
                            processLog.setOptMsg(test);
                            processLogDao.update(processLog);
                        }
                    } else {
                        result.put("finalResult", "fail");
                        log.info("流程发起失败+++++++++++++++++++++++++++++++++++++");
                        return result;
                    }

            }
            result.put("finalResult", "success");
            if (messageError.toString().length()>0){
                result.put("message", messageError.toString());
            }
            } catch(Exception e){
                result.put("finalResult", "fail");
                e.printStackTrace();
            }

        return result;
    }

    /**
     * 批量催办
     * @param flowName
     * @return
     */
    public JSONObject creatProjectBatch(String flowName,String processIds){
        //查询到所有立项的创新项目,是否完成为填写为否的
        String[] processIdsList = processIds.split(",");

        JSONObject result = new JSONObject();
        log.info("flowType=" + flowName);
        result.put("message", "");
            try {
                for (String processId : processIdsList){
                    //项目负责人账号
                    String budgetLeader = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "budgetLeader");
                    InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(Long.valueOf(processId));//当前单子
                    if (StringUtils.isEmpty(budgetLeader)){
                        budgetLeader=innovativeInfo.getCreator();
                    }
                    String projectNameBudget = innovativeInfo.getProjectnamebudget();//项目名称
                    HashMap<String, Object> process = projectScheduleManagementDao.findByProcessIdAndProcess(Long.valueOf(processId), flowName);
                    Object isItCompleted="";
                    if (process==null){
                        isItCompleted="否";
                    }else {
                         isItCompleted =  process.get("IS_IT_COMPLETED");
                    }
                    logger.info("进入+++++++++"+isItCompleted);
                        if ("否".equals(isItCompleted) || "".equals(isItCompleted) || isItCompleted==null){
                            logger.info("进入1+++++++++"+isItCompleted);
                            if (StringUtils.isNotEmpty(flowName)){
                                Staff staff = userCenterService.getStaff(budgetLeader);
                                StringBuffer message=new StringBuffer();
                                message.append("您好，创新项目：");
                                String title = "创新管理项目进度提交催办提醒";
                                message.append(projectNameBudget+"，");
                                message.append(flowName);
                                message.append("待处理，请登录创新管理平台-创新项目-项目进度管理对应模块进行任务填报");
                                logger.info("进入2+++++++++"+staff.getCode());
                                if (staff != null) {
                                    logger.info("进入3+++++++++"+isItCompleted);
                                    SendMailMessage sendMailMessage = new SendMailMessage();
                                    sendMailMessage.setReToEmail(staff.getEmail());
                                    sendMailMessage.setSubject(title);
                                    sendMailMessage.setText(message.toString());
                                    sendMailMessage.setIsSSL(1);
                                    sendMailMessage.setProcessId(Long.valueOf(processId));
                                    String email1 = staff.getEmail();
                                    if (email1 != null) {
                                        logger.info("进入4+++++++++"+isItCompleted);
                                        emailMessageLogService.sendEmail(sendMailMessage, null);
                                    }
                                }
                            }else {
                                result.put("finalResult", "fail");
                                result.put("message", "操作失败,请联系管理员");
                                log.info("操作失败,请联系管理员+++++++++++++++++++++++++++++++++++++");
                                return result;
                            }
                        }
                }
                result.put("finalResult", "success");
                result.put("message", "操作成功");
            } catch(Exception e){
                result.put("finalResult", "fail");
                result.put("message", "操作失败,请联系管理员");
                e.printStackTrace();
            }



        return result;
    }

    public String maxProjectScheduleManage(String key, String flowType, String processId) {
        ProjectScheduleManage projectScheduleManage = projectScheduleManagementDao.maxProjectScheduleManage(flowType, processId);
        if (projectScheduleManage == null) {
            key = key + "-001";
        } else {
            //将之前的填报任务自动关闭，生成新的填报任务
            String forcedShutdown = projectScheduleManage.getForcedShutdown();
            if (StringUtils.isBlank(forcedShutdown)) {
                //需要进行强制关单
                Long aLong = Long.valueOf(projectScheduleManage.getProcessId());
                try {
                    processService.closeProcess(aLong);
                    projectScheduleManage.setForcedShutdown("1");
                    projectScheduleManagementDao.saveOrUpdate(projectScheduleManage);
                } catch (NotLoginException e) {
                    e.printStackTrace();
                }
            }
            String approvalKey = projectScheduleManage.getApprovalKey();
            int lastIndex = approvalKey.lastIndexOf("-");
            Long num = Long.parseLong(approvalKey.substring(lastIndex + 1));
            Long result = num + 1;
            String resultStr = String.format("%03d", result);
            key = key + "-" + resultStr;

        }
        return key;
    }

    /**
     * 第一次保存数据
     *
     * @param processId
     * @param flowType
     * @param implementKey
     * @param cxProcessId
     */
    public void insertProjectScheduleManage(Long processId, String flowType, String implementKey, String cxProcessId, String currentUser) {
        List<ProjectScheduleManage> list = projectScheduleManagementDao.AllProjectScheduleManage(flowType, cxProcessId);
        if (list!=null){
            for (ProjectScheduleManage projectScheduleManage : list) {
                projectScheduleManage.setForcedShutdown("1");
                projectScheduleManagementDao.update(projectScheduleManage);
            }
        }
        ProjectScheduleManage pj = new ProjectScheduleManage();
        pj.setProcessId(processId);
        pj.setFlowType(flowType);
        pj.setApprovalKey(implementKey);
        pj.setCxProcessId(cxProcessId);
        pj.setApprovalSchedule("填报中");
        pj.setProcessingSteps("项目负责人进度填报");
        pj.setProcessingPersonnel(currentUser);//处理人
        projectScheduleManagementDao.save(pj);
    }

    /**
     * @param province 省分
     * @param city     地市
     * @param roleName 角色名称
     * @param flowName 流程名称
     * @return
     */
    public InnovateConfigRole getInnovateConfigRoleByFlow(String province, String city, String roleName, String flowName) {
        return projectScheduleManagementDao.getInnovateConfigRoleByFlow(province, city, roleName, flowName);
    }
    /**
     * @param province 省分
     * @param city     地市
     * @param roleName 角色名称
     * @param flowName 流程名称
     * @return
     */
    public InnovateConfigRole getInnovateConfigRoleByFlow(String province, String city, String dept,String roleName, String flowName) {
        return projectScheduleManagementDao.getInnovateConfigRoleByFlow(province, city, dept,roleName, flowName);
    }

    public String closeProcess(Long processId) {

        try {
            processService.closeProcess(processId);
            ProjectScheduleManage psm = projectScheduleManagementDao.findByProcessId(processId);
            if (psm != null){
                psm.setForcedShutdown("1");
                psm.setProcessingSteps("");
                psm.setProcessingPersonnel("");
                projectScheduleManagementDao.update(psm);
            }

        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        return "";
    }

    public ProjectScheduleManage findByProcessId(Long processId) {
        ProjectScheduleManage psm = projectScheduleManagementDao.findByProcessId(processId);
        return psm;
    }

    public HashMap<String, Object> findByProcessIdAndProcess(Long cxProcessId) {
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        HashMap<String, Object> empty = new HashMap<String, Object>();
        empty.put("PROCESS_ID","");
        empty.put("APPROVAL_SCHEDULE","");
        empty.put("PLAN_DATE","");
        empty.put("ANTUAL_END_DATE","");
        empty.put("CX_PROCESS_ID","");
        empty.put("CREATE_","");
        empty.put("IS_IT_COMPLETED","");
        empty.put("PROCESSING_PERSONNEL","");
        empty.put("PROGRESS_SITUATION","");
        empty.put("REVIEWED_APPROVED_DATE","");
        empty.put("FORCED_SHUTDOWN","");
        //实施方案进度填报任务流程
        HashMap<String, Object> ProjectOne = projectScheduleManagementDao.findByProcessIdAndProcess(cxProcessId, "实施方案进度填报任务流程");
        //技术规范书进度填报任务流程
        HashMap<String, Object> ProjectTwo = projectScheduleManagementDao.findByProcessIdAndProcess(cxProcessId, "技术规范书进度填报任务流程");
        //合同签订进度填报任务流程
        HashMap<String, Object> ProjectThree = projectScheduleManagementDao.findByProcessIdAndProcess(cxProcessId, "合同签订进度填报任务流程");
        //方案设计进度填报任务流程
        HashMap<String, Object> ProjectFour = projectScheduleManagementDao.findByProcessIdAndProcess(cxProcessId, "方案设计进度填报任务流程");
        //研究开发进度填报任务流程
        HashMap<String, Object> ProjectFive = projectScheduleManagementDao.findByProcessIdAndProcess(cxProcessId, "研究开发进度填报任务流程");
        //验证测试进度填报任务流程
        HashMap<String, Object> ProjectSix = projectScheduleManagementDao.findByProcessIdAndProcess(cxProcessId, "验证测试进度填报任务流程");
        //项目结项进度填报任务流程
        HashMap<String, Object> ProjectSeven = projectScheduleManagementDao.findByProcessIdAndProcess(cxProcessId, "项目结项进度填报任务流程");
        if (ProjectOne != null) {
            hashMap.put("ProjectOne", ProjectOne);
        }else {
            hashMap.put("ProjectOne", empty);
        }
        if (ProjectTwo != null) {
            hashMap.put("ProjectTwo", ProjectTwo);
        }else {
            hashMap.put("ProjectTwo", empty);
        }
        if (ProjectThree != null) {
            hashMap.put("ProjectThree", ProjectThree);
        }else {
            hashMap.put("ProjectThree", empty);
        }
        if (ProjectFour != null) {
            hashMap.put("ProjectFour", ProjectFour);
        }else {
            hashMap.put("ProjectFour", empty);
        }
        if (ProjectFive != null) {
            hashMap.put("ProjectFive", ProjectFive);
        }else {
            hashMap.put("ProjectFive", empty);
        }
        if (ProjectSix != null) {
            hashMap.put("ProjectSix", ProjectSix);
        }else {
            hashMap.put("ProjectSix", empty);
        }
        if (ProjectSeven != null) {
            hashMap.put("ProjectSeven", ProjectSeven);
        }else {
            hashMap.put("ProjectSeven", empty);
        }
        return hashMap;
    }

    public HashMap<String, Object> query(Long processId) {

        HashMap<String, Object> query = projectScheduleManagementDao.query(processId);
        String researchanddeunitData = (String) query.get("RESEARCHANDDEUNIT");
        String formtemplate_ = (String) query.get("FORMTEMPLATE_");
        String projectManagerCode = (String) query.get("PROJECTMANAGERCODE");
        String researchAndDeUnit = null;
        if (researchanddeunitData == null) {
            if ("否".equals(formtemplate_)) {
                researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit1");
            } else {
                researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit");
            }
        } else {
            //判断是否可以转换为数字类型
            researchAndDeUnit = researchanddeunitData;
            if (pattern.matcher(researchAndDeUnit).matches()) {
                List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                if (unit.size() > 0) {
                    researchAndDeUnit = unit.get(0);
                }
            } else {
                List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                if (unit.size() > 0) {
                    researchAndDeUnit = unit.get(0);
                }
            }
        }
        query.put("YFDW", researchAndDeUnit);
        return query;
    }

    public Map<String, Object> getAccountDetail(String account) {
        Map<String, Object> map = new HashMap<String, Object>();
        Staff user = userCenterService.getStaff(account);
        String dept = null;
        String phone = null;
        String email = null;
        String name = null;
        if (user != null) {
            phone = user.getMobilePhone();
            email = user.getEmail();
            dept = getUerDeptAreaInfo(user);
            name = user.getDisplayName();
        }
        map.put("phone", phone);
        map.put("email", email);
        map.put("dept", dept);
        map.put("name", name);
        return map;
    }

    public String getUerDeptAreaInfo(Staff staff) {
        String areainfo = "";
        if (staff != null) {
            areainfo = staff.getUserOrgs();
        }
        return areainfo;
    }

    /**
     * 项目进度综合查询
     * @param pageNo
     * @param pageSize
     * @param params
     * @return
     */
    public Page projectProgressControlQuery(int pageNo, int pageSize, Map<String, String> params) throws NotLoginException {
        String province = params.get("dept");
        if (StringUtils.isNotEmpty(province)) {
            String[] provinceArray = province.split(",");
            List<String> childOrgIdList = new ArrayList<String>();
            for (String item : provinceArray) {
                List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(item);
                if(childOrgId != null && childOrgId.size()>0){
                    childOrgIdList.addAll(childOrgId);
                }
            }
            if (childOrgIdList != null) {
                province = GetWhereInValuesSql("info.RESEARCHANDDEUNIT", childOrgIdList, 1000);
            }
            params.put("dept", province);
        }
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

        Page<HashMap<String, Object>> workloadReport = projectScheduleManagementDao.projectProgressControlQuery(params, pageNo, pageSize);

        List<HashMap<String, Object>> list = workloadReport.getData();
        if (list.size() > 0) {
            for (Map<String, Object> map : list) {
                String researchanddeunitData = (String) map.get("RESEARCHANDDEUNIT");
                String formtemplate_ = (String) map.get("FORMTEMPLATE_");
                String projectManagerCode = (String) map.get("PROJECTMANAGERCODE");
                String insertreserve = (String) map.get("INSERTRESERVE");
                if ("1".equals(insertreserve)){
                    map.put("INSERTRESERVE","新增");
                }else {
                    map.put("INSERTRESERVE","结转");
                }
                String processId = map.get("PROCESS_ID") + "";
                String researchAndDeUnit = null;
                if (researchanddeunitData == null) {
                    if ("否".equals(formtemplate_)) {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit1");
                    } else {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit");
                    }
                } else {
                    //判断是否可以转换为数字类型
                    researchAndDeUnit = researchanddeunitData;
                    if (pattern.matcher(researchAndDeUnit).matches()) {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    } else {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    }
                }
                map.put("YFDW", researchAndDeUnit);
            }
        }
        return workloadReport;
    }

    /**
     * 项目进度综合查询导出
     * @param pageNo
     * @param pageSize
     * @param params
     * @return
     */
    public List<Map<Object, Object>> projectProgressControlExcelExportData(Map<String, String> params, Integer pageNo, Integer pageSize) throws NotLoginException {
        pageNo=1;
        pageSize=100000;
        return this.projectProgressControlQuery(pageNo, pageSize, params).getData();
    }


    public Object creatSingleProject(String processId,String researchUnit,String flowName) {
        Long newProcessId = null;
        ProcessInfo pi = null;
        JSONObject result = new JSONObject();
        try {
            InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(Long.valueOf(processId));//当前单子
            String projectNameBudget = innovativeInfo.getProjectnamebudget();//项目名称
            String innovativeProjectkey = innovativeInfo.getKey();//创新项目编号
            String budgetcoding = innovativeInfo.getBudgetcoding();//预算编码
            String insertreserve = innovativeInfo.getInsertreserve();//新增结转
            Object projectApprovalDate = formDataService.getProcessFieldValue(Long.valueOf(processId), "projectApprovalDate");//立项批复日期
            Long cooperationNumber = innovativeInfo.getCooperationNumber();//拟合作伙伴数量
            String budgetLeader = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "budgetLeader");//项目经理
            Map<String, Object> formData = new HashMap<String, Object>();

            if (StringUtils.isBlank(projectNameBudget)){
                formData.put("projectName", "");
            }else {
                formData.put("projectName", projectNameBudget);
            }

            if (StringUtils.isBlank(budgetcoding)){
                formData.put("budgetCoding", "");
            }else {
                formData.put("budgetCoding", budgetcoding);
            }

            if (StringUtils.isBlank(researchUnit)){
                formData.put("researchAndDeUnit", "");
            }else {
                formData.put("researchAndDeUnit", researchUnit);
            }

            if (StringUtils.isBlank(insertreserve)){
                formData.put("insertReserve", "");
            }else {
                formData.put("insertReserve", insertreserve);
            }

            if (projectApprovalDate == null){
                formData.put("projectApprovalDate", "");
            }else {
                formData.put("projectApprovalDate", sdf.format(projectApprovalDate));
            }

            if (cooperationNumber == null){
                formData.put("cooperationNumber", "");
            }else {
                formData.put("cooperationNumber", cooperationNumber.toString());
            }
            formData.put("processingPersonnel", budgetLeader);
            formData.put("innovativeProjectkey", innovativeProjectkey);
            String returnKey = maxProjectScheduleManage(innovativeProjectkey, flowName, processId);
            if ("实施方案进度填报任务流程".equals(flowName)){
                returnKey="SS-"+returnKey;
                formData.put("implementKey", returnKey);
                Object implementPlanDate = formDataService.getProcessFieldValue(Long.valueOf(processId), "implementPlanDate");//实施方案确定计划完成日期

                if (implementPlanDate == null){
                    formData.put("implementPlanDate", "");
                }else {
                    formData.put("implementPlanDate", sdf.format(implementPlanDate));
                }
                formData.put("&title", projectNameBudget + "-实施方案进度填报任务");
                formData.put("FlagNewOld", "是");
                newProcessId = processService.create(flowName, -1L, formData);

                //生成新的流程时，需要保存数据入业务表
                insertProjectScheduleManage(newProcessId,flowName,returnKey,processId,budgetLeader);
                pi = processService.get(newProcessId);
                //修改流程编号
                pi.setTitle(projectNameBudget+"-实施方案进度填报任务");
                pi.setKey(returnKey);
                processService.update(pi);
                //修改流转日志
                List<ProcessLog> logs = processLogDao.findProcessesLogs(newProcessId);
                if (logs != null && logs.size() > 0) {
                    ProcessLog processLog = logs.get(0);
                    String test="发起了创新项目实施方案进度填报任务，创新项目实施方案进度填报任务编号："+returnKey;
                    processLog.setOptMsg(test);
                    processLogDao.update(processLog);
                }
            }else if ("技术规范书进度填报任务流程".equals(flowName)){
                HashMap<String, Object> hashMap = this.checkLast(flowName, Long.valueOf(processId));
                Boolean flag = (Boolean) hashMap.get("flag");
                String message = (String) hashMap.get("message");
                if (!flag){
                    result.put("finalResult", "fail");
                    result.put("message", message);
                    return result;
                }
                returnKey="GF-"+returnKey;
                formData.put("implementKey", returnKey);
                formData.put("&title", projectNameBudget + "-技术规范书进度填报任务");
                newProcessId = processService.create(flowName, -1L, formData);
                //生成新的流程时，需要保存数据入业务表
                insertProjectScheduleManage(newProcessId,flowName,returnKey,processId,budgetLeader);
                pi = processService.get(newProcessId);
                //修改流程编号
                pi.setTitle(projectNameBudget+"-技术规范书进度填报任务");
                pi.setKey(returnKey);
                processService.update(pi);
                //修改流转日志
                List<ProcessLog> logs = processLogDao.findProcessesLogs(newProcessId);
                if (logs != null && logs.size() > 0) {
                    ProcessLog processLog = logs.get(0);
                    String test="发起了创新项目技术规范书进度填报任务，创新项目技术规范书进度填报任务编号："+returnKey;
                    processLog.setOptMsg(test);
                    processLogDao.update(processLog);
                }
            }else if ("合同签订进度填报任务流程".equals(flowName)){
                HashMap<String, Object> hashMap = this.checkLast(flowName, Long.valueOf(processId));
                Boolean flag = (Boolean) hashMap.get("flag");
                String message = (String) hashMap.get("message");
                if (!flag){
                    result.put("finalResult", "fail");
                    result.put("message", message);
                    return result;
                }
                returnKey="HT-"+returnKey;
                formData.put("implementKey", returnKey);
                formData.put("FlagNewOld", "是");
                formData.put("&title", projectNameBudget + "-合同签订进度填报任务");
                Object cooperationSignDate = formDataService.getProcessFieldValue(Long.valueOf(processId), "cooperationSignDate");//合作伙伴合同签订计划完成日期
                if (cooperationSignDate == null){
                    formData.put("contractPlanDate", "");
                }else {
                    formData.put("contractPlanDate", sdf.format(cooperationSignDate));
                }
                newProcessId = processService.create(flowName, -1L, formData);
                //生成新的流程时，需要保存数据入业务表
                insertProjectScheduleManage(newProcessId,flowName,returnKey,processId,budgetLeader);
                pi = processService.get(newProcessId);
                //修改流程编号
                pi.setTitle(projectNameBudget+"-合同签订进度填报任务");
                pi.setKey(returnKey);
                processService.update(pi);
                //修改流转日志
                List<ProcessLog> logs = processLogDao.findProcessesLogs(newProcessId);
                if (logs != null && logs.size() > 0) {
                    ProcessLog processLog = logs.get(0);
                    String test="发起了创新项目合同签订进度填报任务，合同签订进度填报任务编号："+returnKey;
                    processLog.setOptMsg(test);
                    processLogDao.update(processLog);
                }
            }else if ("方案设计进度填报任务流程".equals(flowName)){
                HashMap<String, Object> hashMap = this.checkLast(flowName, Long.valueOf(processId));
                Boolean flag = (Boolean) hashMap.get("flag");
                String message = (String) hashMap.get("message");
                if (!flag){
                    result.put("finalResult", "fail");
                    result.put("message", message);
                    return result;
                }
                returnKey="FA-"+returnKey;
                formData.put("implementKey", returnKey);
                formData.put("&title", projectNameBudget + "-方案设计进度填报任务");
                Object planDesignDate = formDataService.getProcessFieldValue(Long.valueOf(processId), "planDesignDate");//方案设计计划完成日期
                if (planDesignDate == null){
                    formData.put("projectPlanDate", "");
                }else {
                    formData.put("projectPlanDate", sdf.format(planDesignDate));
                }
                newProcessId = processService.create(flowName, -1L, formData);
                //生成新的流程时，需要保存数据入业务表
                insertProjectScheduleManage(newProcessId,flowName,returnKey,processId,budgetLeader);
                pi = processService.get(newProcessId);
                //修改流程编号
                pi.setTitle(projectNameBudget+"-方案设计进度填报任务");
                pi.setKey(returnKey);
                processService.update(pi);
                //修改流转日志
                List<ProcessLog> logs = processLogDao.findProcessesLogs(newProcessId);
                if (logs != null && logs.size() > 0) {
                    ProcessLog processLog = logs.get(0);
                    String test="发起了创新项目方案设计进度填报任务，方案设计进度填报任务编号："+returnKey;
                    processLog.setOptMsg(test);
                    processLogDao.update(processLog);
                }
            }else if ("研究开发进度填报任务流程".equals(flowName)){
                HashMap<String, Object> hashMap = this.checkLast(flowName, Long.valueOf(processId));
                Boolean flag = (Boolean) hashMap.get("flag");
                String message = (String) hashMap.get("message");
                if (!flag){
                    result.put("finalResult", "fail");
                    result.put("message", message);
                    return result;
                }
                returnKey="KF-"+returnKey;
                formData.put("implementKey", returnKey);
                formData.put("&title", projectNameBudget + "-研究开发进度填报任务");
                Object studyDevelopDate = formDataService.getProcessFieldValue(Long.valueOf(processId), "studyDevelopDate");//研究开发计划完成日期
                if (studyDevelopDate == null){
                    formData.put("projectPlanDate", "");
                }else {
                    formData.put("projectPlanDate", sdf.format(studyDevelopDate));
                }
                newProcessId = processService.create(flowName, -1L, formData);
                //生成新的流程时，需要保存数据入业务表
                insertProjectScheduleManage(newProcessId,flowName,returnKey,processId,budgetLeader);
                pi = processService.get(newProcessId);
                //修改流程编号
                pi.setTitle(projectNameBudget+"-研究开发进度填报任务");
                pi.setKey(returnKey);
                processService.update(pi);
                //修改流转日志
                List<ProcessLog> logs = processLogDao.findProcessesLogs(newProcessId);
                if (logs != null && logs.size() > 0) {
                    ProcessLog processLog = logs.get(0);
                    String test="发起了创新项目研究开发进度填报任务，研究开发进度填报任务编号："+returnKey;
                    processLog.setOptMsg(test);
                    processLogDao.update(processLog);
                }
            }else if ("验证测试进度填报任务流程".equals(flowName)){
                HashMap<String, Object> hashMap = this.checkLast(flowName, Long.valueOf(processId));
                Boolean flag = (Boolean) hashMap.get("flag");
                String message = (String) hashMap.get("message");
                if (!flag){
                    result.put("finalResult", "fail");
                    result.put("message", message);
                    return result;
                }
                returnKey="CS-"+returnKey;
                formData.put("implementKey", returnKey);
                formData.put("&title", projectNameBudget + "-验证测试进度填报任务");
                Object verificationTestDate = formDataService.getProcessFieldValue(Long.valueOf(processId), "verificationTestDate");//验证测试计划完成日期
                if (verificationTestDate == null){
                    formData.put("projectPlanDate", "");
                }else {
                    formData.put("projectPlanDate", sdf.format(verificationTestDate));
                }
                newProcessId = processService.create(flowName, -1L, formData);
                //生成新的流程时，需要保存数据入业务表
                insertProjectScheduleManage(newProcessId,flowName,returnKey,processId,budgetLeader);
                pi = processService.get(newProcessId);
                //修改流程编号
                pi.setTitle(projectNameBudget+"-验证测试进度填报任务");
                pi.setKey(returnKey);
                processService.update(pi);
                //修改流转日志
                List<ProcessLog> logs = processLogDao.findProcessesLogs(newProcessId);
                if (logs != null && logs.size() > 0) {
                    ProcessLog processLog = logs.get(0);
                    String test="发起了创新项目验证测试进度填报任务，验证测试进度填报任务编号："+returnKey;
                    processLog.setOptMsg(test);
                    processLogDao.update(processLog);
                }
            }else if ("项目结项进度填报任务流程".equals(flowName)){
                HashMap<String, Object> hashMap = this.checkLast(flowName, Long.valueOf(processId));
                Boolean flag = (Boolean) hashMap.get("flag");
                String message = (String) hashMap.get("message");
                if (!flag){
                    result.put("finalResult", "fail");
                    result.put("message", message);
                    return result;
                }
                returnKey="JX-"+returnKey;
                formData.put("implementKey", returnKey);
                formData.put("&title", projectNameBudget + "-项目结项进度填报任务");
                formData.put("FlagNewOld", "是");
                Object projectEndDate = formDataService.getProcessFieldValue(Long.valueOf(processId), "projectEndDate");//项目结项计划完成日期
                if (projectEndDate == null){
                    formData.put("projectPlanDate", "");
                }else {
                    formData.put("projectPlanDate", sdf.format(projectEndDate));
                }
                newProcessId = processService.create(flowName, -1L, formData);
                //生成新的流程时，需要保存数据入业务表
                insertProjectScheduleManage(newProcessId,flowName,returnKey,processId,budgetLeader);
                pi = processService.get(newProcessId);
                //修改流程编号
                pi.setTitle(projectNameBudget+"-项目结项进度填报任务");
                pi.setKey(returnKey);
                processService.update(pi);
                //修改流转日志
                List<ProcessLog> logs = processLogDao.findProcessesLogs(newProcessId);
                if (logs != null && logs.size() > 0) {
                    ProcessLog processLog = logs.get(0);
                    String test="发起了创新项目项目结项进度填报任务，项目结项进度填报任务编号："+returnKey;
                    processLog.setOptMsg(test);
                    processLogDao.update(processLog);
                }
            }
            result.put("finalResult", "success");
            result.put("processId", newProcessId);
            result.put("taskId", pi.getTaskId());
        }catch (Exception e) {
            result.put("finalResult", "fail");
            e.printStackTrace();
        }

        return result;
    }

    /**
     * 判断是否可以发起当前流程(上一个流程是否结束)
     * @param flowName 当前流程名称
     * @param processId 创新项目的流程ID
     * @return
     */
    public  HashMap<String,Object>  checkLast(String flowName,Long processId){
        HashMap<String, Object> result = new HashMap<String, Object>();
        if ("技术规范书进度填报任务流程".equals(flowName)){
            flowName="实施方案进度填报任务流程";
        }
        else if ("合同签订进度填报任务流程".equals(flowName)){
            flowName="技术规范书进度填报任务流程";
        }
        else if ("方案设计进度填报任务流程".equals(flowName)){
            flowName="合同签订进度填报任务流程";
        }
        else if ("研究开发进度填报任务流程".equals(flowName)){
            flowName="方案设计进度填报任务流程";
        }
        else if ("验证测试进度填报任务流程".equals(flowName)){
            flowName="研究开发进度填报任务流程";
        }
        else if ("项目结项进度填报任务流程".equals(flowName)){
            flowName="验证测试进度填报任务流程";
        }
        HashMap<String, Object> process = projectScheduleManagementDao.findByProcessIdAndProcess(processId, flowName);

        //合同签订的计算时间为空的单独处理
        boolean flag=true;
        InnovativeInfo info = innovateBudgetInfoService.findMainInfoByProcessId(processId);
        if ("合同签订进度填报任务流程".equals(flowName)){
            //计划完成时间是空,不需要做验证,校验规范书
            HashMap<String, Object> processNew = projectScheduleManagementDao.findByProcessIdAndProcess(processId, "技术规范书进度填报任务流程");
            if (info.getCooperationSignDate()==null ){
                if (processNew==null){
                    result.put("flag",false);
                    result.put("message","请先处理"+"技术规范书进度填报任务流程");
                }else {
                    //进度
                    String approvalSchedule = (String) processNew.get("APPROVAL_SCHEDULE");
                    //上一个环节结束
                    if (StringUtils.isNotEmpty(approvalSchedule) && "已完成".equals(approvalSchedule) ){
                        result.put("flag",true);
                        result.put("message","可以进行填报");
                    }else {
                        result.put("flag",false);
                        result.put("message","请先处理"+"技术规范书进度填报任务流程");
                    }
                }
                return result;
            }
        }
        //当前环节为项目结项进度填报任务流程
        /**
         * lsl
         * date 2025年1月9号
         * 需求 2025年前的不需要验证项目结项进度填报任务流程之前填报
         */
        if("验证测试进度填报任务流程".equals(flowName)){
            //发起时间
            Date createDate = info.getCreateDate();

            // 创建一个SimpleDateFormat对象来解析日期字符串
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            try {
                // 解析字符串"2025-01-01"为Date对象
                Date targetDate = sdf.parse("2025-01-01 00:00:00");

                // 比较两个Date对象
                if (createDate.before(targetDate)) {
                    // 如果createDate在2025年1月1日之前
                    result.put("flag",true);
                    result.put("message","可以进行填报");
                    return result;
                }
            } catch (ParseException e) {
                // 处理解析异常
                e.printStackTrace();
            }
        }
            //上一个环节没有数据
            if (process==null){
                result.put("flag",false);
                result.put("message","请先处理"+flowName);
            }else {
                //进度
                String approvalSchedule = (String) process.get("APPROVAL_SCHEDULE");
                //上一个环节结束
                if (StringUtils.isNotEmpty(approvalSchedule) && "已完成".equals(approvalSchedule) ){
                    result.put("flag",true);
                    result.put("message","可以进行填报");
                }else {
                    result.put("flag",false);
                    result.put("message","请先处理"+flowName);
                }
            }


       return result;
    }

    public HashMap<String, Object> compareTimeSizes(Long processId,String flowName,String chooseDate) throws ParseException {
        //合同签订盖章日期需大于技术服务规范书实际完成日期；
        //方案设计实际完成日期需大于技术服务规范书评审通过日期；
        //研究开发实际完成日期需大于方案设计实际完成日期和合同签订盖章日期；
        //验证测试实际完成日期需大于研究开发实际完成日期；
        //结项实际完成日期需大于验证测试实际完成日期
        HashMap<String, Object> message =new HashMap<String, Object>();
        message.put("code","success");
        ProjectScheduleManage psm = projectScheduleManagementDao.findByProcessId(processId);
        String cxProcessId = psm.getCxProcessId();
        InnovativeInfo info = innovateBudgetInfoService.findMainInfoByProcessId(Long.valueOf(cxProcessId));
        if (flowName.equals("合同签订进度填报任务流程")){
            ProjectScheduleManage jsgfPsm = projectScheduleManagementDao.maxProjectScheduleManage("技术规范书进度填报任务流程", cxProcessId);
            if (jsgfPsm != null && jsgfPsm.getIsItCompleted().equals("是")){
                Date reviewedApprovedDate = jsgfPsm.getReviewedApprovedDate();//技术服务规范书实际完成日期
                List<Map<Object, Object>> list = contractMessageService.queryContractMessageByProcessId(processId);
                Object signingDate = list.get(0).get("SIGNING_DATE");
                Date format = sdf2.parse(signingDate.toString());//合同签订盖章日期
                if (format.before(reviewedApprovedDate) || format.equals(reviewedApprovedDate)){
                    message.put("code","fail");
                    message.put("message","合同签订盖章日期需至少有一个大于技术服务规范书评审通过日期");
                }
            }
        }else if (flowName.equals("方案设计进度填报任务流程")){
            ProjectScheduleManage jsgfPsm = projectScheduleManagementDao.maxProjectScheduleManage("技术规范书进度填报任务流程", cxProcessId);
            if (jsgfPsm != null && jsgfPsm.getIsItCompleted().equals("是")){
                Date reviewedApprovedDate = jsgfPsm.getReviewedApprovedDate();//技术服务规范书实际完成日期
                Date format = sdf2.parse(chooseDate);//方案设计实际完成日期
                if (format.before(reviewedApprovedDate) || format.equals(reviewedApprovedDate)){
                    message.put("code","fail");
                    message.put("message","方案设计实际完成日期需大于技术服务规范书评审通过日期");
                }
            }
        }else if (flowName.equals("研究开发进度填报任务流程")){
            ProjectScheduleManage fssjPsm = projectScheduleManagementDao.maxProjectScheduleManage("方案设计进度填报任务流程", cxProcessId);
            Long processId1 = fssjPsm.getProcessId();
            Object projectActualDate = formDataService.getProcessFieldValue(processId1, "projectActualDate");
            Date format1 = sdf2.parse(sdf.format(projectActualDate));//方案设计实际完成日期
            Date format3 = sdf2.parse(chooseDate);//研究开发实际完成日期
            ProjectScheduleManage htqdPsm = projectScheduleManagementDao.maxProjectScheduleManage("合同签订进度填报任务流程", cxProcessId);
            if (htqdPsm != null && htqdPsm.getIsItCompleted().equals("是")){
                Long processId2 = htqdPsm.getProcessId();
                List<Map<Object, Object>> list = contractMessageService.queryContractMessageByProcessId(processId2);
                Object signingDate = list.get(0).get("SIGNING_DATE");
                Date format2 = sdf2.parse(signingDate.toString());//合同签订盖章日期
                if (format3.before(format1) || format3.equals(format1) || format3.before(format2) || format3.equals(format2)){
                    message.put("code","fail");
                    message.put("message","研究开发实际完成日期需大于方案设计实际完成日期和合同签订盖章日期");
                }
            }else {
                if (format3.before(format1) || format3.equals(format1) ){
                    message.put("code","fail");
                    message.put("message","研究开发实际完成日期需大于方案设计实际完成日期");
                }
            }
        }else if (flowName.equals("验证测试进度填报任务流程")){
            ProjectScheduleManage yjkfPsm = projectScheduleManagementDao.maxProjectScheduleManage("研究开发进度填报任务流程", cxProcessId);
            Date actualEndDate = yjkfPsm.getAntualEndDate();//研究开发实际完成日期
            Date format = sdf2.parse(chooseDate);//验证测试实际完成日期
            if (format.before(actualEndDate) || format.equals(actualEndDate)){
                message.put("code","fail");
                message.put("message","验证测试实际完成日期需大于研究开发实际完成日期");
            }
        }else if (flowName.equals("项目结项进度填报任务流程")){

            /**
             * lsl
             * date 2025年1月9号
             * 需求 2025年前的不需要验证项目结项进度填报任务流程之前填报
             */
            //发起时间
            Date createDate = info.getCreateDate();

            // 创建一个SimpleDateFormat对象来解析日期字符串
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            try {
                // 解析字符串"2025-01-01"为Date对象
                Date targetDate = sdf.parse("2025-01-01 00:00:00");

                // 比较两个Date对象
                if (createDate.before(targetDate)) {
                    // 如果createDate在2025年1月1日之前
                    message.put("code","success");
                    message.put("message","2025年之前的无需校验");
                    return message;
                }
            } catch (ParseException e) {
                // 处理解析异常
                e.printStackTrace();
            }
            ProjectScheduleManage yjkfPsm = projectScheduleManagementDao.maxProjectScheduleManage("验证测试进度填报任务流程", cxProcessId);
            Date actualEndDate = yjkfPsm.getAntualEndDate();//验证测试实际完成日期
            Date format = sdf2.parse(chooseDate);//结项实际完成日期
            if (format.before(actualEndDate) || format.equals(actualEndDate)){
                message.put("code","fail");
                message.put("message","结项实际完成日期需大于验证测试实际完成日期");
            }
        }
        return message;
    }

    public InnovateConfigRole getInnovateConfigRoleYfdw(String province,String city,String roleName,String company,String flowName) {
        InnovateConfigRole innovateConfigRole = projectScheduleManagementDao.getInnovateConfigRoleYfdw(province, city, roleName,company, flowName);
        return innovateConfigRole;
    }

    public Organise4Sv getOrganise4Sv(String pasmOrgID) {
        Organise4Sv organise = organizationDao.getOrganise(pasmOrgID);
        return organise;
    }
}
