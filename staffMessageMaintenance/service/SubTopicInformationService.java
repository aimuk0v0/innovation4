package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.SubTopicInformationDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SubTopicInformation;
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
public class SubTopicInformationService extends BaseService<SubTopicInformation> {

    @Autowired
    private SubTopicInformationDao subTopicInformationDao;

    @Override
    protected BaseDao<SubTopicInformation> getDao() {
        return subTopicInformationDao;
    }

    public List<SubTopicInformation> getByProjectInformationId(Long projectInformationId) {
        return subTopicInformationDao.getByProjectInformationId(projectInformationId);
    }

    public void deleteOldData(Long processId) {
        subTopicInformationDao.deleteOldData(processId);
    }

    public List<SubTopicInformation> getByProjectInformationIdCodeName(Long projectInformationId,String subProjectCode,String topicName) {
        List<SubTopicInformation> list = subTopicInformationDao.getByProjectInformationIdCodeName(projectInformationId, subProjectCode, topicName);
        return list;
    }
}
