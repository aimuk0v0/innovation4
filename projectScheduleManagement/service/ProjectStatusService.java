/*
 * FileName: NewDemandStatusService.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service;


import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.dao.ProjectStatusDao;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectScheduleStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 *
 * @author lsl
 */
@Service
@Transactional
public class ProjectStatusService {
    @Autowired
    private ProjectStatusDao projectStatusDao;

    /**
     * 获取所有状态，order排序
     * @param
     * @return
     */
    public List<ProjectScheduleStatus> getStatusList() {
        return projectStatusDao.getStatusList();
    }



}
