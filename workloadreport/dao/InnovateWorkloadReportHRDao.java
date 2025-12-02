package com.ultra.uflow.extend.innovatev4.workloadreport.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.InnovateWorkloadReportHr;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class InnovateWorkloadReportHRDao extends HibernateBaseDao<InnovateWorkloadReportHr> {


    /**
     * 通过预算项目编码查询项目
     * @param projectCode
     * @return
     */
    @SuppressWarnings("unchecked")
    public List<InnovateWorkloadReportHr> getProjectCode(String projectCode) {
        String hql = " from  InnovateWorkloadReportHr  where projectCode=? ";
        System.out.println(hql);
        Query query = getSession().createQuery(hql);
        query.setParameter(0,projectCode);
        return query.list();
    }

    public List<InnovateWorkloadReportHr> getHRListData(String projectCode,String reportMonth,String region) {
        if (StringUtils.isNotEmpty(region)){
            String hql = " from  InnovateWorkloadReportHr  where projectCode=? and  reportDate=? and region=?";
            System.out.println(hql);
            Query query = getSession().createQuery(hql);
            query.setParameter(0,projectCode);
            query.setParameter(1,reportMonth);
            query.setParameter(2,region);
            return query.list();
        }else{
            String hql = " from  InnovateWorkloadReportHr  where projectCode=? and  reportDate=? ";
            System.out.println(hql);
            Query query = getSession().createQuery(hql);
            query.setParameter(0,projectCode);
            query.setParameter(1,reportMonth);
            return query.list();
        }

    }

}
