package com.ultra.uflow.extend.innovatev4.innovateproject.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;

import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateChildInfo;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description: 类名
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
 * 2022年 06 月 09日   22:13         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Repository
public class InnovateChildInfoDao   extends HibernateBaseDao<InnovateChildInfo> {
    //根据流程id 查询业务信息
    public InnovateChildInfo findInnovateInfoByProcessId(Long processId) {
        String hql = "from InnovateChildInfo s where s.processId = ?";
        @SuppressWarnings("unchecked")
        List<InnovateChildInfo> list = this.getHibernateTemplate().find(hql, processId);
        return list.isEmpty() ? null : list.get(0);

    }

    /**
     * 通过流程ID查询主要成员记录
     * @param primaryProcessId
     * @return
     */
    @SuppressWarnings("unchecked")
    public List<InnovateChildInfo> findMemebersByProcess(Long primaryProcessId) {
        String hql = " from InnovateChildInfo t where t.primaryProcessId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, primaryProcessId);
        List<InnovateChildInfo> list = query.list();
        return list.isEmpty() ? null : list;
    }
    
}
