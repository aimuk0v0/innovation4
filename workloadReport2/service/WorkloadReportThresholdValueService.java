package com.ultra.uflow.extend.innovatev4.workloadReport2.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.AnalysisConfig;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.constants.ProcessStatus;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.utils.DaoUtil;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateChildInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateChildInfoService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectScheduleManage;
import com.ultra.uflow.extend.innovatev4.workloadReport2.dao.WorkloadReportCreateLogDao;
import com.ultra.uflow.extend.innovatev4.workloadReport2.dao.WorkloadReportThresholdValueDao;
import com.ultra.uflow.extend.innovatev4.workloadReport2.model.WorkloadReportThresholdValue;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.InnovateWorkloadReport;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.WorkloadChildInfo;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.WorkloadChildService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.sys.model.DomainValue;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@Transactional
public class WorkloadReportThresholdValueService extends BaseService<WorkloadReportThresholdValue> {

    private final Logger logger = Logger.getLogger(WorkloadReportThresholdValueService.class);
    @Autowired
    private WorkloadReportThresholdValueDao workloadReportThresholdValueDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private InnovateBudgetInfoService innovateBudgetInfoService;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private FlowService flowService;
    @Autowired
    private InnovateChildInfoService innovateChildInfoService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private WorkloadReportDataService workloadReportDataService;
    @Autowired
    private AuditSummaryService auditSummaryService;

    /**
     * 构造树形结构
     *
     * @param deptList
     * @param pid
     * @return
     */
    public static List<DomainValue> buildTree(List<DomainValue> deptList, String pid) {
        List<DomainValue> treeList = new ArrayList<DomainValue>();
        for (DomainValue dept : deptList) {
            if (dept.getRemark().equals(pid)) {
                dept.setChildren(buildTree(deptList, dept.getValue()));
                treeList.add(dept);
            }
        }
        Collections.sort(treeList, new Comparator<DomainValue>() {
            @Override
            public int compare(DomainValue o1, DomainValue o2) {
                String sort1 = o1.getValue();
                String sort2 = o2.getValue();
                return sort1.compareTo(sort2);
            }
        });
        return treeList;
    }

    @Override
    protected BaseDao<WorkloadReportThresholdValue> getDao() {
        return workloadReportThresholdValueDao;
    }

    /**
     * 工作量上报阈值查询
     *
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Page<HashMap<String, Object>> preQuery(Map<String, String> params, int pageNo, int pageSize) {
        int totalCount = workloadReportThresholdValueDao.preQueryCount(params);
        List<Map<String, Object>> list = workloadReportThresholdValueDao.preQuery(params, pageNo, pageSize);
        return new Page(pageNo, pageSize, totalCount, list);
    }

    /**
     * 通过id批量删除数据
     *
     * @param ids
     * @return
     */
    public String deleteExperts(String ids) {
        if (StringUtils.isNotEmpty(ids)) {
            String[] expertIds = ids.split(",");
            for (String expertId : expertIds) {
                if (expertId.contains("on")) {
                    continue;
                }
                this.deleteExpertById(Long.parseLong(expertId));
            }
        }
        return "0";
    }

    /**
     * 通过id删除数据单个数据
     *
     * @param id
     */
    public void deleteExpertById(Long id) {
        workloadReportThresholdValueDao.deleteExpertById(id);
    }

    /**
     * 工作量上报阈值导出
     *
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<String, Object>> expertQueryExcelExportData(Map<String, String> params, Integer pageNo, Integer pageSize) {

        return workloadReportThresholdValueDao.preQuery(params, pageNo, pageSize);
    }

    /**
     * 查询所有数据
     *
     * @return
     */
    public List<WorkloadReportThresholdValue> getAllData(Long id) {
        List<WorkloadReportThresholdValue> allData = workloadReportThresholdValueDao.getAllData();
        ArrayList<WorkloadReportThresholdValue> list = new ArrayList<WorkloadReportThresholdValue>();
        for (WorkloadReportThresholdValue allDatum : allData) {
            if (allDatum.getId_().equals(id)) {
                continue;
            } else {
                list.add(allDatum);
            }
        }
        return list;
    }

    public List<WorkloadReportThresholdValue> getAllDataById(Long id) {
        return workloadReportThresholdValueDao.getAllDataById(id);
    }

    public void saveOrUpdate(WorkloadReportThresholdValue workloadReportThresholdValue) {
        workloadReportThresholdValueDao.saveOrUpdate(workloadReportThresholdValue);
    }

    /**
     * 查询可以发起工作量上报的创新项目
     *
     * @return
     */
    public List<ProcessInfo> getCanCreateWorkLoadData() {
        List<ProcessInfo> infoList = workloadReportThresholdValueDao.getCanCreateWorkLoadData();

        ArrayList<ProcessInfo> processInfos = new ArrayList<ProcessInfo>();
        List<Long> list = new ArrayList<Long>();
        //如果单子没有关闭,正常判断
        //单子已经关闭,用项目进度的判断
        for (ProcessInfo processInfo : infoList) {
                ProjectScheduleManage projectData = auditSummaryService.getProjectData(processInfo.getId());
            if (processInfo.getTaskId()==-1){
                if (projectData!=null){
                    if ("是".equals(projectData.getIsItCompleted()) && "已完成".equals(projectData.getApprovalSchedule())){
                        logger.info("该项目项目结项是否完成为是,不进行下发工作量"+processInfo.getKey());
                        continue;
                    }
                }
            }


            boolean flag = true;
            if ("创新项目承接".equals(processInfo.getPdName())) {
                InnovateChildInfo childInfo = innovateChildInfoService.findInnovateInfoByProcessId(processInfo.getId());
                ProcessInfo infoP = processService.get(childInfo.getPrimaryProcessId());
                if (list.size() > 0) {
                    for (Long aLong : list) {
                        if (aLong.equals(infoP.getId())) {
                            flag = false;
                            break;
                        }

                    }
                    list.add(infoP.getId());
                } else {
                    list.add(infoP.getId());
                }
                if (!flag) {
                    //如果多个创新项目,跳过
                    continue;
                }

                InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(Long.valueOf(infoP.getId()));//创新项目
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
                List<Map<Object, Object>> maps = this.queryWorkLoadManCostByKey(key);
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
                if (laborCostNum - projectCostNumber <= 0L) {
                    continue;
                } else {
                    processInfos.add(infoP);
                }
            } else {
                InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(Long.valueOf(processInfo.getId()));//创新项目
                String laborCost = null;
                Double projectCostNumber = 0.0;
                Double laborCostNum = 0.0;
                String infoCostbudget = null;
                if (innovativeInfo != null) {
                    infoCostbudget = innovativeInfo.getCostbudget();
                }
                if (infoCostbudget != null) {
                    String costbudget = innovativeInfo.getCostbudget();
                    Map<String, String> codeMap = new Gson().fromJson(costbudget, new TypeToken<HashMap<String, String>>() {
                    }.getType());
                    laborCost = codeMap.get("laborCost");
                    if (laborCost == null || laborCost.length() == 0) {
                        laborCost = "0";
                    }
                }
                String key = null;
                if (innovativeInfo != null) {
                    key = innovativeInfo.getKey();//创新项目编码
                }
                List<Map<Object, Object>> maps = this.queryWorkLoadManCostByKey(key);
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
                if (laborCostNum - projectCostNumber <= 0L) {
                    continue;
                } else {
                    processInfos.add(processInfo);
                }
            }
        }
        return processInfos;
    }

    public void createWorkLoad() {

        String processName = "工作量上报流程";
        Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
        logger.info("创建" + processName + "任务开始");
        Date date = new Date();
        Calendar calendar = Calendar.getInstance();//得到日历的实例
        calendar.setTime(date);//将现在的时间赋值给Calendar对象
        int c_year = calendar.get(Calendar.YEAR);//取得年份
        int c_month = calendar.get(Calendar.MONTH) + 1;//取得月份

        List<ProcessInfo> canCreateWorkLoadData = this.getCanCreateWorkLoadData();
        Long newProcessId = null;
        String processIds = "";
        if (canCreateWorkLoadData != null) {
            for (ProcessInfo infos : canCreateWorkLoadData) {
                //将现在的时间赋值给Calendar对象
                calendar.setTime(date);
                //取得年份
                int year = calendar.get(Calendar.YEAR);
                //取得月份
                int monthDate = calendar.get(Calendar.MONTH) + 1;
                String monthReport = null;
                if (monthDate < 10) {
                    monthReport = year + "年" + "0" + monthDate + "月";
                } else {
                    monthReport = year + "年" + "" + monthDate + "月";
                }
                //已经发起去除
                List<Map<Object, Object>> mapsMonth = workloadReportDataService.queryWorkLoadManCostByKeyAndMonth(infos.getKey(), monthReport);
                if (mapsMonth.size() > 0) {
                    logger.info("项目编号为:" + infos.getKey() + ",在" + monthReport + "已经发起,不进行工作量下发任务");
                    continue;
                }
                Long processId = infos.getId();
                InnovativeInfo info = innovateBudgetInfoService.findMainInfoByProcessId(processId);
                ProcessInfo processInfo = processService.get(processId);
                Map<String, Object> formData = new HashMap<String, Object>();
                if (info != null) {
                    if (processId!=null){
                        formData.put("projectProcssId", String.valueOf(processId));
                    }
                    if (info.getProjectname() != null) {
                        formData.put("&title", info.getProjectname() + "-工作量上报");
                    }
                    if (info.getProjectname() != null) {
                        formData.put("projectName", info.getProjectname());
                    }
                    if (processInfo.getKey() != null) {
                        formData.put("projectCode", info.getKey());
                    }
                    //代办发送
                    if (info.getCreator() != null) {
                        formData.put("reqUser", info.getCreator());
                    }

                    Staff satff = userCenterService.getStaff(info.getCreator());
                    if (satff != null) {
                        if (satff.getUserOrgs() != null) {
                            formData.put("reqDept", satff.getUserOrgs());
                        }
                        if (satff.getMobilePhone() != null) {
                            formData.put("reqPhone", satff.getMobilePhone());
                        }
                        if (satff.getEmail() != null) {
                            formData.put("reqMail", satff.getEmail());
                        }
                    }
                    if (info.getProfessionalline() != null) {
                        formData.put("businessLine", info.getProfessionalline());
                    }
                    if (info.getProfession() != null) {
                        formData.put("major", info.getProfession());
                    }
                    if (info.getExpendtype() != null) {
                        formData.put("expendType", info.getExpendtype());
                    }
                    if (info.getProvince() != null) {
                        formData.put("province", info.getProvince());
                    }
                    if (c_month < 10) {

                        String month = "0" + "" + c_month;
                        formData.put("reportMonth", c_year + "年" + month + "月");
                    } else {
                        formData.put("reportMonth", c_year + "年" + c_month + "月");
                    }
                    InnovativeInfo innovativeInfo = info;
                    String laborCost = null;
                    Double projectCostNumber = 0.0;
                    Double laborCostNum = 0.0;
                    if (StringUtils.isNotEmpty(innovativeInfo.getCostbudget())) {
                        String costbudget = innovativeInfo.getCostbudget();
                        Map<String, String> codeMap = new Gson().fromJson(costbudget, new TypeToken<HashMap<String, String>>() {
                        }.getType());
                        laborCost = codeMap.get("laborCost");
                        if (laborCost == null || laborCost.length() == 0) {
                            laborCost = "0.0";
                        }
                    }
                    String key = innovativeInfo.getKey();//创新项目编码
                    List<Map<Object, Object>> maps = this.queryWorkLoadManCostByKey(key);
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
                    double last = laborCostNum - projectCostNumber;
                    float aFloat = Float.parseFloat(String.valueOf(last));
                    BigDecimal bigDecimal = new BigDecimal(aFloat);
                    double value = bigDecimal.setScale(2, BigDecimal.ROUND_DOWN).doubleValue();
                    formData.put("manCostTotal", laborCost);
                    formData.put("manCostResidue", String.valueOf(value));

                    try {
                        Staff staff = userCenterService.getStaff(processInfo.getCreator());
                        if (staff != null) {
                            processService.create(flowId, null, formData, staff.getCode());
                        }
                    } catch (NotLoginException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    /**
     * 查询页面数据
     *
     * @param processId
     * @param month
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Page<HashMap<String, Object>> findWorkload(Long processId, String month, int pageNo, int pageSize) {

        return workloadReportThresholdValueDao.findWorkload(processId, month, pageNo, pageSize);
    }

    public List<HashMap<String, Object>> getExportData(Map<String, String> condition, Integer pageNo, Integer pageSize) {
        String month = condition.get("month");
        String processId = condition.get("processId");
        Page<HashMap<String, Object>> page = workloadReportThresholdValueDao.findWorkload(Long.valueOf(processId), month, pageNo, pageSize);
        List<HashMap<String, Object>> datas = page.getData();
        return datas;
    }

    public List<String> getReportMonth(Long processId) {
        return workloadReportThresholdValueDao.getReportMonth(processId);
    }

    /**
     * 查询创新项目id
     *
     * @param processId
     * @return
     */
    public String getCxProcessId(Long processId) {
        String projectProcssId = (String) formDataService.getProcessFieldValue(processId, "projectProcssId");
        return projectProcssId;
    }

    /**
     * 通过创新编码查询所有的人工费用
     *
     * @param key
     * @return
     */
    public List<Map<Object, Object>> queryWorkLoadManCostByKey(String key) {
        return workloadReportThresholdValueDao.queryWorkLoadManCostByKey(key);
    }

    public List<Map<Object, Object>> queryWorkLoadManCostSumByKey(String key) {
        return workloadReportThresholdValueDao.queryWorkLoadManCostSumByKey(key);
    }

    /**
     * 通过创新编码和当前年份查询所有的人工费用
     *
     * @param key
     * @return
     */
    public List<Map<Object, Object>> queryWorkLoadManCostByKey(String key, String year) {
        return workloadReportThresholdValueDao.queryWorkLoadManCostByKey(key, year);
    }

    /**
     * 通过创新编码和当前年份查询所有的人工费用总计(当年)
     *
     * @param key
     * @return
     */
    public List<Map<Object, Object>> queryWorkLoadManCostByKeySum(String key, String year) {
        List<Map<Object, Object>> maps = workloadReportThresholdValueDao.queryWorkLoadManCostByKeySum(key, year);
        return maps;

    }

    /**
     * 通过账号和上报月查询工作量数据
     *
     * @param code
     * @param month
     * @return
     */
    public List<InnovateWorkloadReport> queryByCodeAndReportMonth(String code, String month,Long processId) {
        return workloadReportThresholdValueDao.queryByCodeAndReportMonth(code, month,processId);
    }

    /**
     * 通过上报月查询数据
     *
     * @return
     */
    public WorkloadReportThresholdValue queryThresholdByMontAndYear(String reportMonth) {
        String year = null;
        String month = null;
        if (StringUtils.isNotEmpty(reportMonth)) {
            year = reportMonth.substring(0, 4) + "" + "年";
            month = reportMonth.substring(5, 8);
            if (month.startsWith("0")) {
                month = month.substring(1, 2) + "" + "月";
            }
        }

        return workloadReportThresholdValueDao.queryThresholdByMontAndYear(year, month);
    }

    /**
     * 查询页面数据
     *
     * @param pageId   页面id
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Page<HashMap<String, Object>> findWorkLoadExportData(Long pageId, int pageNo, int pageSize) {
        Page<HashMap<String, Object>> workLoadExportData = workloadReportThresholdValueDao.findWorkLoadExportData(pageId, pageNo, pageSize);
        List<HashMap<String, Object>> data = workLoadExportData.getData();

        int num = (pageNo - 1) * pageSize + 1;
        for (HashMap<String, Object> datum : data) {
            datum.put("XH", num);
            num++;
        }
        return workLoadExportData;
    }

    public List<Map<String, Object>> queryParticipantNumber(Long processId) {
        List<Map<String, Object>> list = workloadReportThresholdValueDao.queryParticipantNumber(processId);
        if (list.size() > 0) {
            for (int i = 0; i < list.size(); i++) {
                list.get(i).put("XH", i + 1);
            }
        }
        return list;
    }

    public String isUploadFilePermission() throws NotLoginException {
        Staff staff =  userCenterService.getCurrentStaff();//当前登录人
        List<String> manCostCanList = innovateBudgetInfoService.getManCostCanShow("研发项目管理员");
        if(manCostCanList != null && manCostCanList.size()>0){
            for(String userCode : manCostCanList){
                if (staff != null){
                    if (userCode.equals(staff.getCode())){
                        return "true";
                    }
                }
            }
        }
        return "false";
    }

}
