package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.SedimentInventionPatentDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SedimentInventionPatent;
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
public class SedimentInventionPatentService extends BaseService<SedimentInventionPatent> {

    @Autowired
    private SedimentInventionPatentDao sedimentInventionPatentDao;

    @Override
    protected BaseDao<SedimentInventionPatent> getDao() {
        return sedimentInventionPatentDao;
    }

    public List<SedimentInventionPatent> getSedimentInventionPatentList(String staffCode) {
        List<SedimentInventionPatent> list = sedimentInventionPatentDao.getSedimentInventionPatentList(staffCode);
        return list;
    }

    public List<SedimentInventionPatent> getByStaffCodeTitle(String staffCode,String projectTitle) {
        List<SedimentInventionPatent> list = sedimentInventionPatentDao.getByStaffCodeTitle(staffCode, projectTitle);
        return list;
    }
}
