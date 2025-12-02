package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.SedimentTopicInformationDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SedimentSubtopicInformation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
@Service
@Transactional
public class SedimentTopicInformationDaoService extends BaseService<SedimentSubtopicInformation> {

    @Autowired
    private SedimentTopicInformationDao sedimentTopicInformationDao;

    @Override
    protected BaseDao<SedimentSubtopicInformation> getDao() {
        return sedimentTopicInformationDao;
    }

    public List<SedimentSubtopicInformation> getByProjectInformationId(Long projectInformationId) {
        return sedimentTopicInformationDao.getByProjectInformationId(projectInformationId);
    }
}
