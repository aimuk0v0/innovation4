package com.ultra.uflow.extend.innovatev4.achievementBase.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.core.flow.model.CreateSubFlows;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchieveBaseMessageInfo;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchievementStatistics;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateAchieveTable;
import com.ultra.uflow.extend.innovatev4.workloadReport2.model.ThresholdValueFile;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:专利发明人
 * </p>
 *
 * @author lsl
 */
@Repository
public class AchievementStatisticsDao extends HibernateBaseDao<AchievementStatistics> {


    public  List<AchievementStatistics> getNewestThresholdValueFile(String key){
        String sql = "select t.* from ACHIEVEMENT_STATISTICS    t  where t.RELATED_PROJECT_NO=? ";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(AchievementStatistics.class);
        sqlQuery.setParameter(0,key);
        List<AchievementStatistics> list = sqlQuery.list();
        return list;
    }

    public  List<AchievementStatistics> findMainInfoByProcessIdAndkey(String key,String processId,String type){
        if ("成果基础信息登记填报流程".equals(type)){
            String sql = "select t.*\n" +
                    "  from ACHIEVEMENT_STATISTICS t\n" +
                    " where t.RELATED_PROJECT_NO = ?\n" +
                    " and t.process_id!=? and t.achieve_status='已完成'\n" +
                    " union all \n" +
                    " select t.*\n" +
                    "  from ACHIEVEMENT_STATISTICS t\n" +
                    " where  t.process_id=? \n ";
            SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(AchievementStatistics.class);
            sqlQuery.setParameter(0,key);
            sqlQuery.setParameter(1,processId);
            sqlQuery.setParameter(2,processId);
            List<AchievementStatistics> list = sqlQuery.list();
            return list;
        }
        if ("成果基础信息登记确认流程".equals(type)){
            String sql = "select t.*\n" +
                    "  from ACHIEVEMENT_STATISTICS t\n" +
                    " where t.RELATED_PROJECT_NO = ?\n" +
                    " and t.process_id!=(select t1.process_id from ACHIEVEMENT_STATISTICS t1 where t1.achieve_process_id=?) and t.achieve_status='已完成'\n" +
                    " union all \n" +
                    " select t.*\n" +
                    "  from ACHIEVEMENT_STATISTICS t\n" +
                    " where  t.process_id=(select t1.process_id from ACHIEVEMENT_STATISTICS t1 where t1.achieve_process_id=? )\n ";
            SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(AchievementStatistics.class);
            sqlQuery.setParameter(0,key);
            sqlQuery.setParameter(1,processId);
            sqlQuery.setParameter(2,processId);
            List<AchievementStatistics> list = sqlQuery.list();
            return list;
        }
        if ("成果基础信息登记总部业务部门审核流程".equals(type)){
            String sql = "select t.*\n" +
                    "  from ACHIEVEMENT_STATISTICS t\n" +
                    " where t.RELATED_PROJECT_NO = ?" +
                    " and t.process_id!=(select t1.process_id from ACHIEVEMENT_STATISTICS t1 where t1.achieve_process_id=?) and t.achieve_status='已完成'\n" +
                    " union all \n" +
                    " select t.*\n" +
                    "  from ACHIEVEMENT_STATISTICS t\n" +
                    " where  t.process_id=(select t1.process_id from ACHIEVEMENT_STATISTICS t1 where t1.ACHIEVE_LEADER_PROCESS_ID=? )\n ";
            SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(AchievementStatistics.class);
            sqlQuery.setParameter(0,key);
            sqlQuery.setParameter(1,processId);
            sqlQuery.setParameter(2,processId);
            List<AchievementStatistics> list = sqlQuery.list();
            return list;
        }

        return null;
    }

    /**
     *成果基础信息登记确认流程id
     * @param processId
     * @return
     */
    public  List<AchievementStatistics> findMainInfoByAchieveProcessId(String processId){

        String sql = "select t.* from ACHIEVEMENT_STATISTICS    t  where t.achieve_process_id=? ";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(AchievementStatistics.class);
        sqlQuery.setParameter(0,processId);
        List<AchievementStatistics> list = sqlQuery.list();
        return list;
    }

    public List<AchievementStatistics> findMainInfoByProcessId(String  cxKey) {
        String hql = "from AchievementStatistics s where s.relatedProjectNo=?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, cxKey);
        List<AchievementStatistics> list = query.list();
        return list.size()>0 ?list :null;
    }

    public AchievementStatistics getDataOneOrder(String key) {
        Query query = this.getSession().createQuery("from AchievementStatistics t   where t.processKey like  ?  order by t.processKey desc");
        query.setParameter(0, "%" + key + "%");  // 去掉单引号
        List<AchievementStatistics> list = query.list();
        return list.size()>0? list.get(0):null;
    }

    /**
     * 查询除了自己的其他成果流程
     * @param processId
     * @return
     */
    public  List<AchievementStatistics> findAllAchieveData(String processId){
        String sql = "select ast.*\n" +
                "  from ACHIEVEMENT_STATISTICS ast, process_info p\n" +
                " where p.id_ = ast.achieve_process_id\n" +
                "   and ast.process_id in\n" +
                "       (select t.process_id\n" +
                "          from ACHIEVEMENT_STATISTICS t\n" +
                "         where t.achieve_process_id = ?)\n";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(AchievementStatistics.class);
        sqlQuery.setParameter(0,processId);

        List<AchievementStatistics> list = sqlQuery.list();
        return list;
    }



    public Map<String, String> queryResult(Long processId) {
        StringBuffer sb = new StringBuffer();
        sb.append(" select t.*,to_char(t.CONFIRMTIME, 'YYYY-MM-DD HH24:MI') CONFIRMTIME1,to_char(t.VGBMLDRTIME, 'YYYY-MM-DD HH24:MI')  VGBMLDRTIME1 from achieveBaseMessageForm t where t.item_=?   \n");
        logger.info("查询sql==========="+sb.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sb.toString());
        sqlQuery.setParameter(0,processId);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, String>> list = sqlQuery.list();
        return list.isEmpty() ? null : list.get(0);
    }

    public  List<AchievementStatistics> findMainInfoByTb(String processId){
        String sql = "select t.* from ACHIEVEMENT_STATISTICS    t  where t.process_id=? ";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(AchievementStatistics.class);
        sqlQuery.setParameter(0,processId);
        List<AchievementStatistics> list = sqlQuery.list();
        return list;
    }

    public  AchievementStatistics findMainInfoByDejiProcessId(String processId){
        String sql = "select t.* from ACHIEVEMENT_STATISTICS    t  where t.ACHIEVE_LEADER_PROCESS_ID=? ";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(AchievementStatistics.class);
        sqlQuery.setParameter(0,processId);
        List<AchievementStatistics> list = sqlQuery.list();
        return list.size()>0 ?list.get(0): null ;
    }








}
