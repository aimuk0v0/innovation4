package com.ultra.uflow.extend.innovatev4.newinnovateproject.controller;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovate.orginnovate.service.GetTokenService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.Innovatev4Projectservice;
import com.ultra.uflow.extend.innovatev4.newinnovateproject.service.GetPersonMessageService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.controller.FileController;
import com.ultra.uflow.module.sys.model.DomainValue;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * <p>
 * Description: 新创新项目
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
 * 2023年 4 月 12日   10:32         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Controller
@RequestMapping(value = "newInnovateBudget.do")
public class NewInnovateBudgetController {
    static Logger logger = Logger.getLogger(NewInnovateBudgetController.class);
    @Autowired
    private InnovateBudgetSearchservice innovateBudgetSearchservice;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private Innovatev4Projectservice innovatev4Projectservice;
    @Autowired
    private InnovateBudgetInfoService innovateBudgetInfoService;
    @Autowired
    private GetPersonMessageService getPersonMessageService;
    @Autowired
    private ProcessService processService;

    @ResponseBody
    @RequestMapping(params = "method=judgeDepart")
    public String loadTableData(HttpServletRequest request) {
        String processId = request.getParameter("processId");//流程id
        String cxProjectManager = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "cxprojectmanager");
        Staff staff = userCenterService.getStaff(cxProjectManager);
        ProcessInfo processInfo = processService.get(Long.valueOf(processId));
        if ("创新项目变更流程".equals(processInfo.getPdName())){
            staff = userCenterService.getStaff(processInfo.getCreator());
        }
        if (staff != null) {
            //总部
            if ("总部".equals(staff.getProvince())) {
                return "1";
            } else {
                //省份
                return "0";
            }
        }
        return null;
    }


    /**
     * @param pageNo   -->当前页数
     * @param pageSize -->一页展示的条数
     * @throws NotLoginException
     * @author liusl
     * <p>
     * 创新预算查询
     */
    @ResponseBody
    @RequestMapping(params = "method=SearchBudgetQuery")
    public Map<String, Object> orgInnovateQuery(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {
        String researchName = request.getParameter("projectName");//研发项目名称
        String key = request.getParameter("key");//研发项目编码
        String researchNumber = request.getParameter("processKey");//预算编号
        String province = request.getParameter("province");//省份
        String city = request.getParameter("city");//地市
        String professionLine = request.getParameter("professionLine");//专业条线
        String lineValues = innovatev4Projectservice.getMajorValues("专业条线", professionLine);
        String major = request.getParameter("major");//专业
        String activityType = request.getParameter("activityType");//研发活动类型
        String activityCostType = request.getParameter("costType");//研发项目支出类型
        String costType = innovatev4Projectservice.getMajorValues("项目支出类型", activityCostType);
        String projectStatus = request.getParameter("status");//项目状态
        String taskName = request.getParameter("taskName");//当前任务
        String createTime = request.getParameter("createStart");//查询开始日期
        String createEnd = "";
        if (StringUtils.isNotBlank(createTime)) {
            String[] temp = createTime.split("至");
            createTime = temp[0];
            createEnd = temp[1];
        }
        String projectForm = request.getParameter("form");//研发项目形式
        Map<String, String> params = new LinkedHashMap<String, String>();
        params.put("projectName", researchName);
        params.put("key", key);
        params.put("processKey", researchNumber);
        params.put("province", province);
        params.put("city", city);
        params.put("professionLine", lineValues);
        params.put("major", major);
        params.put("activityType", activityType);
        params.put("costType", costType);
        params.put("status", projectStatus);
        params.put("taskName", taskName);
        params.put("createStart", createTime);
        params.put("createEnd", createEnd);
        params.put("form", projectForm);
        Page<HashMap<String, Object>> Page = innovateBudgetInfoService.getInnovateBudgetNew(params, pageNo, pageSize);
        List<HashMap<String, Object>> ListData = Page.getData();
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", Page.getTotalLength());
        map.put("page", Page.getPageNo());
        map.put("rows", ListData);
        return map;
    }

    @ResponseBody
    @RequestMapping(params = "method=getLeadpeople")
    public Map<String, Object> getLeadpeople(String account) throws NotLoginException {
       return innovateBudgetInfoService.getPeople(account);
    }

    /**
     * 项目经理下拉框
     * @param
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=getProjectManagerTree")
    public List<Map<String, String>> getProjectManagerTree(HttpServletRequest request) {
        String account = request.getParameter("account");
        List<Map<String, String>> list = new ArrayList<Map<String, String>>();
        List<InnovateConfigRole> innovateConfigRoleList = innovateBudgetInfoService.getProjectManager(account);
        if (innovateConfigRoleList.size()>0){
            String[] staffCodeSum = innovateConfigRoleList.get(0).getAccount().split(",");
            String[] staffCodeName = innovateConfigRoleList.get(0).getAccountName().split(",");
            for(int i=0;i<staffCodeSum.length;i++){
                Map<String, String> map = new HashMap<String, String>();
                map.put("id", staffCodeSum[i]);
                map.put("text", staffCodeName[i]);
                map.put("way", staffCodeName[i]);
                list.add(map);
            }
        }
        return list;
    }

    /**
     * 项目经理下拉框搜索
     */
    @ResponseBody
    @RequestMapping(params = "method=getProjectManagerTreeSearch")
    public List<Map<String, String>> getProjectManagerTreeSearch(HttpServletRequest request){

        String account = request.getParameter("account");
        String text = request.getParameter("text");
        if (StringUtils.isBlank(text)) {
            return getProjectManagerTree(request);
        }
        List<Map<String, String>> list = new ArrayList<Map<String, String>>();
        List<InnovateConfigRole> innovateConfigRoleList = innovateBudgetInfoService.getProjectManager(account);
        if (innovateConfigRoleList.size()>0){
            String[] staffCodeSum = innovateConfigRoleList.get(0).getAccount().split(",");
            String[] staffCodeName = innovateConfigRoleList.get(0).getAccountName().split(",");

            for(int i=0;i<staffCodeSum.length;i++){
                    if (staffCodeName[i].contains(text)){
                        Map<String, String> map = new HashMap<String, String>();
                        map.put("id", staffCodeSum[i]);
                        map.put("text", staffCodeName[i]);
                        map.put("way", staffCodeName[i]);
                        list.add(map);
                    }
                }
            }
        return list;
    }
    @ResponseBody
    @RequestMapping(params = "method=getInnovateDataByProcessId")
    public Map<String,String> getInnovateDataByProcessId(Long processId) throws NotLoginException {
        InnovativeInfo mainInfoByProcessId = innovateBudgetInfoService.findMainInfoByProcessId(processId);
        Map<String, String> stringStirngMap = new HashMap<String, String>();
        if (mainInfoByProcessId != null){
            String researchanddeunit = mainInfoByProcessId.getResearchanddeunit();
            List<String> unit = innovateBudgetSearchservice.getUnit(researchanddeunit);
            stringStirngMap.put("ID",researchanddeunit);
            stringStirngMap.put("DW",unit.get(0));
        }else {
            stringStirngMap.put("ID",null);
            stringStirngMap.put("DW",null);
        }
        return stringStirngMap;
    }
    @ResponseBody
    @RequestMapping(params = "method=getCurrentStaff")
    public Staff getCurrentStaff() throws NotLoginException {
        return userCenterService.getCurrentStaff();
    }


    /**
     * 从4A获取人员信息
     * @param request
     * @return
     * @throws Exception
     */
    @ResponseBody
    @RequestMapping(params = "method=getUserMessageBy4A")
    public Map<String, Object> getUserMessageBy4A(HttpServletRequest request) throws Exception {
        //选择的人
        String account = request.getParameter("account");
        //当前登录人
        Staff staff = userCenterService.getCurrentStaff();
        Map<String, Object> bwdaToken = getPersonMessageService.getBwdaToken(staff.getCode(),account);
        logger.info("获取人员信息==========================: " + bwdaToken);

        return bwdaToken;
    }

}

