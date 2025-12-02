package com.ultra.uflow.extend.innovatev4.workloadReport2.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.workloadReport2.dao.ThresholdValueFileDao;
import com.ultra.uflow.extend.innovatev4.workloadReport2.model.ThresholdValueFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
@Transactional
public class ThresholdValueFileService extends BaseService<ThresholdValueFile> {

    @Autowired
    private ThresholdValueFileDao thresholdValueFileDao;

    @Override
    protected BaseDao<ThresholdValueFile> getDao() {
        return thresholdValueFileDao;
    }

    /*
     * @description:月度工作量阈值管理上传附件
     * @author: minghui
     * @date: 2025/9/22 17:33
     **/
    public void save(String fileName, String attachId, String attachName, String uploadStaffAccount, String uploadStaffName) {
        ThresholdValueFile thresholdValueFile = new ThresholdValueFile();
        thresholdValueFile.setFileName(fileName);
        thresholdValueFile.setAttachId(Long.valueOf(attachId));
        thresholdValueFile.setAttachName(attachName);
        thresholdValueFile.setUploadStaffAccount(uploadStaffAccount);
        thresholdValueFile.setUploadStaffName(uploadStaffName);
        thresholdValueFile.setCreateTime(new Date());
        thresholdValueFileDao.save(thresholdValueFile);
    }

    /*
     * @description:获取最新的附件
     * @author: minghui
     * @date: 2025/9/24 17:19
     **/
    public ThresholdValueFile getNewestThresholdValueFile(){
        return thresholdValueFileDao.getNewestThresholdValueFile();
    }
}
