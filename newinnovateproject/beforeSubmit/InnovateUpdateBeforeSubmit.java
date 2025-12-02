/*
 * FileName: CjBeforeSubmit.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.newinnovateproject.beforeSubmit;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateSite;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateUpdate;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovationUpdateFile;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.*;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.InnovateWorkloadReportService;
import com.ultra.uflow.module.file.model.Attach;
import com.ultra.uflow.module.file.model.ProcessAttach;
import com.ultra.uflow.module.file.service.FileService;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.*;

/**
 * <p>
 * Description: 创新项目变更流程
 *    附件校验
 *    是否修改校验
 * </p>
 *
 */
@SuppressWarnings({ "squid:S3776", "squid:S1854", "squid:S1481", "squid:S1066", "squid:S1118", "squid:S1149", "squid:S00108", "squid:S1192", "squid:S1181", "squid:S3776" })
public class InnovateUpdateBeforeSubmit implements IBeforeSubmit {

    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final InnovateUpdateService innovateUpdateService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateUpdateService.class);
    private final InnovateBudgetInfoService innovateBudgetInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetInfoService.class);
    private final InnovateUpdateFileService innovateUpdateFileService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateUpdateFileService.class);
    private final InnovateSiteService innovateSiteService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateSiteService.class);
    private final PublicLibraryInterfaceService publicLibraryInterfaceService = Constants.WEB_APPLICATION_CONTEXT.getBean(PublicLibraryInterfaceService.class);
    private static final Logger log = Logger.getLogger(InnovateUpdateBeforeSubmit.class);
    
    @SuppressWarnings("unchecked")
    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {
        String cxProcessId = (String) formData.get( "cxProcessId");
        HashMap<String,Object> researchAndDeUnit1 = (HashMap<String, Object>) formData.get( "researchAndDeUnit1");        //判断附件的问题
        List<InnovationUpdateFile> updateFiles = innovateUpdateFileService.getIFileProcessId(pi.getId());
        String result=null;
        if (updateFiles.size()==0){
            result="请至少上传一个附件!!!!!!";
            return result;
        }
        //创新项目
        InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(Long.valueOf(cxProcessId));
        //变更流程
        InnovateUpdate innovateUpdateServiceData = innovateUpdateService.getData(pi.getId());
        //添加校验站址
        String siteMessage = (String) formData.get("siteMessage");
        Map<String, Object> siteMessageMap = JSON.parseObject(siteMessage, Map.class);
        boolean datas = StringUtils.contains(siteMessage, "datas");
        if (datas){
            String util=null;
            util = (String) researchAndDeUnit1.get("id");
            if (StringUtils.isBlank(util)){
                if ("变更申请".equals(pi.getTaskName())){
                    util=innovateUpdateServiceData.getResearchUnit();
                }else {
                    util=innovativeInfo.getResearchanddeunit();
                }
            }
            List<Map> values = (List) siteMessageMap.get("datas");
            Integer number=values.size();
            //存储不重复的数据
            HashSet<String> setMap = new HashSet<String>();
            for (Map value : values) {
                Object siteType = value.get("siteType");
                Object siteNumber = value.get("siteNumber");
                Object del = value.get("del");
                if ("".equals(del)){

                    setMap.add(siteType+""+siteNumber+"");
                    Map<String, Object> units = innovateUpdateService.getCreatUnit(util);
                    if (units.size()>0){
                        if(units.get("ORG_DNNAME").toString().contains("总部")){
                            util=units.get("SUPER_ID").toString();
                        }
                    }
                    //没删除的进行判断
                    String responseData = publicLibraryInterfaceService.queryStationByCodeDistrict(siteNumber.toString(), util);

                    net.sf.json.JSONObject json = JSONObject.fromObject(responseData);
                    Object returnCode = json.get("RETURN_CODE");
                    Object isExist = json.get("IS_EXIST");
                    if (!"".equals(returnCode) && "000".equals(returnCode)){
                        if (!("".equals(isExist))){
                            if ("1".equals(isExist)){
                                //无结果
                                result="站址编码:"+siteNumber.toString()+"对应研发单位与项目所属研发单位不符，请修改后再提交。";
                                return result;
                            }
                        }
                    }else{
                        result="站址查询失败,请联系管理员";
                        return result;
                    }


                }else {
                    number=number-1;
                }
            }
            if (setMap.size()!=number){
                result="站址重复,请修改后重新提交";
                return result;
            }
        }



        //不相同,就结束(每个部分一个flag,如果相同,就返回false,如果不相同,就返回true,四个部门都是有一个true,就成立)
        //如果相同
        String insertReserve = (String) formData.get( "insertReserve");
        String cooperationNumber = (String) formData.get( "cooperationNumber");
        String projectType = (String) formData.get( "projectType");
        String projectCondition = (String) formData.get( "projectCondition");
        String technologicalInnovation = (String) formData.get( "technologicalInnovation");
        String expectedResults = (String) formData.get( "expectedResults");
        String activityType = (String) formData.get( "activityType");
        String projectForm = (String) formData.get( "projectForm");
        log.info("基础数据==insertReserve:"+insertReserve);
        log.info("基础数据==cooperationNumber:"+cooperationNumber);
        log.info("基础数据==projectType:"+projectType);
        log.info("基础数据==projectCondition:"+projectCondition);
        log.info("基础数据==technologicalInnovation:"+technologicalInnovation);
        log.info("基础数据==expectedResults:"+expectedResults);
        log.info("基础数据==activityType:"+activityType);
        log.info("基础数据==projectForm:"+projectForm);


        String insertReserveCx = (String) formDataService.getProcessFieldValue(Long.valueOf(cxProcessId), "insertReserve");
        String cooperationNumberCx = (String) formDataService.getProcessFieldValue(Long.valueOf(cxProcessId), "cooperationNumber");
        String projectTypeCx = (String) formDataService.getProcessFieldValue(Long.valueOf(cxProcessId), "projectType");
        String projectConditionCx = (String) formDataService.getProcessFieldValue(Long.valueOf(cxProcessId), "projectCondition");
        String technologicalInnovationCx = (String) formDataService.getProcessFieldValue(Long.valueOf(cxProcessId), "technologicalInnovation");
        String expectedResultsCx = (String) formDataService.getProcessFieldValue(Long.valueOf(cxProcessId), "expectedResults");
        String activityTypeCx = (String) formDataService.getProcessFieldValue(Long.valueOf(cxProcessId), "activityType");
        String projectFormCx = (String) formDataService.getProcessFieldValue(Long.valueOf(cxProcessId), "projectForm");


        //基础数据
        boolean isDifferent =
                !equals(insertReserve, insertReserveCx) ||
                        !equals(cooperationNumber, cooperationNumberCx) ||
                        !equals(projectType, projectTypeCx) ||
                        !equals(projectCondition, projectConditionCx) ||
                        !equals(technologicalInnovation, technologicalInnovationCx) ||
                        !equals(expectedResults, expectedResultsCx) ||
                        !equals(activityType, activityTypeCx) ||
                        !equals(projectForm, projectFormCx);

        //研发单位
        boolean unitFlag=false;
        if (researchAndDeUnit1.get("id")==null || "".equals(researchAndDeUnit1.get("id"))){
            //没有改变的情况
            if (innovateUpdateServiceData!=null){
                //是重新发起环节
                if (innovativeInfo.getResearchanddeunit().equals(innovateUpdateServiceData.getResearchUnit())){
                    unitFlag=false;
                }else {
                    unitFlag=true;
                }
            }else {
                //发起环节
                unitFlag=false;
            }
        }else {
            if (researchAndDeUnit1.get("id").equals(innovativeInfo.getResearchanddeunit())){
                unitFlag=false;
            }else {
                unitFlag=true;
            }
        }

        boolean siteFlag = false;
        //创新项目站址
        List<InnovateSite> innovateSiteListCX = innovateSiteService.getDataByProcessId(Long.valueOf(cxProcessId), "1");
        //变更站址
        List<InnovateSite> innovateSiteListUpdate = new ArrayList<InnovateSite>();
        if (datas) {
            List<Map> values = (List) siteMessageMap.get("datas");
            for (Map value : values) {
                Object id = value.get("id");
                Object siteType = value.get("siteType");
                Object siteNumber = value.get("siteNumber");
                Object siteId = value.get("siteId");
                Object del = value.get("del");
                InnovateSite innovateSite = new InnovateSite();
                if (!"".equals(id)){
                    innovateSite.setId_(Long.valueOf(id.toString()));
                }
                if (!"".equals(siteType)){
                    innovateSite.setSiteType(siteType.toString());
                }
                if (!"".equals(siteNumber)){
                    innovateSite.setSiteNumber(siteNumber.toString());
                }
                if (!"".equals(siteId) && siteId!=null){
                    innovateSite.setSiteId(Long.valueOf(siteId.toString()));
                }else {
                    innovateSite.setSiteId(999L);
                }
                if (!"".equals(del)){
                    innovateSite.setDelStatus(del.toString());
                }
                innovateSiteListUpdate.add(innovateSite);
            }
        }


        if (innovateSiteListCX.size()>0){
            boolean allMatch = true;
            //创新项目为多条,变更为0,有变化
            if (innovateSiteListUpdate==null){
                allMatch = false;
            }else {
                //创新项目为多条,变更为多条

                // 创建ID到对象的映射
                Map<Long, InnovateSite> updateSiteMap = new HashMap<Long, InnovateSite>();
                for (InnovateSite site : innovateSiteListUpdate) {
                    updateSiteMap.put(site.getSiteId(), site);
                }

                // 比较每个站址的内容
                for (InnovateSite siteCX : innovateSiteListCX) {
                    InnovateSite correspondingUpdateSite = updateSiteMap.get(siteCX.getId_());

                    InnovateSite innovateSite = updateSiteMap.get(999L);
                    if (innovateSite!=null){
                        allMatch = false;
                        break;
                    }

                    if (correspondingUpdateSite == null) {
                        // ID不存在于变更列表中
                        allMatch = false;
                        break;
                    }

                    // 比较站址的具体内容
                    if (!isSiteContentEqual(siteCX, correspondingUpdateSite)) {
                        allMatch = false;
                        break;
                    }
                }

                siteFlag = !allMatch;
            }
        }else {
            //创新站址为0,变更为0,没有变化
            if (innovateSiteListUpdate.size()==0){
                siteFlag=false;
            }else {
                siteFlag=true;
            }
        }

        boolean fileFlag=false;
        //创新项目的附件
        List<Attach> attachCXList = innovateUpdateFileService.getAttach(Long.valueOf(cxProcessId));
        List<Attach> attachUpdateList = innovateUpdateFileService.getAttachByProcessInfoAll(cxProcessId,pi.getId()+"");

        Set<Long> cxAttachIds = new HashSet<Long>();
        for (Attach attach : attachCXList) {
            cxAttachIds.add(attach.getAttachId());
        }

        Set<Long> updateAttachIds = new HashSet<Long>();
        for (Attach attach : attachUpdateList) {
            updateAttachIds.add(attach.getAttachId());
        }

        // 比较逻辑：如果CX列表有而更新列表没有，或者更新列表有而CX列表没有，就是不同
        if (!cxAttachIds.equals(updateAttachIds)) {
            fileFlag = true;
        }

        if (isDifferent || unitFlag || siteFlag || fileFlag) {
            // 至少有一个标志为 true，有变化，继续处理不返回
        } else {
            result = "未校验到任何修改，请修改后再提交";
        }
        return result;
    }
    private static boolean equals(String str1, Object str2) {
        if (str1 == null) {
            return str2 == null;
        }
        return str1.equals(str2.toString());
    }

    // 比较两个站址对象内容是否相同的方法
    private boolean isSiteContentEqual(InnovateSite site1, InnovateSite site2) {
        // 比较各个字段，使用Java 7的Objects.equals替代方法
        if (!objectEquals(site1.getSiteNumber(), site2.getSiteNumber())) {
            return false;
        }
        if (!objectEquals(site1.getSiteType(), site2.getSiteType())) {
            return false;
        }

        // 添加其他需要比较的字段...
        return true;
    }

    // Java 7的Objects.equals替代方法
    private boolean objectEquals(Object a, Object b) {
        return (a == b) || (a != null && a.equals(b));
    }

}
