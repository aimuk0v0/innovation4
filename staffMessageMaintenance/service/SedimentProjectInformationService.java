package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.SedimentProjectInformationDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SedimentProjectInformation;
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
public class SedimentProjectInformationService extends BaseService<SedimentProjectInformation> {

    @Autowired
    private SedimentProjectInformationDao sedimentProjectInformationDao;

    @Override
    protected BaseDao<SedimentProjectInformation> getDao() {
        return sedimentProjectInformationDao;
    }

    public List<SedimentProjectInformation> getSedimentProjectInformationList(String staffCode) {
        List<SedimentProjectInformation> list = sedimentProjectInformationDao.getSedimentProjectInformationList(staffCode);
        return list;
    }

    public List<SedimentProjectInformation> findByTitleProcessId(String projectName,String staffCode) {
        List<SedimentProjectInformation> list = sedimentProjectInformationDao.findByTitleProcessId(projectName, staffCode);
        return list;
    }

    public List<SedimentProjectInformation> findSubNotNull() {
        List<SedimentProjectInformation> list = sedimentProjectInformationDao.findSubNotNull();
        return list;
    }
}
