package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectManageFile;
import org.hibernate.SQLQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ProjectManageFileDao  extends HibernateBaseDao<ProjectManageFile> {

    public List<ProjectManageFile> getProjectManageFileByProcessId(long processId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" select * from project_manage_file t where t.process_id=?  \n");
        sql.append(" and t.status_='1' order by t.serial_num  ");
        logger.info("根据流程id查询附件信息sql"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(ProjectManageFile.class);
        sqlQuery.setParameter(0,processId);
        List<ProjectManageFile> list = sqlQuery.list();
        return list;
    }

    public ProjectManageFile getProjectManageFileByProcessIdAndFileName(long processId,String fileName) {
        StringBuffer sql = new StringBuffer();
        sql.append(" select * from project_manage_file t where t.process_id=?  \n");
        sql.append(" and file_name = ? and t.status_='1' ");
        logger.info("根据流程id、附件类型查询附件信息sql"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(ProjectManageFile.class);
        sqlQuery.setParameter(0,processId);
        sqlQuery.setParameter(1,fileName);
        List<ProjectManageFile> list = sqlQuery.list();
        return list.size() > 0 ? list.get(0) : null;
    }

    public ProjectManageFile getProjectManageFileByProcessIdAndAttachType(long processId,String attachType) {
        StringBuffer sql = new StringBuffer();
        sql.append(" select * from project_manage_file t where t.process_id=?  \n");
        sql.append(" and ATTACH_TYPE = ? and t.status_='1' ");
        logger.info("根据流程id、附件类型查询附件信息sql"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(ProjectManageFile.class);
        sqlQuery.setParameter(0,processId);
        sqlQuery.setParameter(1,attachType);
        List<ProjectManageFile> list = sqlQuery.list();
        return list.size() > 0 ? list.get(0) : null;
    }

}
