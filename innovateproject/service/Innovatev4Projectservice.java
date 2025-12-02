package com.ultra.uflow.extend.innovatev4.innovateproject.service;


import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;

import com.ultra.uflow.extend.innovatev4.innovateproject.dao.Innovatev4Projectdao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.Innovatev4Project;
import com.ultra.uflow.module.file.model.ProcessAttach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
 * 2022年 05 月 21日   22:33         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Service
@Transactional
public class Innovatev4Projectservice extends BaseService<Innovatev4Project> {
    @Autowired
    private Innovatev4Projectdao innovatev4Projectdao;

    @Override
    protected BaseDao<Innovatev4Project> getDao() {
        return innovatev4Projectdao;
    }

    public List<Map<String, Object>> getData(Long processId) {
        return innovatev4Projectdao.getData(processId);
    }

    /**
     * 获取预算值
     * @param processId
     * @return
     */
    public Innovatev4Project getDataBudget(Long processId) {
        return innovatev4Projectdao.getDataBudget(processId);
    }
    /**
     * 获取预算数据
     * @param id
     * @return
     */
    public Innovatev4Project getDataBudgetByBudcoding(String id) {
        return innovatev4Projectdao.getDataBudgetById(id);
    }
    /**
     * 修改预算值
     * @param
     * @return
     */
    public void updateDataBudget(Innovatev4Project info) {
         innovatev4Projectdao.updateBudget(info);
    }

    /**
     * 拼接推送PMS的xml
     *
     * @param map -->参数
     * @author lsl
     * <p>
     * 拼接xml参数
     */
    public String xmlParam(Map<String, Object> map) {
        logger.info("给pms推送日志进入拼接----------");
        StringBuffer xml = new StringBuffer();
        //xml.append("GET_SENDTOWERINNOVATEDEMAND_DATA");
        xml.append("<actionType>ADD</actionType>");
        xml.append("<requestId>"+isNull(map.get("REQUEST_ID")) +"<requestId>");
        xml.append("<isNew>" + isNull(map.get("INSERTRESERVE")) + "</isNew>");
        xml.append("<budgetCode>" + isNull(map.get("BUDGETCODING")) + "</budgetCode>");
        xml.append("<budgetName>" + isNull(map.get("PROJECTNAME")) + "</budgetName>");
        xml.append("<budgetYear>"+ isNull(map.get("CREATE_DATE")) + "</budgetYear>");
        xml.append("<professionLine>" + isNull(map.get("PROFESSIONALLINE")) + "</professionLine>");
        xml.append("<primaryType>" + isNull(map.get("EXPENDTYPE")) + "</primaryType>");
        xml.append("<createUnit>" + isNull(map.get("RESEARCHANDDEUNIT")) + "</createUnit>");
        xml.append("<secondaryType>15</secondaryType>");
        xml.append("<subjectNumber>" + isNull(map.get("key_")) + "</subjectNumber>");
        xml.append("<totalInvest>" + isNull(map.get("TOTAL_INVEST")) + "</totalInvest>");
        xml.append("<currentInvest>" + isNull(map.get("FIELDSUMBUDGET")) + "</currentInvest>");
        xml.append("<laborCost>" + isNull(map.get("LABOR_COST")) + "</laborCost>");
        xml.append("<directInputCost>" + isNull(map.get("DIRECT_INPUT_COST")) + "</directInputCost>");
        xml.append("<developmentCost>" + isNull(map.get("DEVELOPMENT_COST")) + "</developmentCost>");
        xml.append("<otherCost>" + isNull(map.get("OTHER_COST")) + "</otherCost>");
        xml.append("<uesdInvest>" + isNull(map.get("USED_INVEST")) + "</uesdInvest>");
        xml.append("<remainInvest>" + isNull(map.get("REMAININVEST")) + "</remainInvest>");
        xml.append("<remarks>" + isNull(map.get("REMARK")) + "</remarks>");
        //xml.append("</GET_SENDTOWERINNOVATEDEMAND_DATA>");
        System.out.println(xml);
        logger.info("给pms推送日志离开----------");
        return xml.toString();
    }
    //判断是否为空
    String isNull(Object object) {
        String result = "";
        if (object == null) {
        } else {
            result = object.toString();
        }
        return result;
    }
    public List<Map<String, Object>> listProjectName() {
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        List<Map<String, Object>> groupProjectName = innovatev4Projectdao.listProjectName();
        if (groupProjectName != null) {
            for (Map<String, Object> map : groupProjectName) {
                Map<String, Object> dv = new HashMap<String, Object>();
                String id = map.get("ID_").toString();
                String groupProjectName1 = (String) map.get("PROJECT_NAME");
                dv.put("id", id);
                dv.put("name", groupProjectName1);
                result.add(dv);
            }
        }
        return result;
    }

    public List<Innovatev4Project> getProjectNameSelect(){
        return innovatev4Projectdao.getProjectNameSelect();
    }

    /**
     * 查询发起环节的预算编码数据
     * @param budgetCode
     * @return
     */
    public List<Innovatev4Project> getProjectNameSelectNew(String budgetCode){
        return innovatev4Projectdao.getProjectNameSelectNew(budgetCode);
    }



    public List<Innovatev4Project> getProjectNameByName(String searchName){
        return innovatev4Projectdao.getProjectNameByName(searchName);
    }

    public Innovatev4Project getProjectByName(String projectName) {
        return innovatev4Projectdao.getProjectByName(projectName);
    }

    public String queryDomainLabel(String domainCode, String domainValue){
        return innovatev4Projectdao.queryDomainLabel(domainCode, domainValue);
    }

    /**
     * 获取专业字典
     * @return
     */
    public List<String> getMajor(){
        return innovatev4Projectdao.listDomainValues();
    }
    /**
     * 通过字典名称查询value
     * @return
     */
    public String getMajorValues(String domainValue,String value){
        List<Map<String, Object>> maps = innovatev4Projectdao.domainValue(domainValue, value);
        if (maps!=null ){
            for (Map<String, Object> list : maps){
               return list.get("DOMAIN_VALUE").toString();
            }
        }
        return null;

    }
    public List<Innovatev4Project> getBudCode(String budCode){
        return innovatev4Projectdao.getBudCoding(budCode);
    }

    public void updateinfo(String budcoding){
        innovatev4Projectdao.updateInfo(budcoding);
    }

    public List<ProcessAttach> getFileTaskName(Long processId) {
        return innovatev4Projectdao.getFileTaskName(processId);
    }

}
