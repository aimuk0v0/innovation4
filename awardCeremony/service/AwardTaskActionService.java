package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardTaskActionDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardTaskTable;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.search.service.ProcessSearchService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lizhancheng
 * @date 2024 11 15 下午 01:56
 */
@Service
@Transactional
public class AwardTaskActionService extends BaseService<Serializable> {
    @Autowired
    private AwardTaskActionDao awardTaskActionDao;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private ProcessService processService;

    @Override
    protected BaseDao<Serializable> getDao() {
        return null;
    }

    public Object getMaterialByProcessId(Long processId) {
        List<AwardTaskTable> workloadInfos = awardTaskActionDao.getMaterialByProcessId(processId);
        if (workloadInfos.size()>0) {
            return JSON.toJSONString(workloadInfos);
        }
        return null;
    }

    public void saveMaterial(Long processId, String value) {
        boolean flag=false;
        boolean datas = StringUtils.contains(value, "datas");
        ProcessInfo processInfo = processService.get(processId);
        Staff currentStaff = null;
        try {
            currentStaff = userCenterService.getCurrentStaff();
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录不要删除附件11：授权发明专利清单和附件12：科技成果推广状态清单
                    awardTaskActionDao.deleteOldData(processId);
                    for (Map<String, Object> values : valueList) {
                        if (!values.isEmpty()){
                            AwardTaskTable awardTaskTable = new AwardTaskTable();
                            awardTaskTable.setProcessId(processId);
                            if (StringUtils.isNotEmpty(values.get("attachType").toString())){
                                awardTaskTable.setFileType(values.get("attachType").toString().replace("*",""));
                                flag=true;
                            }
                            if (StringUtils.isNotEmpty(values.get("fileLinKId").toString())){
                                awardTaskTable.setFileLinkId(values.get("fileLinKId").toString());
                            }
                            if (StringUtils.isNotEmpty(values.get("uploader").toString())){
                                awardTaskTable.setUploader(values.get("uploader").toString());
                                flag=true;
                            }
                            if (StringUtils.isNotEmpty(values.get("uploaderTime").toString())){
                                awardTaskTable.setUploaderTime(conversion(values.get("uploaderTime").toString()));
                                flag=true;
                            }
                            if ("申报内容录入".equals(values.get("uploaderLink").toString())){
                                awardTaskTable.setUploaderLink("申报内容录入");
                                awardTaskTable.setType("2");
                            }else {
                                awardTaskTable.setType("1");
                                awardTaskTable.setUploaderLink("评奖任务申报");
                            }

                            if (StringUtils.isNotEmpty(values.get("attachmentName").toString())){
                                awardTaskTable.setAttachmentName(values.get("attachmentName").toString());
                                flag=true;
                            }
                            if (flag){
                                awardTaskActionDao.save(awardTaskTable);
                            }

                        }
                    }
                }
            }
        }
    }

    public Date conversion(String dateStr){
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = null;
        try {
            date = formatter.parse(dateStr);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return date;
    }
}
