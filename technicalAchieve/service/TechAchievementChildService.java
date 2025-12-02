package com.ultra.uflow.extend.innovatev4.technicalAchieve.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.technicalAchieve.dao.TechAchievementChildDao;
import com.ultra.uflow.extend.innovatev4.technicalAchieve.model.TechAchievementChild;
import com.ultra.uflow.extend.innovatev4.workloadreport.dao.WorkloadChildDao;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.WorkloadChildInfo;
import org.apache.log4j.Logger;
import org.hibernate.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author lsl
 * @date 2024-04-16
 * 科技成果清单子表业务类
 */
@Service
@Transactional
public class TechAchievementChildService extends BaseService<TechAchievementChild>{

	@Autowired
    private TechAchievementChildDao techAchievementChildDao;

	
	private Logger logger = Logger.getLogger(TechAchievementChildService.class);
	
	@Override
	protected BaseDao<TechAchievementChild> getDao() {
		return techAchievementChildDao;
	}

	/**
	 * 通过科技成果清单主表ID查询子业务数据
	 * @param tecId
	 * @return
	 */
	public List<TechAchievementChild> findChild(Long tecId) {
		return techAchievementChildDao.findChild(tecId);
	}
	/**
	 * 通过条件查询子数据
	 * @param email
	 * @return
	 */
	public List<TechAchievementChild> findChildByCondition(Long tecId,String email) {
		return techAchievementChildDao.findChildByCondition(tecId,email);
	}

	}
