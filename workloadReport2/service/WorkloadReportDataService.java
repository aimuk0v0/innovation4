package com.ultra.uflow.extend.innovatev4.workloadReport2.service;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.workloadReport2.dao.WorkloadReportCreateLogDao;
import com.ultra.uflow.extend.innovatev4.workloadReport2.dao.WorkloadReportDataDao;
import com.ultra.uflow.extend.innovatev4.workloadReport2.model.WorkloadReportCreateLog;
import com.ultra.uflow.extend.innovatev4.workloadReport2.model.WorkloadReportData;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * @author lsl
 */
@Service
@Transactional
public class WorkloadReportDataService extends BaseService<WorkloadReportData> {

    private final Logger logger = Logger.getLogger(WorkloadReportDataService.class);
    @Autowired
    private WorkloadReportDataDao workloadReportDataDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private InnovateBudgetInfoService innovateBudgetInfoService;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private FlowService flowService;
    @Autowired
    private WorkloadReportCreateLogDao workloadReportCreateLogDao;

    @Override
    protected BaseDao<WorkloadReportData> getDao() {
        return workloadReportDataDao;
    }

    /**
     * 查询最大的页面id
     *
     * @return
     */
    public Long getPageId() {
        Long pageId = 1L;
        WorkloadReportData workloadReportData = workloadReportDataDao.getPageId();
        if (workloadReportData == null) {
            return pageId;
        } else {
            pageId = workloadReportData.getPageId() + 1;
        }
        return pageId;

    }

    /**
     * 通过页面id和研发项目编码查询导入数据
     *
     * @param pageId
     * @param code
     * @return
     */
    public List<WorkloadReportData> getDataByPageIdAndCode(Long pageId, String code) {
        return workloadReportDataDao.getDataByPageIdAndCode(pageId, code);
    }

    /**
     * 通过页面id查询所有的数据
     *
     * @param pageId
     * @param
     * @return
     */
    public List<WorkloadReportData> getDataByPageId(Long pageId) {
        return workloadReportDataDao.getDataByPageId(pageId);
    }

    /**
     * 批量发起工作量上报
     *
     * @param pageId
     * @return
     */
    public Map<String, Object> createWorkLoadAll(Long pageId) {
        //只能发起100条每次
        List<WorkloadReportData> dataList = this.getDataByPageId(pageId);
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        int num = 0;
        for (WorkloadReportData workloadReportData : dataList) {
            if (num >= 100) {
                logger.info("下发工作量任务已经到达100,停止下发!!!!!!!!!!!!");
                hashMap.put("code", "200");
                hashMap.put("result", "success");
                hashMap.put("message", "成功发起" + num + "条工作量上报任务!");
                return hashMap;
            }
            String projectCode = workloadReportData.getProjectCode();
            String planLabour = workloadReportData.getPlanLabour();
            String residue = workloadReportData.getResidue();
            Date date = new Date();
            //得到日历的实例
            Calendar calendar = Calendar.getInstance();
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
            List<Map<Object, Object>> maps = this.queryWorkLoadManCostByKeyAndMonth(projectCode, monthReport);
            if (maps.size() > 0) {
                logger.info("项目编号为:"+projectCode+",在"+monthReport+"已经发起,不进行工作量下发任务");
                continue;
            }
            String processName = "工作量上报流程";
            Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
            logger.info("创建" + processName + "任务开始");
            InnovativeInfo info = innovateBudgetInfoService.findInfoByKey(projectCode);
            ProcessInfo processInfo = processService.get(info.getProcessId());
            Map<String, Object> formData = new HashMap<String, Object>();
            formData.put("projectProcssId", String.valueOf(info.getProcessId()));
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
            formData.put("reqUser", info.getCreator());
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
            formData.put("reportMonth", monthReport);
            formData.put("manCostTotal", planLabour);
            formData.put("manCostResidue", residue);

            try {
                Staff staff = userCenterService.getStaff(processInfo.getCreator());
                if (staff != null) {
                    Long aLong = processService.create(flowId, null, formData, staff.getCode());
                    logger.info("工作量流程id======================" + aLong);
                    WorkloadReportCreateLog workloadReportCreateLog = new WorkloadReportCreateLog();
                    workloadReportCreateLog.setPageId(pageId);
                    workloadReportCreateLog.setWorkloadProcessId(aLong);
                    workloadReportCreateLog.setInnovateProcessId(info.getProcessId());
                    workloadReportCreateLog.setCxProjectCode(projectCode);
                    Staff currentStaff = userCenterService.getCurrentStaff();
                    workloadReportCreateLog.setCreator(currentStaff.getCode());
                    workloadReportCreateLog.setCreate(new Date());
                    workloadReportCreateLog.setCreatorName(currentStaff.getName());
                    workloadReportCreateLogDao.save(workloadReportCreateLog);
                    num++;
                }
            } catch (NotLoginException e) {
                hashMap.put("code", "500");
                hashMap.put("result", "fail");
                hashMap.put("message", "发起失败");
                e.printStackTrace();
                return hashMap;
            }
        }
        hashMap.put("code", "200");
        hashMap.put("result", "success");
        hashMap.put("message", "成功发起" + num + "条工作量上报任务!");
        return hashMap;
    }

    public List<Map<Object, Object>> queryWorkLoadManCostByKeyAndMonth(String key, String month) {
        return workloadReportDataDao.queryWorkLoadManCostByKeyAndMonth(key, month);
    }
}
