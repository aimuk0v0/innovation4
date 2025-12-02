package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AuditSummaryDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardConfigurationCityNumDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.TaskCheckTableDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.TaskCheckTable;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:接口人审核组件表
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional
public class TaskCheckTableService extends BaseService<TaskCheckTable> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");

    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private TaskCheckTableDao taskCheckTableDao;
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
    @Override
    protected BaseDao<TaskCheckTable> getDao() {
        return taskCheckTableDao;
    }

    public List<TaskCheckTable> getTaskCheckTable(Long processId,String type) {
        return taskCheckTableDao.getTaskCheckTable(processId,type);
    }

    public List<TaskCheckTable> getTaskCheckTableByResult(Long processId,String result) {
        return taskCheckTableDao.getTaskCheckTableByResult(processId,result);
    }

    public void save(ProcessInfo processInfo, JSONArray list, String type) {
        for (int i = 0; i < list.size(); i++) {
            JSONObject map = list.getJSONObject(i);
            String contentType = map.get("contentType").toString();
            String autidResult = map.get("autidResult").toString();
            String autidExplain = map.get("autidExplain").toString();
            String orderNumber = map.get("orderNumber").toString();
            TaskCheckTable taskCheckTable = new TaskCheckTable();
            taskCheckTable.setProcessId(processInfo.getId());
            taskCheckTable.setOrderNumber(Long.valueOf(orderNumber));
            taskCheckTable.setContentType(contentType);
            taskCheckTable.setAutidExplain(autidExplain);
            taskCheckTable.setAutidResult(autidResult);
            taskCheckTable.setType(type);
            taskCheckTableDao.save(taskCheckTable);
        }
    }

}
