package com.ultra.uflow.extend.innovatev4.innovateproject.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateProblem;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description: 课题
 * </p>
 *
 * @author LiuSL
 *
 *
 * <p>
 * History:
 * <p>
 * Date                         Author            Description
 * ---------------------------------------------------------------------------------
 * 2022年 05 月 20日   22:17         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Repository
public class InnovateProblemDao extends HibernateBaseDao<InnovateProblem> {


    public List<InnovateProblem> getDataByProcessId(Long processId) {
        Query query = this.getSession().createQuery("from InnovateProblem t where t.processId=?   order by t.id_")
                .setParameter(0, processId);
        List<InnovateProblem> list = query.list();
        return list;
    }

    public void deleteOldData(Long processId) {
        String hql = " delete from InnovateProblem t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }
}
