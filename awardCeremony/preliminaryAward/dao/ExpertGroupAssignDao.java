package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalCollectTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpert;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertGroupAssign;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:专家组长汇总查询
 * </p>
 *
 * @author lsl
 */
@Repository
public class ExpertGroupAssignDao extends HibernateBaseDao<ExpertGroupAssign> {


    public List<ExpertGroupAssign> getData(Long processInId,String main) {
        if (StringUtils.isEmpty(main)){
            String hql = "from ExpertGroupAssign t where t.processId =?";
            return this.getHibernateTemplate().find(hql, processInId);
        }else {
            String hql = "from ExpertGroupAssign t where t.processId =? and t.applicationArea=?";
            return this.getHibernateTemplate().find(hql, processInId,main);
        }

    }

    public List<ExpertGroupAssign> getDataByCondition(String  expertCode,String domain,String  year,String type) {
        if ("1".equals(type)){
            String hql = "from ExpertGroupAssign t where t.expertCode =? and t.dominicaldirection=? and t.year=?";
            return this.getHibernateTemplate().find(hql, expertCode,domain,year);
        }else {
            String hql = "from ExpertGroupAssign t where t.expertCode =? and t.subalTerndirection=? and t.year=? and t.parentId is not null";
            return this.getHibernateTemplate().find(hql, expertCode,domain,year);
        }

    }

    public void deleteOldData(Long processId) {
        String hql = " delete from ExpertGroupAssign t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }

    /**
     * 查询专家
     * @param
     * @param
     * @param year
     * @param type
     * @param domain
     * @return
     */
    public List<AwardsExpert> getAwardsExpert( String  year, String type, String domain) {
        Query query = this.getSession().createQuery("" +
                "from AwardsExpert t where  " +
                " t.year_=? " +
                "and t.awardsType=? " +
                " and t.businessDomain =? " +
                " and t.isAvail =1 ");
        query.setParameter(0, year);
        query.setParameter(1, type);
        query.setParameter(2, domain);
        List<AwardsExpert> list = query.list();
        return list;
    }

    /**
     * 通过评奖详情流程id查询
     * @param awardProcessId
     * @return
     */
    public List<ExpertGroupAssign> getDataByAwardProcessIdSon(Long awardProcessId) {
        String hql = "from ExpertGroupAssign t where t.newProcessId =?" ;
        return this.getHibernateTemplate().find(hql, String.valueOf(awardProcessId));

    }

    public List<ExpertGroupAssign> getDataByCpProcessId(Long processInId,String type) {
        if (StringUtils.isNotBlank(type)){
            String hql = "from ExpertGroupAssign t where t.parentProcessId =? and t.dominicaldirection=?";
            return this.getHibernateTemplate().find(hql, processInId,type);
        }else {
            String hql = "from ExpertGroupAssign t where t.parentProcessId =?";
            return this.getHibernateTemplate().find(hql, processInId);
        }


    }

    public List<ExpertGroupAssign> getDataBySciCpProcessId(Long processInId,String type) {
        String hql = "from ExpertGroupAssign t where t.parentProcessId =? " +
                "and t.dominicaldirection!='创新组织'  and t.dominicaldirection!='优秀专利' " +
                "and (t.applicationArea='主方向' or ( t.applicationArea='次方向' and t.parentId is not null) )  ";
        return this.getHibernateTemplate().find(hql, processInId);
    }

    public List<ExpertGroupAssign> getDataByawardProcessId(Long processInId) {
        String hql = "from ExpertGroupAssign t where t.awardProcessId = ? ";
        return this.getHibernateTemplate().find(hql, String.valueOf(processInId));
    }
}
