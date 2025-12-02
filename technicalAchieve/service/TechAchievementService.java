package com.ultra.uflow.extend.innovatev4.technicalAchieve.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.technicalAchieve.dao.TechAchievementDao;
import com.ultra.uflow.extend.innovatev4.technicalAchieve.model.TechAchievement;
import com.ultra.uflow.extend.innovatev4.technicalAchieve.model.TechAchievementChild;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * @author lsl
 * @date 2024-04-16
 * 科技成果清单主表业务查询
 */
@Service
@Transactional
public class TechAchievementService extends BaseService<TechAchievement> {

    @Autowired
    private TechAchievementDao techAchievementDao;
    @Autowired
    private TechAchievementChildService techAchievementChildService;


    private final Logger logger = Logger.getLogger(TechAchievementService.class);

    @Override
    protected BaseDao<TechAchievement> getDao() {
        return techAchievementDao;
    }

    /**
     * 查询成果集合
     *
     * @param
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Page<HashMap<String, Object>> getTechAchievementList(HashMap<String, Object> param, int pageNo, int pageSize, String pageType) {
        Page<HashMap<String, Object>> page = techAchievementDao.getTechAchievementList(param, pageNo, pageSize);
        return page;
    }

    /**
     * 综合查询下拉框集合
     *
     * @return
     */
    public Map<String, Object> getDataGroup() {
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        List<Map<String, Object>> dataGroup = techAchievementDao.getDataGroup();
        HashSet<String> years = new HashSet<String>();
        HashSet<String> company = new HashSet<String>();
        HashSet<String> big = new HashSet<String>();
        HashSet<String> small = new HashSet<String>();
        HashSet<String> land = new HashSet<String>();
        if (dataGroup.size() > 0) {
            for (Map<String, Object> map : dataGroup) {
                years.add(map.get("YEAR_") + "");
                company.add(map.get("RES_DEVE_UNIT") + "");
                big.add(map.get("ACHI_BROAD_HEADING") + "");
                small.add(map.get("ACHI_SUB_HEADING") + "");
                land.add(map.get("RES_DEVE_PROJECT_FEILD") + "");
            }
            TreeSet yearsTreeSet = new TreeSet();
            yearsTreeSet.addAll(years);
            hashMap.put("years", yearsTreeSet);
            hashMap.put("company", company);
            hashMap.put("big", big);
            hashMap.put("small", small);
            hashMap.put("land", land);
        }
        return hashMap;
    }


    public List<HashMap<String, Object>> exportAchievementApplys(Map<String, Object> params, Integer pageNo, Integer pageSize) {
        Page<HashMap<String, Object>> page = techAchievementDao.getTechAchievementList((HashMap<String, Object>) params, pageNo, pageSize);
        List<HashMap<String, Object>> data = page.getData();
        if (data.size()>0){
            for (HashMap<String, Object> map : data) {
                StringBuffer linkData = new StringBuffer();
                List<TechAchievementChild> childList = techAchievementChildService.findChild(Long.valueOf(map.get("ID_") + ""));
                if (childList.size()>0){
                    for (TechAchievementChild child : childList) {
                        linkData.append(child.getName()+"、");
                        linkData.append(child.getTelphone()+"、");
                        linkData.append(child.getEmail()+";");
                    }
                }
                map.put("LINKDATA", linkData);
            }
        }
        return data;
    }

}
