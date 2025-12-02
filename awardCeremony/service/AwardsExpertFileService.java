package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AuditSummaryDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardsExpertFileDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpertFile;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractFile;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.Attach;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:评奖专家信息
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional
public class AwardsExpertFileService extends BaseService<AwardsExpertFile> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private AwardsExpertFileDao awardsExpertFileDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FormDataService formDataService;
    @Override
    protected BaseDao<AwardsExpertFile> getDao() {
        return awardsExpertFileDao;
    }

    public void addToExtProcessAttach(String fileId, String pjExpertId, String fileName) {
        if (fileId != null && !fileId.equals("") && fileName != null && !fileName.equals("") && pjExpertId != null && !pjExpertId.equals("")) {
            AwardsExpertFile awardsExpertFile = new AwardsExpertFile();
            awardsExpertFile.setExpertId(Long.valueOf(pjExpertId));
            awardsExpertFile.setCreateTime(new Date());
            awardsExpertFile.setAttachId(Long.valueOf(fileId));
            awardsExpertFile.setFileName(fileName);
            awardsExpertFile.setStates("1");
            awardsExpertFileDao.save(awardsExpertFile);
        }
    }

    public void deleteAwardFile(String attachId) {
        if (StringUtils.isNotEmpty(attachId)) {
            AwardsExpertFile awardsExpertFile= awardsExpertFileDao.getFileByAttachId(Long.valueOf(attachId));
            if (awardsExpertFile != null){
                awardsExpertFile.setStates("2");
                awardsExpertFileDao.update(awardsExpertFile);
            }
        }
    }

    public void deleteAwardFileByExpertId(String expertID) {
        if (StringUtils.isNotEmpty(expertID)) {
            awardsExpertFileDao.deleteAwardFileByExpertId(expertID);

        }
    }

    public List<Attach> getAttachByProcessInfo(String awardExpertId) {
        ArrayList<Attach> attachList = new ArrayList<Attach>();
        List<AwardsExpertFile> contractFileList = awardsExpertFileDao.getContractFileByContractId(Long.valueOf(awardExpertId));
        for (AwardsExpertFile awardsExpertFile : contractFileList) {
            Long attachId = awardsExpertFile.getAttachId();
            Attach attach = awardsExpertFileDao.getAttachByAttachId(attachId);
            attachList.add(attach);
        }
        return attachList;
    }
}
