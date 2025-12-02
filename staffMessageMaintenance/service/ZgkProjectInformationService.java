package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.ZgkProjectInformationDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ZgkProjectInformation;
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
public class ZgkProjectInformationService extends BaseService<ZgkProjectInformation> {

    @Autowired
    private ZgkProjectInformationDao zgkProjectInformationDao;

    @Override
    protected BaseDao<ZgkProjectInformation> getDao() {
        return zgkProjectInformationDao;
    }

    public List<ZgkProjectInformation> findZgkProjectInformationByProcess(Long processId) {
        List<ZgkProjectInformation> list = zgkProjectInformationDao.findZgkProjectInformationByProcess(processId);
        return list;
    }

    public void deleteOldData(Long processId) {
        zgkProjectInformationDao.deleteOldData(processId);
    }

    public List<ZgkProjectInformation> findZgkProjectInformationByTitle(String projectName) {
        List<ZgkProjectInformation> list = zgkProjectInformationDao.findZgkProjectInformationByTitle(projectName);
        return list;
    }

    public List<ZgkProjectInformation> findByTitleProcessId(String projectName,Long processId) {
        List<ZgkProjectInformation> list = zgkProjectInformationDao.findByTitleProcessId(projectName,processId);
        return list;
    }

}
