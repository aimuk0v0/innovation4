package com.ultra.uflow.extend.innovatev4.achievementBase.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.achievementBase.dao.AchieveBaseMessageInfoDao;
import com.ultra.uflow.extend.innovatev4.achievementBase.dao.InnovateAchieveTableDao;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchieveBaseMessageInfo;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchievementStatistics;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateAchieveTable;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateProjectAchieve;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardConfigurationCityNumDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.apache.cxf.jaxrs.client.Client;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * <p>
 * Description:专利发明人
 * </p>
 *
 * @author lsl
 *
 */
@Service
@Transactional
public class InnovateAchieveTableService extends BaseService<InnovateAchieveTable> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");

    @Autowired
    private InnovateAchieveTableDao innovateAchieveTableDao;

    @Override
    protected BaseDao<InnovateAchieveTable> getDao() {
        return innovateAchieveTableDao;
    }

    public InnovateAchieveTable findMainInfoByProcessId(Long processId) {
        return innovateAchieveTableDao.findMainInfoByProcessId(processId);

    }

    public InnovateAchieveTable getDataOneOrder(String key) {
        return innovateAchieveTableDao.getDataOneOrder(key);
    }

    public InnovateAchieveTable findMainInfoByCxProcessID(Long processId) {
        return innovateAchieveTableDao.findMainInfoByCxProcessID(processId);

    }

    public List<Map<String,Object>> queryOrgZbById(String id) {
        return innovateAchieveTableDao.queryOrgZbById(id);
    }

    public InnovateAchieveTable findInfoByKey(String key) {
        return innovateAchieveTableDao.findInfoByKey(key);
    }

    public List<AchievementStatistics> findMainInfoByProcessId(String  cxKey) {
        return innovateAchieveTableDao.getNewestThresholdValueFile(cxKey);
    }
    public List<Map<String, String>> researchCompanyVale() {
        return innovateAchieveTableDao.researchCompanyVale();
    }

}
