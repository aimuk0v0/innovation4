package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardTaskAttach;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.DataCompareAttach;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author lizhancheng
 * @date 2024 11 15 上午 11:00
 */
@Repository
public class AwardTaskDeclareDao extends HibernateBaseDao<AwardTaskAttach> {
    public AwardTaskAttach getFileByAttachId(Long attachId) {
        Query query = this.getSession().createQuery("from AwardTaskAttach t where t.attachId_=? ").setParameter(0, attachId);
        List<AwardTaskAttach> list = query.list();
        return list.size() == 0 ? null : list.get(0);
    }

    public List<AwardTaskAttach> getFileByFileLinKId(String fileLinKId) {
        Query query = this.getSession().createQuery("from AwardTaskAttach t where t.states_='1' and t.fileName_=? order by t.createTime_").setParameter(0, fileLinKId);
        List<AwardTaskAttach> list = query.list();
        return list;
    }
}
