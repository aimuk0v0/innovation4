package com.ultra.uflow.extend.innovatev4.importExcel.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;

import com.ultra.uflow.extend.innovatev4.importExcel.model.ExcelTemplateConfig;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.SQLQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ExcelTemplateConfigDao extends HibernateBaseDao<ExcelTemplateConfig> {
    private final Log log = LogFactory.getLog(ExcelTemplateConfigDao.class);

    public ExcelTemplateConfig queryByTemplateFileName(String templateFileName){
        String sql = "select * from EXCEL_TEMPLATE_CONFIG e where e.TEMPLATE_FILE_NAME= ?";
        log.info("根据模板文件名称查询配置sql：" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(ExcelTemplateConfig.class);
        sqlQuery.setParameter(0, templateFileName);
        List<ExcelTemplateConfig> list = sqlQuery.list();
        return list.size() == 0 ? null : list.get(0);
    }
}
