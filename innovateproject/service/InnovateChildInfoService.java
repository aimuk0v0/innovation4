package com.ultra.uflow.extend.innovatev4.innovateproject.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;

import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateChildInfoDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateChildInfo;
import com.ultra.uflow.module.file.dao.ProcessAttachDao;
import com.ultra.uflow.module.file.model.ProcessAttach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * Description: 类名
 * </p>
 *
 * @author LiuSL
 *
 *
 * <p>
 * History:
 * <p>
 * Date                         Author            Description
 * ---------------------------------------------------------------------------------
 * 2022年 06 月 09日   22:14         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Service
public class InnovateChildInfoService extends BaseService<InnovateChildInfo> {
    @Autowired
    private InnovateChildInfoDao innovateChildInfoDao;
    @Autowired
    private ProcessAttachDao processAttachDao;

    //根据流程id 查询业务信息
    public InnovateChildInfo findInnovateInfoByProcessId(Long processId) {
       return  innovateChildInfoDao.findInnovateInfoByProcessId(processId);

    }

    /**
     * 通过流程ID查询主要成员的记录
     * @param primaryProcessId
     * @return
     */
    public List<InnovateChildInfo> getGroupMemberInfoByProcess(Long primaryProcessId) {
        return innovateChildInfoDao.findMemebersByProcess(primaryProcessId);
    }

    @Override
    protected BaseDao<InnovateChildInfo> getDao() {
        return innovateChildInfoDao;
    }

    /**
     * 查询附件
     * @param ProcessId
     * @return
     */
    public List<ProcessAttach> getProcessAttach(Long ProcessId) {
        return processAttachDao.getAttachByProcess2(ProcessId);
    }


    public void saveAttach(ProcessAttach processAttach) {
         processAttachDao.save(processAttach);
    }

}
