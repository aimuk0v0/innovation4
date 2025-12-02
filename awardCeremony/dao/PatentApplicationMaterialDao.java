package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentApplicationMaterial;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectManageFile;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * @author lizhancheng
 * @date 2024 11 04 上午 10:37
 */
@Repository
public class PatentApplicationMaterialDao extends HibernateBaseDao<PatentApplicationMaterial> {
    public List<PatentApplicationMaterial> getMaterialByProcessId(Long processId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" select * from PATENT_APPLICATION_MATERIAL t where t.PROCESS_ID=? ");
        logger.info("根据流程id查询应用范围信息sql"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(PatentApplicationMaterial.class);
        sqlQuery.setParameter(0,processId);
        List<PatentApplicationMaterial> list = sqlQuery.list();
        return list;
    }

    public int selectNum (String deptId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" SELECT count(*) FROM s_organization s WHERE s.SUPER_ID IN ( SELECT o.SUPER_ID FROM s_organization o WHERE o.ID_ IN ( ?  \n");
        sql.append(")) and s.ID_ not in ( ? )");
        logger.info("根据流程id查询应用范围信息sql"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setParameter(0,deptId);
        sqlQuery.setParameter(1,deptId);
        Number num = (Number)sqlQuery.uniqueResult();
        return num.intValue();
    }

    public void deleteOldData(Long processId) {
        String hql = " delete from PatentApplicationMaterial t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }

    public List<Map<String,Object>> queryOrgSFById(String id) {
        String sql = "select id_,org_name ,SUPER_ID,ORG_DNNAME from  s_organization where SUPER_ID is  not null and SUPER_ID = ? and ORG_NAME !='总部'  order by SUPER_ID ";
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0,id);
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String,Object>> list = query.list();
        return list;
    }

    public List<Map<String,Object>> queryOrgDSById(String id) {
        StringBuffer sql = new StringBuffer();
        sql.append("select id_,org_name ,SUPER_ID,ORG_DNNAME from  s_organization where SUPER_ID is  not null and SUPER_ID in ( \n");
        sql.append("SELECT id_ FROM s_organization WHERE SUPER_ID IS NOT NULL and  ID_= ?  and ORG_NAME !='总部') and ORG_NAME !='总部' and ID_ not like '%0001' ORDER BY SUPER_ID ");
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setParameter(0,id);
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String,Object>> list = query.list();
        return list;
    }

    public int getAwardConfigurationCity(String province) {
        StringBuilder sql = new StringBuilder("select CITY_NUMBER from  AWARD_CONFIGURATION_CITY_NUM t where 1=1 ");
        if (StringUtils.isNotEmpty(province)){
            sql.append(" and t.province='"+province+"'");
        }
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        Number num = (Number)query.uniqueResult();
        if (num == null){
           return 0;
        }
        return num.intValue();
    }

    public String getProvinceByCity(String deptId) {
        StringBuilder sql = new StringBuilder("select REPLACE(o1.ORG_NAME,'分公司','') name from  S_ORGANIZATION o \n" +
                "LEFT JOIN S_ORGANIZATION o1 on o.SUPER_ID=o1.ID_\n" +
                "where 1=1 ");
        if (StringUtils.isNotEmpty(deptId)){
            sql.append(" and o.ID_ ='"+deptId+"'");
        }
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        return (String) query.uniqueResult();
    }

    public List<String> getCreatUnitCodeById(String deptId) {
        String sql = "SELECT s2.ID_ FROM s_organization s LEFT JOIN s_organization s1 ON s.SUPER_ID = s1.ID_  LEFT JOIN s_organization s2 ON s1.SUPER_ID=s2.ID_ where s.ID_= ? ";
        System.out.println(sql);
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0,deptId);
        return query.list();

    }
}
