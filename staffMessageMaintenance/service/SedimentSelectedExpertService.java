package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.SedimentSelectedExpertDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SedimentSelectedExpert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
@Service
@Transactional
public class SedimentSelectedExpertService extends BaseService<SedimentSelectedExpert> {

    @Autowired
    private SedimentSelectedExpertDao sedimentSelectedExpertDao;

    @Override
    protected BaseDao<SedimentSelectedExpert> getDao() {
        return sedimentSelectedExpertDao;
    }
}
