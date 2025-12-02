package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.ProcessSelectedExpertDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ProcessSelectedExpert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
@Service
@Transactional
public class ProcessSelectedExpertService extends BaseService<ProcessSelectedExpert> {

    @Autowired
    private ProcessSelectedExpertDao processSelectedExpertDao;

    @Override
    protected BaseDao<ProcessSelectedExpert> getDao() {
        return processSelectedExpertDao;
    }

    public List<Map<String, Object>> getExpertsByProcessId(Long processId) {
        List<Map<String, Object>> mapList = processSelectedExpertDao.getExpertsByProcessId(processId);
        return mapList;
    }

    public List<ProcessSelectedExpert> findProcessSelectedExpertByProcess(Long processId) {
        List<ProcessSelectedExpert> list = processSelectedExpertDao.findProcessSelectedExpertByProcess(processId);
        return list;
    }

    public void deleteExpertByProcessId(Long processId) {
        processSelectedExpertDao.deleteExpertByProcessId(processId);
    }
}
