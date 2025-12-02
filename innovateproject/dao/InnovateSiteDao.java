package com.ultra.uflow.extend.innovatev4.innovateproject.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateProblem;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateSite;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description: 站址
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
 * 2025年 08 月 06日   22:17         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Repository
public class InnovateSiteDao extends HibernateBaseDao<InnovateSite> {


    public List<InnovateSite> getDataByProcessId(Long processId) {
        Query query = this.getSession().createQuery("from InnovateSite t where t.processId=?  and delStatus='1' order by t.id_")
                .setParameter(0, processId);
        List<InnovateSite> list = query.list();
        return list;
    }

    public void deleteOldData(Long processId) {
        String hql = " delete from InnovateSite t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }

    public List<InnovateSite> getDataByProcessIdAll(Long processId) {
        Query query = this.getSession().createQuery("from InnovateSite t where t.processId=?  order by t.id_")
                .setParameter(0, processId);
        List<InnovateSite> list = query.list();
        return list;
    }

    public InnovateSite getDataByProcessId(Long processId,Long cxProcessId,Long siteId) {
        Query query = this.getSession().createQuery("from InnovateSite t where  t.processId=? and t.cxProcessId=?  and delStatus='1'  and siteId =? order by t.id_")
                .setParameter(0, processId)
                .setParameter(1, cxProcessId)
                .setParameter(2, siteId);
        List<InnovateSite> list = query.list();
        return list.size()>0? list.get(0):null;
    }
}
