package com.ultra.uflow.extend.innovatev4.innovateproject.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateStudyPersonDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateStudyPerson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(propagation = Propagation.REQUIRED)
public class InnovateStudyPersonService extends BaseService<InnovateStudyPerson> {

    @Autowired
    private InnovateStudyPersonDao innovateStudyPersonDao;

    @Override
    protected BaseDao<InnovateStudyPerson> getDao() {
        return innovateStudyPersonDao;
    }

    public List<InnovateStudyPerson> getByprocessId(long processId) {
        return innovateStudyPersonDao.getByprocessId(processId);
    }

    public void deleteByprocessId(Long processId){
        innovateStudyPersonDao.deleteByprocessId(processId);
    }
}
