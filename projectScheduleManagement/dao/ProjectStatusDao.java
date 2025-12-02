/*
 * FileName: NewDemandStatusDao.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectScheduleStatus;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author lsl
 */
@Repository
public class ProjectStatusDao extends HibernateBaseDao<ProjectScheduleStatus> {



    /**
     * 获取所有状态，order排序
     * @param
     * @return
     */
    @SuppressWarnings("unchecked")
    public List<ProjectScheduleStatus> getStatusList() {
        String hql = "from ProjectScheduleStatus t order by t.order ";
        List<ProjectScheduleStatus> list = this.getHibernateTemplate().find(hql);
        return list;
    }
}
