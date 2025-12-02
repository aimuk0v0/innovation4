package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardDeclarePerson;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:奖项申报接口人
 * </p>
 *
 * @author liZhiRong
 */
@Repository
public class AwardDeclarePersonDao extends HibernateBaseDao<AwardDeclarePerson> {

    public ProcessInfo findNewProcessInfo(String processKey) {
        String hql = "from ProcessInfo t where t.pdName='评奖任务申报流程' and t.key!=? order by t.create desc";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processKey);
        List<ProcessInfo> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }
}
