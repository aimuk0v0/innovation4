package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SubTopicInformation;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
@Repository
public class SubTopicInformationDao extends HibernateBaseDao<SubTopicInformation> {

    public List<SubTopicInformation> getByProjectInformationId(Long projectInformationId) {
        String hql = " from SubTopicInformation t where t.projectInformationId = ? order by t.number";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, projectInformationId);
        List<SubTopicInformation> list = query.list();
        return list.isEmpty() ? null : list;
    }

    public void deleteOldData(Long processId) {
        String sql = " delete from sub_topic_information t where t.project_information_id in (select id from zgk_project_information where process_id = ?) ";
        Query query = getSession().createSQLQuery(sql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }

    public List<SubTopicInformation> getByProjectInformationIdCodeName(Long projectInformationId,String subProjectCode,String topicName) {
        String hql = " from SubTopicInformation t where t.projectInformationId = ? and subProjectCode = ? and topicName = ? order by t.number";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, projectInformationId);
        query.setParameter(1, subProjectCode);
        query.setParameter(2, topicName);
        List<SubTopicInformation> list = query.list();
        return list.isEmpty() ? null : list;
    }
}
