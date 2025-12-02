package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardTaskTable;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author lizhancheng
 * @date 2024 11 15 下午 02:06
 */
@Repository
public class AwardTaskActionDao extends HibernateBaseDao<AwardTaskTable> {
    public List<AwardTaskTable> getMaterialByProcessId(Long processId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" select t.ID_,t.PROCESS_ID,t.FILE_TYPE,t.FILE_LINK_ID,t.UPLOADER,t.UPLOAD_LINK,t.UPLOAD_TIME,t.ATTACHMENT_NAME,a.ATTACH_ID_, t.TYPE_ type_  \n" );
        sql.append(" FROM AWARD_TASK_TABLE t LEFT JOIN AWARD_TASK_ATTACH a ON t.FILE_LINK_ID = a.FILE_NAME_ LEFT JOIN S_ATTACH s ON a.ATTACH_ID_ =s.ATTACH_ID \n");
        sql.append(" WHERE t.PROCESS_ID = ? ");
        logger.info("根据流程id查询sql"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(AwardTaskTable.class);
        sqlQuery.setParameter(0,processId);
        List<AwardTaskTable> list = sqlQuery.list();
        return list;

    }

    public void deleteOldData(Long processId) {
        String sql = " delete from Award_Task_Table t\n" +
                " where t.process_Id = ? \n" +
                "   and t.file_Type not in\n" +
                "       (select t.ACCOUNT_NAME\n" +
                "          from innovate_config_role t\n" +
                "         where t.role_name = '评奖任务申报附件类型'\n" +
                "           and t.flow_name = '评奖任务申报流程')";
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }
}
