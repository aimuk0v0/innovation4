package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardTaskDeclareDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.DataCompareAttachDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardTaskAttach;
import com.ultra.uflow.module.file.model.Attach;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author lizhancheng
 * @date 2024 11 15 上午 10:58
 */
@Service
@Transactional
public class AwardTaskDeclareService extends BaseService<Serializable> {

    @Autowired
    private AwardTaskDeclareDao awardTaskDeclareDao;
    @Autowired
    private DataCompareAttachDao dataCompareAttachDao;


    @Override
    protected BaseDao<Serializable> getDao() {
        return null;
    }

    public void addToExtProcessAttach(String fileId, String fileName) {
        if (fileId != null && !fileId.equals("") && fileName != null && !fileName.equals("")) {
            AwardTaskAttach awardTaskAttach = new AwardTaskAttach();
            awardTaskAttach.setAttachId_(Long.valueOf(fileId));
            awardTaskAttach.setCreateTime_(new Date());
            awardTaskAttach.setFileName_(fileName);
            awardTaskAttach.setStates_("1");
            awardTaskDeclareDao.save(awardTaskAttach);
        }
    }

    public void deleteContractFile(String attachId) {
        if (StringUtils.isNotEmpty(attachId)) {
            AwardTaskAttach attach = awardTaskDeclareDao.getFileByAttachId(Long.valueOf(attachId));
            if (attach != null) {
                attach.setStates_("2");
                awardTaskDeclareDao.update(attach);
            }
        }
    }

    public List<Attach> getAttachByProcessInfo(String fileLinKId) {
        ArrayList<Attach> attachList = new ArrayList<Attach>();
        List<AwardTaskAttach> awardTaskAttachList = awardTaskDeclareDao.getFileByFileLinKId(fileLinKId);
        for (AwardTaskAttach awardTaskAttach : awardTaskAttachList) {
            Long attachId = awardTaskAttach.getAttachId_();
            Attach attach = dataCompareAttachDao.getAttachByAttachId(attachId);
            attachList.add(attach);
        }
        return attachList;
    }
}
