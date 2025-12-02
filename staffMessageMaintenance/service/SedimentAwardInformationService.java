package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.SedimentAwardInformationDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SedimentAwardInformation;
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
public class SedimentAwardInformationService extends BaseService<SedimentAwardInformation> {

    @Autowired
    private SedimentAwardInformationDao sedimentAwardInformationDao;

    @Override
    protected BaseDao<SedimentAwardInformation> getDao() {
        return sedimentAwardInformationDao;
    }

    public List<SedimentAwardInformation> getSedimentAwardInformationList(String staffCode) {
        List<SedimentAwardInformation> list = sedimentAwardInformationDao.getSedimentAwardInformationList(staffCode);
        return list;
    }

    public List<SedimentAwardInformation> getByStaffCodeProjectAwardName(String staffCode,String projectName,String awardName) {
        List<SedimentAwardInformation> list = sedimentAwardInformationDao.getByStaffCodeProjectAwardName(staffCode, projectName, awardName);
        return list;
    }
}
