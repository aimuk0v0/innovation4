package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.component;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardFileService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SedimentInventionPatent;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ZgkInventionPatent;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.SedimentInventionPatentService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.ZgkInventionPatentService;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.Attach;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:总工信息维护-授权发明专利信息
 * </p>
 *
 * @author liZhiRong
 */
public class ZgkInventionPatentComponent implements UserDefinedFieldAction {

    private final ZgkInventionPatentService zgkInventionPatentService = Constants.WEB_APPLICATION_CONTEXT.getBean(ZgkInventionPatentService.class);
    private final SedimentInventionPatentService sedimentInventionPatentService = Constants.WEB_APPLICATION_CONTEXT.getBean(SedimentInventionPatentService.class);
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final AwardFileService awardFileService = Constants.WEB_APPLICATION_CONTEXT.getBean(AwardFileService.class);
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        List<ZgkInventionPatent> list = zgkInventionPatentService.findZgkInventionPatentByProcess(processInfo.getId());
        if (list != null  && list.size()>0) {
            return JSON.toJSONString(list);
        }else{
            if(StringUtils.isNotEmpty(processInfo.getPdName())){
                Object field0 = formDataService.getProcessFieldValue(processInfo.getId(), "field0");//员工账号
                if(field0 != null && "1".equals(field0)){
                    return null;
                }
            }

            if (processInfo.getTaskId() == null || "总工信息预发起".equals(processInfo.getTaskName())) {
                String currentStaffAccount = null;
                try {
                    currentStaffAccount = userCenterService.getCurrentStaffAccount();
                } catch (NotLoginException e) {
                    e.printStackTrace();
                }
                List<SedimentInventionPatent> sedimentInventionPatentList = sedimentInventionPatentService.getSedimentInventionPatentList(currentStaffAccount);
                if (sedimentInventionPatentList != null) {
                    for (SedimentInventionPatent sedimentInventionPatent : sedimentInventionPatentList) {
                        String fileLinkId = sedimentInventionPatent.getFileLinkId();
                        if (StringUtils.isEmpty(fileLinkId)){

                        }else {
                            StringBuilder sb = new StringBuilder(12);
                            for (int i = 0; i < 12; i++) {
                                int digit = (int)(Math.random() * 10);
                                sb.append(digit);
                            }
                            List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileLinkId);
                            if (attachList != null && attachList.size()>0){
                                for (Attach attach : attachList) {
                                    Long attachId = attach.getAttachId();
                                    awardFileService.addToExtProcessAttach(attachId.toString(),sb.toString());
                                }
                            }
                            sedimentInventionPatent.setFileLinkId(sb.toString());
                        }
                    }
                    return JSON.toJSONString(sedimentInventionPatentList);
                }
            }
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        JSONObject json = JSONObject.fromObject(value);
        JSONArray array = json.getJSONArray("datas");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        zgkInventionPatentService.deleteOldData(processInfo.getId());
        for (int i = 0; i < array.size(); i++) {
            JSONObject obj = array.getJSONObject(i);
            if (obj.isEmpty()) {
            } else {
                Map<String, Object> map = new HashMap<String, Object>();
                if(StringUtils.isNotEmpty(obj.getString("applicationNumber"))){
                    map.put("applicationNumber",obj.getString("applicationNumber"));
                }
                if(StringUtils.isNotEmpty(obj.getString("projectTitle"))){
                    map.put("projectTitle",obj.getString("projectTitle"));
                }
                if(StringUtils.isNotEmpty(obj.getString("originalApplicant"))){
                    map.put("originalApplicant",obj.getString("originalApplicant"));
                }
                if(StringUtils.isNotEmpty(obj.getString("filingDate"))){
                    map.put("filingDate",obj.getString("filingDate"));
                }
                if(StringUtils.isNotEmpty(obj.getString("firstApplicant"))){
                    map.put("firstApplicant",obj.getString("firstApplicant"));
                }
                if(StringUtils.isNotEmpty(obj.getString("inventor"))){
                    map.put("inventor",obj.getString("inventor"));
                }
                if(StringUtils.isNotEmpty(obj.getString("inventorRanking"))){
                    map.put("inventorRanking",obj.getString("inventorRanking"));
                }
                if(StringUtils.isNotEmpty(obj.getString("grantDate"))){
                    map.put("grantDate",obj.getString("grantDate"));
                }
                if(StringUtils.isNotEmpty(obj.getString("simpleLegalStatus"))){
                    map.put("simpleLegalStatus",obj.getString("simpleLegalStatus"));
                }
                List<Attach> attachList = awardFileService.getAttachByProcessInfo(obj.getString("fileLinKId"));
                if(attachList != null && attachList.size()>0){
                    map.put("fileLinKId",obj.getString("fileLinKId"));
                }

                if(map != null && map.size()>0){
                    ZgkInventionPatent inventionPatent = new ZgkInventionPatent();
                    inventionPatent.setProcessId(processInfo.getId());
                    inventionPatent.setApplicationNumber((String)map.get("applicationNumber"));
                    inventionPatent.setProjectTitle((String)map.get("projectTitle"));
                    inventionPatent.setOriginalApplicant((String)map.get("originalApplicant"));
                    try {
                        if (StringUtils.isNotEmpty((String)map.get("filingDate"))){
                            inventionPatent.setFilingDate(sdf.parse((String)map.get("filingDate")));
                        }
                        if (StringUtils.isNotEmpty((String)map.get("grantDate"))){
                            inventionPatent.setGrantDate(sdf.parse((String)map.get("grantDate")));
                        }
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                    inventionPatent.setFirstApplicant((String)map.get("firstApplicant"));
                    inventionPatent.setInventor((String)map.get("inventor"));
                    inventionPatent.setInventorRanking((String)map.get("inventorRanking"));
                    inventionPatent.setSimpleLegalStatus((String)map.get("simpleLegalStatus"));
                    inventionPatent.setFileLinkId((String)map.get("fileLinKId"));
                    inventionPatent.setSortOrder(Long.valueOf(i+1));
                    zgkInventionPatentService.save(inventionPatent);
                }
            }
        }
        return null;
    }
}
