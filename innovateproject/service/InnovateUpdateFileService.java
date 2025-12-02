package com.ultra.uflow.extend.innovatev4.innovateproject.service;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpertFile;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.DataCompareAttach;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateUpdateDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateUpdateFileDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.*;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.dao.ProcessAttachDao;
import com.ultra.uflow.module.file.model.Attach;
import com.ultra.uflow.module.file.model.ProcessAttach;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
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
 * 2025年 08 月 06日   22:17         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class InnovateUpdateFileService extends BaseService<InnovationUpdateFile> {
    @Autowired
    private InnovateUpdateFileDao innovateUpdateFileDao;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private PublicLibraryInterfaceService publicLibraryInterfaceService;
    @Autowired
    private ProcessAttachDao processAttachDao;
    @Autowired
    private InnovateSiteService innovateSiteService;

    @Override
    protected BaseDao<InnovationUpdateFile> getDao() {
        return innovateUpdateFileDao;
    }


    public void addToExtProcessAttach(String fileId, String fileName, String cxProcessId, String processId) {
        if (fileId != null && !fileId.equals("") && fileName != null && !fileName.equals("") && !"".equals(cxProcessId)) {
            InnovationUpdateFile innovationUpdateFile = new InnovationUpdateFile();
            innovationUpdateFile.setAttachId(Long.valueOf(fileId));
            innovationUpdateFile.setProcessId(Long.valueOf(processId));
            innovationUpdateFile.setCxProcessId(Long.valueOf(cxProcessId));
            innovationUpdateFile.setStatus("1");//临时文件()
            //如果进行提交,将临时文件改成2
            //删除文件,将临时文件修改为3
            innovateUpdateFileDao.save(innovationUpdateFile);
        }
    }

    public void moveFileToNewUpdate(long processInfo, long cxProcessId) {
        List<Attach> attach = innovateUpdateFileDao.getAttach(cxProcessId);
        if (attach.size() > 0) {
            for (Attach attach1 : attach) {
                InnovationUpdateFile innovationUpdateFile = innovateUpdateFileDao.getInnovationUpdateFile(attach1.getAttachId(), cxProcessId, processInfo);
                if (innovationUpdateFile == null) {
                    InnovationUpdateFile innovationUpdateFileNew = new InnovationUpdateFile();
                    innovationUpdateFileNew.setAttachId(Long.valueOf(attach1.getAttachId()));
                    innovationUpdateFileNew.setProcessId(Long.valueOf(processInfo));
                    innovationUpdateFileNew.setCxProcessId(Long.valueOf(cxProcessId));
                    innovationUpdateFileNew.setStatus("2");//创新项目已经存在的项目
                    innovateUpdateFileDao.save(innovationUpdateFileNew);
                }
            }

        }
    }

    public List<Attach> getAttachByProcessInfo(String cxProcessId, String processId) {
        if (StringUtils.isNotBlank(cxProcessId)) {
            ArrayList<Attach> attachList = new ArrayList<Attach>();
            List<InnovationUpdateFile> contractFileList = innovateUpdateFileDao.getInnovationUpdateByProcessID(Long.valueOf(cxProcessId), Long.valueOf(processId), "2");
            for (InnovationUpdateFile innovationUpdateFile : contractFileList) {
                Long attachId = innovationUpdateFile.getAttachId();
                Attach attach = innovateUpdateFileDao.getAttachByAttachId(attachId);
                attachList.add(attach);
            }
            return attachList;
        } else {
            return null;
        }

    }

    public List<Attach> getAttachByProcessInfoAll(String cxProcessId, String processId) {
        if (StringUtils.isNotBlank(cxProcessId)) {
            ArrayList<Attach> attachList = new ArrayList<Attach>();
            List<InnovationUpdateFile> contractFileList = innovateUpdateFileDao.getInnovationUpdateByProcessID(Long.valueOf(cxProcessId), Long.valueOf(processId));
            for (InnovationUpdateFile innovationUpdateFile : contractFileList) {
                Long attachId = innovationUpdateFile.getAttachId();
                Attach attach = innovateUpdateFileDao.getAttachByAttachId(attachId);
                attachList.add(attach);
            }
            return attachList;
        } else {
            return null;
        }

    }

    public void deleteUpdateFile(String attachId, long processId) {
        if (StringUtils.isNotEmpty(attachId)) {
            InnovationUpdateFile innovationUpdateFile = innovateUpdateFileDao.getInnovationUpdateFileByProcessId(Long.valueOf(attachId), processId);
            if (innovationUpdateFile != null) {
                innovationUpdateFile.setDeleteStatus("1");
                innovateUpdateFileDao.update(innovationUpdateFile);
            }
        }
    }

    public List<Attach> getAttachByProcessInfoList(String cxProcessId, long processId) {
        if (StringUtils.isNotBlank(cxProcessId)) {
            ArrayList<Attach> attachList = new ArrayList<Attach>();
            List<InnovationUpdateFile> contractFileList = innovateUpdateFileDao.getInnovationUpdateByCxPList(Long.valueOf(cxProcessId), processId);
            for (InnovationUpdateFile innovationUpdateFile : contractFileList) {
                Long attachId = innovationUpdateFile.getAttachId();
                Attach attach = innovateUpdateFileDao.getAttachByAttachId(attachId);
                attachList.add(attach);
            }
            return attachList;
        } else {
            return null;
        }

    }

    public List<InnovationUpdateFile> getAttachByUpdateList(String cxProcessId, long processId) {
        if (StringUtils.isNotBlank(cxProcessId)) {
            return innovateUpdateFileDao.getInnovationUpdateByCxPList(Long.valueOf(cxProcessId), processId);
        } else {
            return null;
        }
    }

    public InnovationUpdateFile getInnovationUpdateFile(long attachId) {
        return innovateUpdateFileDao.getInnovationUpdateFile(attachId, null);
    }

    public void updateProcessAttach(ProcessAttach processAttach) {
        processAttachDao.saveOrUpdate(processAttach);
    }


    public ProcessAttach getFileTaskName(Long attachId) {
        ProcessAttach processAttach = innovateUpdateFileDao.getFileTaskName(attachId);
        return processAttach;
    }

    //通过流程的查询附件
    public List<InnovationUpdateFile> getIFileProcessId(long processId) {
        return innovateUpdateFileDao.getIFileProcessId(processId);
    }

    public InnovationUpdateFile getInnovationUpdateFileByProcessId(long attachId, long processId) {
        return innovateUpdateFileDao.getInnovationUpdateFileByProcessId(attachId, processId);
    }

    //站址移动
    public void moveSiteToNewUpdate(long processInfo, long cxProcessId) {
        //切换的时候删除数据
        deleteSiteToNewUpdate(processInfo);
        //创新项目的站址数据
        List<InnovateSite> innovateSiteList = innovateSiteService.getDataByProcessId(cxProcessId, "1");
        if (innovateSiteList.size() > 0) {
            for (InnovateSite innovateSite : innovateSiteList) {
                InnovateSite innovateSiteOld = innovateSiteService.getDataByProcessId(processInfo, cxProcessId, innovateSite.getId_());
                if (innovateSiteOld == null) {
                    InnovateSite innovateSiteNew = new InnovateSite();
                    innovateSiteNew.setSiteType(innovateSite.getSiteType());
                    innovateSiteNew.setSiteNumber(innovateSite.getSiteNumber());
                    innovateSiteNew.setRequestId(innovateSite.getRequestId());
                    innovateSiteNew.setProcessId(processInfo);
                    innovateSiteNew.setCxProcessId(cxProcessId);
                    innovateSiteNew.setSiteId(innovateSite.getId_());
                    innovateSiteNew.setDelStatus(innovateSite.getDelStatus());
                    innovateSiteService.save(innovateSiteNew);
                }

            }
        }
    }

    public void deleteSiteToNewUpdate(long processInfo) {
        //需要将当前流程ID的数据删除,然后添加创新项目到新的变更流程里面
        List<InnovateSite> innovateSiteListOld = innovateSiteService.getDataByProcessId(processInfo, "");
        if (innovateSiteListOld.size()>0){
            for (InnovateSite innovateSite : innovateSiteListOld) {
                innovateSiteService.delete(innovateSite.getId_());
            }
        }
    }

    public List<InnovateSiteUpdate> getSiteUpdate(Long processId) {
        List<InnovateSite> innovateSiteList = innovateSiteService.getDataByProcessId(processId, "1");
        ArrayList<InnovateSiteUpdate> innovateSiteUpdates = new ArrayList<InnovateSiteUpdate>();
        String status="4";
        if (innovateSiteList.size() > 0) {
            for (InnovateSite innovateSite : innovateSiteList) {
                InnovateSiteUpdate innovateSiteUpdate = new InnovateSiteUpdate();
                BeanUtils.copyProperties(innovateSite, innovateSiteUpdate);
                if (innovateSite.getRequestId() != null) {
                    String projectAcceptanceStatus = publicLibraryInterfaceService.getProjectAcceptanceStatus(innovateSite.getRequestId());
                    net.sf.json.JSONObject pmsStatus = net.sf.json.JSONObject.fromObject(projectAcceptanceStatus);
                    Object returnCode = pmsStatus.get("returnCode");
                    if (!"".equals(returnCode) && "000".equals(returnCode)) {
                        Object dataC = pmsStatus.get("data");
                        net.sf.json.JSONObject dataS = net.sf.json.JSONObject.fromObject(dataC.toString());
                        String prjStatus = (String) dataS.get("prjStatus");

                        //-1：需求单未领单立项--可以进行修改,删除,可以新增
                        //0：已领单立项且项目未内验--删除,可以新增

                        //无法操作,可以新增
                        //1：项目已内验完成但未关闭
                        //2：项目已关闭
                        //3：项目已销项
                        //if ("-1".equals(prjStatus)) {
                        //    //修改所有数据
                        //    innovateSiteUpdate.setSiteStatus(prjStatus);//可以进行修改,删除,可以新增
                        //}
                        //if ("0".equals(prjStatus)) {
                        //    innovateSiteUpdate.setSiteStatus("1");//删除,可以新增
                        //}
                        //if ("1".equals(prjStatus) || "2".equals(prjStatus) || "3".equals(prjStatus)) {
                        //    //站址可操作
                        //    innovateSiteUpdate.setSiteStatus("2");//
                        //}
                        innovateSiteUpdate.setSiteStatus(prjStatus);
                        innovateSiteUpdates.add(innovateSiteUpdate);
                    }else {
                        innovateSiteUpdate.setSiteStatus(status);//可以进行修改,删除,可以新增
                        innovateSiteUpdates.add(innovateSiteUpdate);
                    }
                }else {
                    innovateSiteUpdate.setSiteStatus(status);//可以进行修改,删除,可以新增
                    innovateSiteUpdates.add(innovateSiteUpdate);
                }
                //创新流程ID是空,新添加的
                if (innovateSite.getCxProcessId()==null){
                    innovateSiteUpdate.setChangeStatus("1");
                }else {
                    InnovateSite innovateSiteCx = innovateSiteService.get(innovateSite.getSiteId());
                    if (!innovateSite.getSiteType().equals(innovateSiteCx.getSiteType()) || !innovateSite.getSiteNumber().equals(innovateSiteCx.getSiteNumber())){
                        innovateSiteUpdate.setChangeStatus("1");
                    }else {
                        innovateSiteUpdate.setChangeStatus("0");
                    }

                }
            }
        }
        return innovateSiteUpdates;
        }

        public List<InnovateSite> getSiteInnovate(Long processId) {
        List<InnovateSite> innovateSiteList = innovateSiteService.getDataByProcessId(processId, "1");
        return innovateSiteList;
        }

        public List<Attach> getAttach (Long cxProcessId){
            List<Attach> attach = innovateUpdateFileDao.getAttach(cxProcessId);
            return attach;
        }


    }
