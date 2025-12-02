package com.ultra.uflow.extend.innovatev4.awardCeremony.beforesubmit;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardTaskDeclareService;
import com.ultra.uflow.module.file.model.Attach;
import org.jbpm.taskmgmt.exe.TaskInstance;


import java.util.*;

/**
 * <p>
 * Description:评奖任务申报流程提交校验是否上传了附件
 * </p>
 *
 * @author liZhiRong
 */
public class AwardTaskDeclareBeforeSubmit implements IBeforeSubmit {

    private final AwardTaskDeclareService awardTaskDeclareService = (AwardTaskDeclareService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardTaskDeclareService");
    private final AuditSummaryService auditSummaryService = (AuditSummaryService) Constants.WEB_APPLICATION_CONTEXT.getBean("auditSummaryService");
    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {
        String interfacePerson = (String) formData.get("interfacePerson");
        Map<String, Object>  map = JSON.parseObject(interfacePerson, Map.class);
        List<Map> values =(List) map.get("datas");
        List typeList = new ArrayList();
        for (Map value : values) {
            String awardType= (String) value.get("awardType");//奖项类别
            String interfacePerson2= (String) value.get("interfacePerson");//接口人
            Object allowableNumber=  value.get("allowableNumber");//申报数量
            String[] split = interfacePerson2.split(",");
            if (split.length>50){
                return "一个奖项类别选人至多50个";
            }
            typeList.add(awardType);
            if (!"".equals(allowableNumber)){
                if (Long.valueOf(allowableNumber.toString())>20L){
                    return awardType+"各单位允许申报数量最多为20";
                }
            }
        }
        Set<Integer> typeHashList = new HashSet(typeList);
        if (typeList.size() != typeHashList.size()){
            //说明奖项类别有重复的
            System.out.println("奖项类别ArrayList = " + typeList);
            return "奖项类别不允许重复";
        }

        String fileMessage = (String) formData.get("fileMessage");
        Map<String, Object>  fileMessageMap = JSON.parseObject(fileMessage, Map.class);
        List<Map> fileMessageValues =(List) fileMessageMap.get("datas");




        List<Map<String, Object>> fileSelect = auditSummaryService.getFileSelect();


        ArrayList<String> list = new ArrayList<String>();


        HashSet<String> strings = new HashSet<String>();
        for (Map<String, Object> stringObjectMap : fileSelect) {
            list.add(stringObjectMap.get("id").toString());
        }

        for (Map fileMessageValue : fileMessageValues) {
            String attachType = fileMessageValue.get("attachType").toString();
            //判断附件是否选择
            for (Map<String, Object> stringObjectMap : fileSelect) {
                if (attachType.equals(stringObjectMap.get("id").toString())){
                    list.remove(stringObjectMap.get("id").toString());
                }
            }
            //判断附件重复
            strings.add(attachType);
        }

        if (fileMessageValues.size() != strings.size()){
            return "附件类型重复!!!";
        }

        if (list.size()>0){
            return "请添加附件类型:"+list.toString();
        }

        for (Map fileMessageValue : fileMessageValues) {
            String fileLinKId =fileMessageValue.get("fileLinKId").toString();
            String attachType = fileMessageValue.get("attachType").toString();
            List<Attach> attachByProcessInfo = awardTaskDeclareService.getAttachByProcessInfo(fileLinKId);
            if (attachByProcessInfo.size() == 0){
                return "请上传相关“"+attachType+"”的附件!!!";
            }
        }
        String awardTaskYear = (String) formData.get("awardTaskYear");
        formData.put("&title",awardTaskYear+"年-评奖任务申报");
        return null;
    }
}
