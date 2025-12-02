package com.ultra.uflow.extend.innovatev4.technicalAchieve.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.technicalAchieve.dao.TechAchievementConfigDao;
import com.ultra.uflow.extend.innovatev4.technicalAchieve.model.TechAchievementConfig;
import com.ultra.uflow.extend.innovatev4.workloadreport.dao.WorkloadChildDao;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.InnovateWorkloadReport;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.WorkloadChildInfo;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
/**
 * @author lsl
 * @date 2024-04-16
 * 科技成果清单配置业务
 */
@Service
@Transactional
public class TechAchievementConfigService extends BaseService<TechAchievementConfig>{

	@Autowired
    private TechAchievementConfigDao techAchievementConfigDao;

	
	private Logger logger = Logger.getLogger(TechAchievementConfigService.class);
	
	@Override
	protected BaseDao<TechAchievementConfig> getDao() {
		return techAchievementConfigDao;
	}

	/**
	 * 查询配置人
	 * @param type
	 * @return
	 */
	public List<TechAchievementConfig> getConfigPerson(String type) {
		return techAchievementConfigDao.getConfigPerson(type);
	}
	}
