package com.ultra.uflow.extend.innovatev4.achieveChangePlan.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.dao.AchieveChangeInfoDao;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.dao.TWorkScheduleDao;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.model.AchieveChangeInfo;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.model.TWorkSchedule;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:评奖专家信息
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional
public class TWorkScheduleService extends BaseService<TWorkSchedule> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private TWorkScheduleDao tWorkScheduleDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FormDataService formDataService;
    @Override
    protected BaseDao<TWorkSchedule> getDao() {
        return tWorkScheduleDao;
    }

}
