package com.ultra.uflow.extend.innovatev4.achievementBase.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchieveBaseMessageInfo;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentInventorTable;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:专利发明人
 * </p>
 *
 * @author lsl
 */
@Repository
public class AchieveBaseMessageInfoDao extends HibernateBaseDao<AchieveBaseMessageInfo> {





    public AchieveBaseMessageInfo getDataOneOrder() {
        Query query = this.getSession().createQuery("from AchieveBaseMessageInfo t   order by t.id_ desc");
        List<AchieveBaseMessageInfo> list = query.list();
        return list.size()>0? list.get(0):null;
    }


    /**
     * 按照时间
     * @param processId
     * @return
     */
    public List<ProcessLog> findProcessesLogs(Long processId) {
        String sql = "select t from ProcessLog t where t.opt in (5,10,11,12,13,14,21,23,25,18,19,20,27,28,29,30,17,31,32) and t.processInfo.id=?  order  by  t.time  asc "; //update  add  17(追回)
        Query query = getSession().createQuery(sql);
        query.setParameter(0, processId);
        return query.list();
    }



}
