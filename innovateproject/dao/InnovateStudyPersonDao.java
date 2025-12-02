package com.ultra.uflow.extend.innovatev4.innovateproject.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateStudyPerson;
import org.hibernate.SQLQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class InnovateStudyPersonDao extends HibernateBaseDao<InnovateStudyPerson> {

    /**
     * 根据流程id 查询所有数据
     * @param processId
     * @return
     */
    public List<InnovateStudyPerson> getByprocessId(long processId) {
        String sql = "select * from innovate_study_person t where t.process_id= ?";
        logger.info("根据流程id查询研发人员信息sql：" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(InnovateStudyPerson.class);
        sqlQuery.setParameter(0, processId);
        List<InnovateStudyPerson> list = sqlQuery.list();
        return list;
    }

    /**
     * 根据processid 删除数据
     * @param
     */
    public void deleteByprocessId(Long processId) {
        String sql = "delete from innovate_study_person t where t.process_id= ? ";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql);
        sqlQuery.setParameter(0, processId);
        sqlQuery.executeUpdate();
    }
}
