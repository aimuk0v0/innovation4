package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.ZgkAwardInformationDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ZgkAwardInformation;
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
public class ZgkAwardInformationService extends BaseService<ZgkAwardInformation> {

    @Autowired
    private ZgkAwardInformationDao zgkAwardInformationDao;

    @Override
    protected BaseDao<ZgkAwardInformation> getDao() {
        return zgkAwardInformationDao;
    }

    public List<ZgkAwardInformation> findZgkAwardInformationByProcess(Long processId) {
        List<ZgkAwardInformation> list = zgkAwardInformationDao.findZgkAwardInformationByProcess(processId);
        return list;
    }

    public void deleteOldData(Long processId) {
        zgkAwardInformationDao.deleteOldData(processId);
    }

    public List<ZgkAwardInformation> findByProcessProjectAwardName(Long processId,String projectName,String awardName) {
        List<ZgkAwardInformation> list = zgkAwardInformationDao.findByProcessProjectAwardName(processId, projectName, awardName);
        return list;
    }
}
