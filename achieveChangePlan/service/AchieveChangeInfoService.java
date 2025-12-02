package com.ultra.uflow.extend.innovatev4.achieveChangePlan.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.dao.AchieveChangeInfoDao;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.model.AchieveChangeInfo;
import com.ultra.uflow.extend.innovatev4.achievementBase.dao.AchieveMessageFileDao;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchieveMessageFile;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.TecAchieveConfigTable;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.Attach;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:评奖专家信息
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional
public class AchieveChangeInfoService extends BaseService<AchieveChangeInfo> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private AchieveChangeInfoDao achieveMessageFileDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FormDataService formDataService;
    @Override
    protected BaseDao<AchieveChangeInfo> getDao() {
        return achieveMessageFileDao;
    }



    /**
     * 查询数据字典数据
     * @param type
     * @return
     */
    public List<HashMap<String,List<String>>> getBaseDomainValueList(String type){
        List<HashMap<String, List<String>>> list = new ArrayList<HashMap<String, List<String>>>();
        List<String> values = achieveMessageFileDao.listDomainValues(type);

        // 每5个值分为一组
        int groupSize = 4;
        for (int i = 0; i < values.size(); i += groupSize) {
            HashMap<String, List<String>> map = new HashMap<String, List<String>>();
            List<String> group = new ArrayList<String>();

            // 获取当前组的5个值（或不足5个）
            int end = Math.min(i + groupSize, values.size());
            for (int j = i; j < end; j++) {
                group.add(values.get(j));
            }
            String key =  (i / groupSize + 1)+"";
            map.put(key, group);
            list.add(map);
        }
        return list;
    }

    /**
     * 查询成果
     * @param pageNo
     * @param pageSize
     * @param params
     * @return
     */
    public Page queryAchieve(int pageNo, int pageSize, Map<String, String> params) {
        Page<HashMap<String, Object>> workloadReport = achieveMessageFileDao.queryAchieve(params, pageNo, pageSize);

        return workloadReport;
    }

}
