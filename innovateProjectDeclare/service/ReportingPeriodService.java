package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service;


import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovate.extend.service.InnovateConfigRoleService;
import com.ultra.uflow.extend.innovate.orginnovate.model.InnovateAnnouncement;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateAnnouncementService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpertFile;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.dao.InnovateDeclareInfoDao;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.dao.ReportingPeriodDao;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.dao.ReportingPeriodFileDao;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.InnovateDeclareInfo;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ReportingPeriod;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ReportingPeriodFile;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ReportingPeriodLog;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.Attach;
import org.apache.commons.lang.StringUtils;
import org.apache.cxf.jaxrs.client.Client;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description: 创新项目申报业务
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
 * 2025年 10 月 17日   22:17         liuSL        1.1         To create
 * </p>
 * @see
 * @since
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class ReportingPeriodService extends BaseService<ReportingPeriod> {
    private static final SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    @Autowired
    private ReportingPeriodDao reportingPeriodDao;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private ReportingPeriodLogService reportingPeriodLogService;
    @Autowired
    private ReportingPeriodFileDao reportingPeriodFileDao;
    @Autowired
    private InnovateAnnouncementService innovateAnnouncementService;

    @Override
    protected BaseDao<ReportingPeriod> getDao() {
        return reportingPeriodDao;
    }


    public void saveOrUpdate(ReportingPeriod entity) {
        reportingPeriodDao.saveOrUpdate(entity);
    }


    /**
     * 申报周期综合查询
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Page<HashMap<String, Object>> preQuery(Map<String, String> params, int pageNo, int pageSize) {
        int totalCount = reportingPeriodDao.preQueryCount(params);
        List<Map<String, Object>> list = reportingPeriodDao.preQuery(params, pageNo, pageSize);
        return new Page(pageNo, pageSize, totalCount, list);
    }


    public  ReportingPeriod getReData(Long id){
        return reportingPeriodDao.getReData(id);
    }
    public long getNewId() {
        long newId = reportingPeriodDao.getNewId();
        return newId+1;
    }
    public Map<String, Object> getMessageInfo(Long id) {
        return reportingPeriodDao.getExpertInfo(Long.valueOf(id));

    }


    public void addToExtProcessAttach(String fileId, String pjExpertId, String fileName) {
        if (fileId != null && !fileId.equals("") && fileName != null && !fileName.equals("") && pjExpertId != null && !pjExpertId.equals("")) {
            ReportingPeriodFile awardsExpertFile = new ReportingPeriodFile();
            awardsExpertFile.setExpertId(Long.valueOf(pjExpertId));
            awardsExpertFile.setCreateTime(new Date());
            awardsExpertFile.setAttachId(Long.valueOf(fileId));
            awardsExpertFile.setFileName(fileName);
            awardsExpertFile.setStates("1");
            reportingPeriodFileDao.save(awardsExpertFile);
        }
    }

    public void deleteAwardFile(String attachId) {
        if (StringUtils.isNotEmpty(attachId)) {
            ReportingPeriodFile awardsExpertFile= reportingPeriodDao.getFileByAttachId(Long.valueOf(attachId));
            if (awardsExpertFile != null){
                awardsExpertFile.setStates("2");
                reportingPeriodFileDao.update(awardsExpertFile);
            }
        }
    }

    public void deleteAwardFileByExpertId(String expertID) {
        if (StringUtils.isNotEmpty(expertID)) {
            reportingPeriodDao.deleteAwardFileByExpertId(expertID);

        }
    }

    public List<Attach> getAttachByProcessInfo(String awardExpertId) {
        ArrayList<Attach> attachList = new ArrayList<Attach>();
        List<ReportingPeriodFile> contractFileList = reportingPeriodDao.getContractFileByContractId(Long.valueOf(awardExpertId));
        for (ReportingPeriodFile awardsExpertFile : contractFileList) {
            Long attachId = awardsExpertFile.getAttachId();
            Attach attach = reportingPeriodDao.getAttachByAttachId(attachId);
            attachList.add(attach);
        }
        return attachList;
    }

    /**
     * 日志查询
     * @param id
     * @return
     */
    public List<Map<String, String>> getLogListNew(Long id) {
        List<Map<String, String>> logList = new ArrayList<Map<String, String>>();
        List<ReportingPeriodLog> processesLogs = reportingPeriodLogService.findProcessesLogs(id);
        if (processesLogs.size()>0){
            for (ReportingPeriodLog processLog : processesLogs) {
                HashMap<String, String> hashMap = new HashMap<String, String>();
                hashMap.put("dealContext", processLog.getMessage_());
                hashMap.put("dealTime", sdf.format(processLog.getCreateTime()));
                logList.add(hashMap);
            }
        }

        return logList;
    }

    /**
     * 定时任务将申报周期公告状态修改
     * @return
     */
    public HashMap<String,Object> updateReportingDateNotice(){
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        try {
            //修改创新项目申报周期状态
            List<ReportingPeriod> periodDaoReportingData = reportingPeriodDao.getReportingData();
            if (periodDaoReportingData.size()>0){
                for (ReportingPeriod reportingPeriod : periodDaoReportingData) {
                    reportingPeriod.setStatus_("结束");
                }
            }
            this.batchUpdate(periodDaoReportingData);
            hashMap.put("code","200");
            hashMap.put("message","success!!!");
            return hashMap;
        } catch (Exception e) {
            hashMap.put("code","500");
            hashMap.put("message",e);
            return hashMap;
        }

    }

}
