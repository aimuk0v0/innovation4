package com.ultra.uflow.extend.innovatev4.achievementBase.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.achievementBase.dao.AchieveMessageFileDao;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchieveMessageFile;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardsExpertFileDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpertFile;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.Attach;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * Description:评奖专家信息
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional
public class AchieveMessageFileService extends BaseService<AchieveMessageFile> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private AchieveMessageFileDao achieveMessageFileDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FormDataService formDataService;
    @Override
    protected BaseDao<AchieveMessageFile> getDao() {
        return achieveMessageFileDao;
    }

    public void addToExtProcessAttach(String fileId, String pjExpertId, String fileName) {
        if (fileId != null && !fileId.equals("") && fileName != null && !fileName.equals("") && pjExpertId != null && !pjExpertId.equals("")) {
            AchieveMessageFile awardsExpertFile = new AchieveMessageFile();
            awardsExpertFile.setExpertId(Long.valueOf(pjExpertId));
            awardsExpertFile.setCreateTime(new Date());
            awardsExpertFile.setAttachId(Long.valueOf(fileId));
            awardsExpertFile.setFileName(fileName);
            awardsExpertFile.setStates("1");
            achieveMessageFileDao.save(awardsExpertFile);
        }
    }

    public void deleteAwardFile(String attachId) {
        if (StringUtils.isNotEmpty(attachId)) {
            AchieveMessageFile awardsExpertFile= achieveMessageFileDao.getFileByAttachId(Long.valueOf(attachId));
            if (awardsExpertFile != null){
                awardsExpertFile.setStates("2");
                achieveMessageFileDao.update(awardsExpertFile);
            }
        }
    }

    public void deleteAwardFileByExpertId(String expertID) {
        if (StringUtils.isNotEmpty(expertID)) {
            achieveMessageFileDao.deleteAwardFileByExpertId(expertID);

        }
    }

    public List<Attach> getAttachByProcessInfo(String awardExpertId) {
        ArrayList<Attach> attachList = new ArrayList<Attach>();
        List<AchieveMessageFile> contractFileList = achieveMessageFileDao.getContractFileByContractId(Long.valueOf(awardExpertId));
        for (AchieveMessageFile awardsExpertFile : contractFileList) {
            Long attachId = awardsExpertFile.getAttachId();
            Attach attach = achieveMessageFileDao.getAttachByAttachId(attachId);
            attachList.add(attach);
        }
        return attachList;
    }
}
