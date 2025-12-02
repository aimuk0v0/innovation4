package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.ZgkInventionPatentDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ZgkInventionPatent;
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
public class ZgkInventionPatentService extends BaseService<ZgkInventionPatent> {

    @Autowired
    private ZgkInventionPatentDao zgkInventionPatentDao;

    @Override
    protected BaseDao<ZgkInventionPatent> getDao() {
        return zgkInventionPatentDao;
    }

    public List<ZgkInventionPatent> findZgkInventionPatentByProcess(Long processId) {
        List<ZgkInventionPatent> list = zgkInventionPatentDao.findZgkInventionPatentByProcess(processId);
        return list;
    }

    public void deleteOldData(Long processId) {
        zgkInventionPatentDao.deleteOldData(processId);
    }

    public List<ZgkInventionPatent> findByProcessIdTitle(Long processId,String projectTitle) {
        List<ZgkInventionPatent> list = zgkInventionPatentDao.findByProcessIdTitle(processId, projectTitle);
        return list;
    }
}
