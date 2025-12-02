package com.ultra.uflow.extend.innovatev4.achieveChangePlan.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.dao.AchieveChangeInfoDao;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.dao.InnovativeProductInfoDao;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.dao.TStaffArrangementDao;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.dao.TWorkScheduleDao;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.model.AchieveChangeInfo;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.model.InnovativeProductInfo;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.model.TStaffArrangement;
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
public class InnovativeProductInfoService extends BaseService<InnovativeProductInfo> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private InnovativeProductInfoDao innovativeProductInfoDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private TStaffArrangementDao tStaffArrangementDao;
    @Autowired
    private TWorkScheduleDao tWorkScheduleDao;
    @Override
    protected BaseDao<InnovativeProductInfo> getDao() {
        return innovativeProductInfoDao;
    }

    public Map<String, Object> TStaffAwardPreliminary(String id) {
        Map<String, Object> stringObjectMap = innovativeProductInfoDao.queryAwardPreliminary(id);
        List<TStaffArrangement> tStaffArrangements = tStaffArrangementDao.listCostDetails(id);
        List<TWorkSchedule> tWorkSchedules = tWorkScheduleDao.listTWork(id);
        stringObjectMap.put("User",tStaffArrangements);
        stringObjectMap.put("TWorkSchedule",tWorkSchedules);
        return stringObjectMap;
    }
}
