package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AuditSummaryDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardConfigurationCityNumDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardTaskActionDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardTaskTable;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectScheduleManage;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;

/**
 * <p>
 * Description:审核汇总表
 * </p>
 *
 * @author liZhiRong
 */
@Service
@Transactional
public class AuditSummaryService extends BaseService<AuditSummary> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");
    private static final Pattern pattern = Pattern.compile("-?[0-9]+(\\\\/[0-9]+)?");


    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private AuditSummaryDao auditSummaryDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private AwardConfigurationCityNumDao awardConfigurationCityNumDao;
    @Autowired
    private InnovateMainInfoService innovateMainInfoService;
    @Autowired
    private ProcessLogService processLogService;
    @Autowired
    private InnovateBudgetSearchservice innovateBudgetSearchservice;
    @Autowired
    private AwardTaskActionDao awardTaskActionDao;
    @Override
    protected BaseDao<AuditSummary> getDao() {
        return auditSummaryDao;
    }

    public List<Map<String, Object>> userInfoFull(String accounts,Long processId,String flowName) {
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        if (StringUtils.isNotEmpty(accounts)) {
            String[] accountArray = accounts.split(",");
            Staff s = null;
            for (String account : accountArray) {
                s = userCenterService.getStaff(account);
                if (s != null) {
                    Map<String, Object> smap = new HashMap<String, Object>();
                    smap.put("sname", s.getName());
                    smap.put("scode", s.getCode());
                    smap.put("sorg", s.getUserOrgs());
                    smap.put("sdeptid", s.getDeptId());
                    smap.put("smobile", s.getMobilePhone());
                    smap.put("semail", s.getEmail());
                    smap.put("processKey", "");
                    smap.put("createTime", "");
                    smap.put("status", "");
                    smap.put("shStatus", "");
                    smap.put("shResult", "");
                    result.add(smap);
                }
            }
        }
        return result;
    }

    /**
     * 申报汇总表查询
     * 当前流程id为父id，查询所有属于它的子流程信息
     * @param processId
     * @param flowName
     * @return
     */
    public List<Map<String, Object>> getAuditSummaryByProcessId(Long processId,String flowName) {
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        List<AuditSummary> auditSummaryList = auditSummaryDao.getAuditSummaryByProcessId(processId,flowName);
        if (auditSummaryList.size()>0){
            for (AuditSummary auditSummary : auditSummaryList) {
                Map<String, Object> smap = new HashMap<String, Object>();
                Staff s = userCenterService.getStaff(auditSummary.getInterfaceApplicantPerson());
                smap.put("sname", s.getName());
                smap.put("scode", auditSummary.getInterfaceApplicantPerson()+auditSummary.getProcessId());
                smap.put("sorg", s.getUserOrgs());
                smap.put("sdeptid", s.getDeptId());
                smap.put("smobile", s.getMobilePhone());
                smap.put("semail", s.getEmail());
                smap.put("processIdSon", auditSummary.getProcessId().toString());
                //奖项申报编号
                String processKey = auditSummary.getProcessKey();
                smap.put("processKey", processKey);
                //任务派发时间
                smap.put("createTime", sdf.format(auditSummary.getCreateTime()));
                //奖项申报状态
                String status = auditSummary.getStatus();
                String shResult = auditSummary.getShResult();
                if (StringUtils.isNotBlank(status)){
                    if ("已完成".equals(status) && (StringUtils.isEmpty(shResult)|| "不通过".equals(shResult))){
                        smap.put("shShow", "1");
                    }else {
                        smap.put("shShow", "0");
                    }
                    smap.put("status", status);
                }else {
                    smap.put("status", "");
                    smap.put("shShow", "0");
                }
                //审核状态
                String shStatus = auditSummary.getShStatus();
                if (StringUtils.isNotBlank(shStatus)){
                    smap.put("shStatus", shStatus);
                }else {
                    smap.put("shStatus", "");
                }
                //审核结果
                if (StringUtils.isNotBlank(shResult)){
                    smap.put("shResult", shResult);
                }else {
                    smap.put("shResult", "");
                }
                result.add(smap);
            }
        }
        return result;
    }

    public List<Map<String, Object>> xiaFaDeclare(String scode,Long processId,String flowName,String number) throws NotLoginException {
        List<AuditSummary> auditSummaryByProcessIdNUM = auditSummaryDao.getAuditSummaryByProcessIdNUM(processId,flowName);
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        Map<String, Object> smap = new HashMap<String, Object>();
        //奖项申报数量是否小于等于“评奖任务申报中-各单位允许申报数量
        if (StringUtils.isNotEmpty(number)){
            if (auditSummaryByProcessIdNUM.size()==Long.valueOf(number)){
                smap.put("code","500");
                smap.put("message","允许申报数量为"+number+",不允许继续下发!!!");
                result.add(smap);
                return result;
            }
        }
        AuditSummary auditSummary = new AuditSummary();
        auditSummary.setSonFlowType(flowName);
        List<AuditSummary> auditSummaryList = auditSummaryDao.getAuditSummaryByProcessId(processId,flowName);
        Map<String, Object> formData = formDataService.getProcessData(processId);
        String declareTitle = formData.get("&title").toString();
        declareTitle = declareTitle.substring(0,declareTitle.length()-2)+"申报";
        String awardType = "";
        if (flowName.equals("创新组织奖派发流程")){
            flowName = "创新组织奖申报流程";
            awardType = "创新组织奖";
        }else if (flowName.equals("优秀专利奖派发流程")){
            flowName = "优秀专利奖申报流程";
            awardType = "优秀专利奖";
        }else if (flowName.equals("科学技术进步奖派发流程")){
            flowName = "科学技术进步奖申报流程";
            awardType = "科学技术进步奖";
        }
        formData.put("&title",declareTitle);
        formData.put("declareName",scode);

        ProcessInfo processInfo = processService.get(processId);
        String parentKey = processInfo.getKey();//主流程工单编号

        String processKey = "";
        if (auditSummaryList.size()>0){
            processKey = createDeclareKey(parentKey, auditSummaryList.size());
            auditSummary.setNum(Long.valueOf(auditSummaryList.size()+1));
        }else {
            auditSummary.setNum(1L);
            processKey = createDeclareKey(parentKey, 0);
        }
        Long newProcessId = null;
        try {
            newProcessId = processService.create(flowName, -1L, formData);
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        ProcessInfo sonProcessInfo = processService.get(newProcessId);
        sonProcessInfo.setKey(processKey);
        auditSummary.setProcessId(newProcessId);
        auditSummary.setpProcessId(processId);

        Staff s = userCenterService.getStaff(scode);
        auditSummary.setInterfaceApplicantPerson(scode);
        auditSummary.setInterfaceApplicantPersonName(s.getName());
        auditSummary.setAwardType(awardType);
        auditSummary.setProcessKey(processKey);
        auditSummary.setStatus("申报内容录入");
        auditSummary.setCreateTime(new Date());
        auditSummary.setShStatus("未审核");
        auditSummaryDao.save(auditSummary);
        smap.put("sname", s.getName());
        smap.put("scode", s.getCode());
        smap.put("sorg", s.getUserOrgs());
        smap.put("sdeptid", s.getDeptId());
        smap.put("smobile", s.getMobilePhone());
        smap.put("semail", s.getEmail());
        //奖项申报编号
        smap.put("processKey", processKey);
        //任务派发时间
        smap.put("createTime", sdf.format(new Date()));
        //奖项申报状态
        smap.put("status", "申报内容录入");
        //审核状态
        smap.put("shStatus", "未审核");
        //审核结果
        smap.put("shResult", "");
        smap.put("shShow", "0");
        smap.put("processIdSon", auditSummary.getProcessId().toString());
        smap.put("code","200");
        smap.put("message","下发成功!!!");
        result.add(smap);
        //为了回显组件
        formDataService.setProcessFieldValue(processId,"awardDeclareUser","1");
        //更新任务申报-第一层流程回显表格状态
        List<AuditSummary> auditSummaries = this.getAuditSummaryByProcessId(processInfo.getId());
        if (auditSummaries.size()>0){
            for (AuditSummary data : auditSummaries) {
                data.setStatus("评奖申报中");
                this.update(data);
            }
        }
        //流转日志--newProcessId新流程的流程id

        //将附件传递
        List<AwardTaskTable> materialByProcessId = awardTaskActionDao.getMaterialByProcessId(processId);
        if (materialByProcessId.size()>0){
            for (AwardTaskTable awardTaskTable : materialByProcessId) {
                AwardTaskTable awardTaskTable1 = new AwardTaskTable();
                awardTaskTable1.setAttachId(awardTaskTable.getAttachId());
                awardTaskTable1.setAttachmentName(awardTaskTable.getAttachmentName());
                awardTaskTable1.setFileLinkId(awardTaskTable.getFileLinkId());
                awardTaskTable1.setFileType(awardTaskTable.getFileType());
                awardTaskTable1.setProcessId(newProcessId);
                awardTaskTable1.setUploader(awardTaskTable.getUploader());
                awardTaskTable1.setUploaderLink(awardTaskTable.getUploaderLink());
                awardTaskTable1.setUploaderTime(awardTaskTable.getUploaderTime());
                awardTaskTable1.setType(awardTaskTable.getType());
                awardTaskActionDao.save(awardTaskTable1);
            }
        }
        ////派发流程日志
        //List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(processInfo.getId());
        ////申报流程日志
        //List<ProcessLog> logListSb = innovateMainInfoService.findProcessesLogs(newProcessId);
        ////将申报流程日志删除
        //if (logListSb.size()>0){
        //    for (ProcessLog log : logListSb) {
        //        processLogService.delete(log.getId());
        //    }
        //}
        ////将派发流程的日志添加给申报流程
        //if (logList.size()>0){
        //    for (ProcessLog log : logList) {
        //        log.setProcessInfo(sonProcessInfo);
        //        processLogService.update(log);
        //    }
        //}
        //添加一行日志
        ProcessLog processLog = new ProcessLog();
        processLog.setProcessInfo(sonProcessInfo);
        processLog.setTime(new Date());
        //当前处理人
        Staff currentStaff = userCenterService.getCurrentStaff();
        if (currentStaff!=null){
            processLog.setOperator(currentStaff.getCode());
        }
        processLog.setOpt(21L);
        processLog.setTaskName("接口人任务派发");
        processLog.setOptMsg("给申报人"+s.getName()+"("+s.getCode()+")发起奖项申报流程,奖项申报编号:"+processKey);
        processLogService.save(processLog);
        return result;
    }

    /**
     * 生成申报流程工单编号
     * @return
     */
    public String createDeclareKey(String processKey,int i) {
        StringBuilder nextSerial = new StringBuilder();
        nextSerial.append(processKey);
        nextSerial.append("-");
        String lastNUmber = String.valueOf(i);
        lastNUmber = String.valueOf(Integer.parseInt(lastNUmber)+1);
        int prefixLength = 3 - lastNUmber.length();
        if (prefixLength > 0) {
            for (int j = 0; j < prefixLength; j++) {
                nextSerial.append("0");
            }
        }
        nextSerial.append(lastNUmber);
        return nextSerial.toString();
    }

    public List<AuditSummary> getAuditSummaryBypProcessId(Long processId) {
        List<AuditSummary> list = auditSummaryDao.getAuditSummaryBypProcessId(processId);
        return list;
    }
    public List<AuditSummary> getAuditSummaryByProcessId(Long processId) {
        List<AuditSummary> list = auditSummaryDao.getAuditSummaryByProcessId(processId);
        return list;
    }

    public List<AuditSummary> getData(Long processId) {
        List<AuditSummary> list = auditSummaryDao.getData(processId);
        return list;
    }

    public Map<String,String> selectUserCity (String user){
        Map<String,String> map =new HashMap<String, String>();
        Staff staff;
        staff = userCenterService.getStaff(user);
        if (staff!=null) {
            if (StringUtils.isNotEmpty(staff.getProvince())) {
                if(StringUtils.isNotEmpty(staff.getRegion())){
                    map.put("dataa",staff.getRegion());
                    map.put("data",staff.getProvince());
                }else{
                    map.put("dataa","");
                    map.put("data",staff.getProvince());
                }
                //省分用户

            } else {
                map.put("dataa","");
                map.put("data","总部");
            }
        }

        return map;
    }
    public Map<String,String> yearApplication (String time,String year,String type){
        Map<String,String> map =new HashMap<String, String>();
        List<Map<String, Object>> list = awardConfigurationCityNumDao.getAwardConfigurationPatent(year+"年");

        if (list.size()>0){
            String patentdate = list.get(0).get("PATENT_DATE").toString();
            if ("1".equals(type)){

            try {
                Calendar bef = Calendar.getInstance();
                Calendar aft = Calendar.getInstance();


                bef.setTime(sdfNew.parse(time));
                aft.setTime(sdfNew.parse(patentdate));


                long countDay = calculateDaysDiff(bef, aft);
                if (sdfNew.parse(time).getTime()>sdfNew.parse(patentdate).getTime()){
                    map.put("code","500");
                    map.put("message",year+"年专利应用截止时间配置为:【"+patentdate+"】,专利应用起始时间请小于等于该时间");
                    return map;
                }
                // 计算相除的结果，并转换为double类型以便使用Math.ceil()
                double result = (double) countDay / 365;

                // 使用Math.ceil()向上取整
                // 使用Math.ceil()向上取整
                double roundedUp = Math.ceil(result);

                // 如果需要整数结果，可以强制转换为int
                int roundedUpInt = (int) roundedUp;
                if (countDay<730){
                    map.put("code","500");
                    map.put("message",year+"年专利应用截止时间配置为:【"+patentdate+"】,专利应用年限需大于等于2年");
                    return map;
                }
                int i = calculateYearsDiffUp(bef, aft);

                map.put("code","200");
                map.put("yearApplication",String.valueOf(roundedUpInt));
            } catch (ParseException e) {
                e.printStackTrace();
                map.put("code","500");
                map.put("message","请联系管理员");
            }
            }else if ("2".equals(type)){
                try{
                    Calendar bef = Calendar.getInstance();
                    Calendar aft = Calendar.getInstance();


                    bef.setTime(sdfNew.parse(time));
                    aft.setTime(sdfNew.parse(patentdate));
                    map.put("code","200");
                    if (sdfNew.parse(time).getTime()>=sdfNew.parse(patentdate).getTime()){
                        map.put("code","500");
                        map.put("message",year+"年专利应用截止时间配置为:【"+patentdate+"】,专利授权日需小于专利应用截止时间");
                        return map;
                    }
                }catch (ParseException e) {
                    e.printStackTrace();
                    map.put("code","500");
                    map.put("message","请联系管理员");
                }

            }else if ("3".equals(type)){

                try {
                    Calendar bef = Calendar.getInstance();
                    Calendar aft = Calendar.getInstance();


                    bef.setTime(sdfNew.parse(time));
                    aft.setTime(sdfNew.parse(patentdate));




                    long countDay = calculateDaysDiff(bef, aft);
                    if (countDay<=730){
                        map.put("code","500");
                        map.put("message",year+"年专利应用截止时间配置为:【"+patentdate+"】,专利申请日请小于该时间两年以上");
                        return map;
                    }
                    // 计算相除的结果，并转换为double类型以便使用Math.ceil()
                    double result = (double) countDay / 365;

                    // 使用Math.ceil()向上取整
                    // 使用Math.ceil()向上取整
                    double roundedUp = Math.ceil(result);

                    // 如果需要整数结果，可以强制转换为int
                    int roundedUpInt = (int) roundedUp;
                    int i = calculateYearsDiffUp(bef, aft);

                    map.put("code","200");
                    map.put("yearApplication",String.valueOf(roundedUpInt));
                } catch (ParseException e) {
                    e.printStackTrace();
                    map.put("code","500");
                    map.put("message","请联系管理员");
                }
            }
        }else {
            map.put("code","500");
            map.put("message","请先去菜单评奖配置"+year+"年专利截止时间");
        }
        return map;
    }




    public static void main(String[] args) {
        long numerator = 7; // 被除数
        int denominator = 7; // 除数

        // 计算相除的结果，并转换为double类型以便使用Math.ceil()
        double result = (double) numerator / denominator;

        // 使用Math.ceil()向上取整
        double roundedUp = Math.ceil(result);

        // 如果需要整数结果，可以强制转换为int
        int roundedUpInt = (int) roundedUp;

        // 输出结果
        System.out.println("相除并向上取整的结果（double）: " + roundedUp);
        System.out.println("相除并向上取整的结果（int）: " + roundedUpInt);
    }

    public static long calculateDaysDiff(Calendar startDate, Calendar endDate) {
        // 获取毫秒差异并转换为天数
        long diffInMillis = endDate.getTimeInMillis() - startDate.getTimeInMillis();
        return diffInMillis / (1000 * 60 * 60 * 24); // 毫秒转天：1000毫秒/秒 * 60秒/分钟 * 60分钟/小时 * 24小时/天
    }

    public static int calculateYearsDiffUp(Calendar startDate, Calendar endDate) {
        // 计算完整年数
        int fullYears = endDate.get(Calendar.YEAR) - startDate.get(Calendar.YEAR);
        if (startDate.getTime()==endDate.getTime()){
            return fullYears;
        }
        // 如果结束日期早于开始日期的同一年份日期，则年份差需要减1
        // 然后向上取整，即如果月份或日期不同，则年份差至少为1
        if (endDate.get(Calendar.MONTH) < startDate.get(Calendar.MONTH) ||
                (endDate.get(Calendar.MONTH) == startDate.get(Calendar.MONTH) &&
                        endDate.get(Calendar.DAY_OF_MONTH) < startDate.get(Calendar.DAY_OF_MONTH))||
                (endDate.get(Calendar.MONTH) == startDate.get(Calendar.MONTH) &&
                endDate.get(Calendar.DAY_OF_MONTH) == startDate.get(Calendar.DAY_OF_MONTH))) {
            fullYears--;
        }
        // 因为要求向上取整，如果月份或日期不同，fullYears已经是负数或0的情况下，直接返回1
        // 否则返回fullYears的绝对值（因为fullYears此时已经是正数或0）加1（向上取整）
        return Math.max(1, Math.abs(fullYears) + (fullYears >= 0 ? 1 : 0));
    }

    public Page query(int pageNo, int pageSize, Map<String, String> params) {



        Page<HashMap<String, Object>> workloadReport = auditSummaryDao.query(params, pageNo, pageSize);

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
                //项目实际完成时间
                ProjectScheduleManage projectScheduleManage = this.getProjectData(Long.valueOf(processId));
                map.put("realEndTime", null);
                if (projectScheduleManage!=null){
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                    if (projectScheduleManage.getAntualEndDate()!=null){
                        map.put("realEndTime", dateFormat.format(projectScheduleManage.getAntualEndDate()));
                    }
                }
            }
        }
        return workloadReport;
    }

    public Page queryAwardDeclareCollectTable(int pageNo, int pageSize, Map<String, String> params) {
        Page<HashMap<String, Object>> workloadReport = auditSummaryDao.queryAwardDeclareCollectTable(params, pageNo, pageSize);
        List<HashMap<String, Object>> data = workloadReport.getData();
        for (HashMap<String, Object> datum : data) {
            String person = (String) datum.get("INTERFACE_APPLICANT_PERSON");
            Staff staff = userCenterService.getStaff(person);
            if (staff!=null){
                datum.put("DEPT",staff.getUserOrgs());
            }
        }
        return workloadReport;
    }
    public Page queryScienceCollectTable(int pageNo, int pageSize, Map<String, String> params) {
        Page<HashMap<String, Object>> workloadReport = auditSummaryDao.queryScienceCollectTable(params, pageNo, pageSize);
        List<HashMap<String, Object>> data = workloadReport.getData();
        for (HashMap<String, Object> datum : data) {
            String person = (String) datum.get("INTERFACE_APPLICANT_PERSON");
            Staff staff = userCenterService.getStaff(person);
            if (staff!=null){
                datum.put("DEPT",staff.getUserOrgs());
            }
        }
        return workloadReport;
    }
    public Page queryPatentCollectTable(int pageNo, int pageSize, Map<String, String> params) {
        Page<HashMap<String, Object>> workloadReport = auditSummaryDao.queryPatentCollectTable(params, pageNo, pageSize);
        List<HashMap<String, Object>> data = workloadReport.getData();
        for (HashMap<String, Object> datum : data) {
            String person = (String) datum.get("INTERFACE_APPLICANT_PERSON");
            Staff staff = userCenterService.getStaff(person);
            if (staff!=null){
                datum.put("DEPT",staff.getUserOrgs());
            }
        }
        return workloadReport;
    }
    public Page queryInnovateCollectTable(int pageNo, int pageSize, Map<String, String> params) {
        Page<HashMap<String, Object>> workloadReport = auditSummaryDao.queryInnovateCollectTable(params, pageNo, pageSize);
        List<HashMap<String, Object>> data = workloadReport.getData();
        for (HashMap<String, Object> datum : data) {
            String person = (String) datum.get("INTERFACE_APPLICANT_PERSON");
            Staff staff = userCenterService.getStaff(person);
            if (staff!=null){
                datum.put("DEPT",staff.getUserOrgs());
            }
        }
        return workloadReport;
    }


    public List<Map<String, Object>> getFileSelect() {
        List<Map<String, Object>> provinces =  auditSummaryDao.getFileSelect();
            List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();

            if (provinces != null) {
                for (Map<String, Object> map : provinces) {
                    Map<String, Object> dv = new HashMap<String, Object>();
                    String province = (String) map.get("ACCOUNT_NAME");
                    dv.put("id", province);
                    dv.put("name", province);
                    result.add(dv);
                }
            }
            return result;


    }

    public ProjectScheduleManage getProjectData(Long cx_processId){
        return auditSummaryDao.getProjectData(cx_processId);
    }
}
