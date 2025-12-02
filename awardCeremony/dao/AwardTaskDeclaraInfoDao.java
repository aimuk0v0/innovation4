package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovate.orginnovate.model.InnovateCostDetail;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardTaskDeclaraInfo;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardTemplateAttach;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpertExtCert;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;

/**
 * <p>
 * Description:任务申报
 * </p>
 *
 * @author lsl
 */
@Repository
public class AwardTaskDeclaraInfoDao extends HibernateBaseDao<AwardTaskDeclaraInfo> {


    public List<AwardTaskDeclaraInfo> getExpertExtCertList() {
        Query query = this.getSession().createQuery("from AwardTaskDeclaraInfo t order by t.processTitle desc ");
        List<AwardTaskDeclaraInfo> list = query.list();
        return list;
    }
    public AwardTemplateAttach getTemplate(String type) {
        String hql = " from AwardTemplateAttach s where s.type_=? and delStatus=1 ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, type);
        List<AwardTemplateAttach> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }



}
