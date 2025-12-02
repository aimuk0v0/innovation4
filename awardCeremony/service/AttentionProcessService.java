package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.dao.AttentionProcessDao;
import com.ultra.uflow.core.process.model.AttentionProcess;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.*;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AchieveOutput;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.ScienceProjectRateListTable;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.dao.ProcessAttachDao;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;


/**
 * @author lsl
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class AttentionProcessService extends BaseService<AttentionProcess> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");

    @Autowired
    private AttentionProcessDao attentionProcessDao;

    @Autowired
    private ProcessService processService;

    @Autowired
    private UserCenterService userCenterService;

    @Override
    protected BaseDao<AttentionProcess> getDao() {
        return attentionProcessDao;
    }

    public void addData(Long processId,String users) throws NotLoginException {
        //先删除当前流程的待阅人
        attentionProcessDao.deleteAttention(processId);
        //添加数据
        if (StringUtils.isNotEmpty(users)){
            String[] split = users.split(",");
            for (String user : split) {
                ProcessInfo processInfo = processService.get(processId);
                AttentionProcess ap = new AttentionProcess();
                String from = getCurrentStaffAccount();
                ap.setProcessInfo(processInfo);
                ap.setAttention(user);
                ap.setIsread("N");
                ap.setFrom(from);
                ap.setMessage("");
                attentionProcessDao.save(ap);
            }
        }

    }


}
