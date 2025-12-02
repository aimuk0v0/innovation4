package com.ultra.uflow.extend.innovatev4.innovateproject.service;

import com.alibaba.fastjson.JSON;
import com.google.gson.Gson;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovate.extend.service.InnovateConfigRoleService;
import com.ultra.uflow.extend.innovate.orginnovate.model.WebServiceLog;
import com.ultra.uflow.extend.innovate.orginnovate.service.WebServiceLogService;
import com.ultra.uflow.extend.innovate.utils.PropertiesUtil;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateBudgetInfodao;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateBudgetSearchdao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateChildInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.newinnovateproject.service.GetPersonMessageService;
import com.ultra.uflow.extend.innovatev4.workloadReport2.dao.WorkloadReportThresholdValueDao;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.InnovateWorkloadReportService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.util.DemandUtil;
import org.apache.axis.client.Call;
import org.apache.axis.message.SOAPHeaderElement;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.xml.namespace.QName;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;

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
 * 2022年 06 月 02日   16:05         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Service
public class InnovateBudgetInfoService extends BaseService<InnovativeInfo> {
    private final static Log log = LogFactory.getLog(InnovateBudgetInfoService.class);
    private  static final Pattern pattern=Pattern.compile("-?[0-9]+(\\\\/[0-9]+)?");

    @Autowired
    private InnovateBudgetInfodao innovateBudgetInfodao;
    @Autowired
    private InnovateBudgetSearchdao innovateBudgetSearchdao;
    @Autowired
    private InnovateConfigRoleService innovateConfigRoleService;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private InnovateChildInfoService innovateChildInfoService;
    @Autowired
    private ProcessService processService;
    @Autowired
    WebServiceLogService webServiceLogService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private InnovateBudgetSearchservice  innovateBudgetSearchservice;
    @Autowired
    private InnovateWorkloadReportService innovateWorkloadReportService;
    @Autowired
    private WorkloadReportThresholdValueDao workloadReportThresholdValueDao;
    @Autowired
    private GetPersonMessageService getPersonMessageService;
    @Autowired
    private Innovatev4Projectservice innovatev4Projectservice;

    @Override
    protected BaseDao<InnovativeInfo> getDao() {
        return this.innovateBudgetInfodao;
    }

    /**
     * 由processId获取业务信息
     *
     * @param processId
     */
    public InnovativeInfo findMainInfoByProcessId(Long processId) {
        return innovateBudgetInfodao.findMainInfoByProcessId(processId);

    }

    /**
     * @param params   -->参数map
     * @param pageNo   -->当前页数
     * @param pageSize -->一页展示多少条
     * @author lsl
     * <p>
     * 创新项目查询
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Page<HashMap<String, Object>> InnovateBudget(Map<String, String> params, int pageNo, int pageSize) {
        int totalCount = innovateBudgetInfodao.InnovateBudgetCount(params);
        List<Map<Object, Object>> list = innovateBudgetInfodao.InnovateBudgetRearch(params, pageNo, pageSize);
        return new Page(pageNo, pageSize, totalCount, list);
    }

    /**
     * @param params   -->参数map
     * @param pageNo   -->当前页数
     * @param pageSize -->一页展示多少条
     * @author lsl
     * <p>
     * 创新项目综合查询 (新)
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Page<HashMap<String, Object>> getInnovateBudgetNew(Map<String, String> params, int pageNo, int pageSize) throws NotLoginException {
        String province = params.get("province") ;
        if(StringUtils.isNotEmpty(province)){
            String[] provinceArray = province.split(",");
            List<String> childOrgIdList = new ArrayList<String>();
            for (String item : provinceArray) {
                List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(item);
                if(childOrgId != null && childOrgId.size()>0){
                    childOrgIdList.addAll(childOrgId);
                }
            }

            if(childOrgIdList != null){
                province = GetWhereInValuesSql("info.RESEARCHANDDEUNIT", childOrgIdList, 1000);
            }
            params.put("province", province);
        }
        Staff staff = userCenterService.getCurrentStaff();
        logger.info("登录人账号："+staff.getCode()+",登录人省份："+staff.getProvince()+",登录人部门id："+staff.getDeptId());
        String loginAccount = staff.getCode();
        String loginProvince = "";
        String loginDeptId = "";

        List<String> manCostCanList = this.getManCostCanShow("创新项目综合查询");
        if(manCostCanList != null && manCostCanList.size()>0){
            for (String userCode : manCostCanList) {
                if(loginAccount.equals(userCode)){
                    loginAccount = "";
                    break;
                }
            }
        }
        if(StringUtils.isNotEmpty(loginAccount)){
            //创新项目立项各环节审批人
            List<InnovateConfigRole> innovateConfigRoleList2 = innovateConfigRoleService.getRole5("创新项目立项",loginAccount);
            if(innovateConfigRoleList2 != null){
                for(InnovateConfigRole innovateConfigRole : innovateConfigRoleList2){
                    if(StringUtils.isNotEmpty(innovateConfigRole.getAccount())){
                        String[] accounts = innovateConfigRole.getAccount().split(",");
                        for (String acc : accounts) {
                            if(loginAccount.equals(acc)){
                                loginProvince = staff.getProvince();
                                loginAccount = "";
                                break;
                            }
                        }
                    }
                    if(StringUtils.isNotEmpty(loginProvince)){
                        break;
                    }
                }
            }
        }

        if(StringUtils.isNotEmpty(loginProvince)){
            if("总部".equals(loginProvince)){
                loginDeptId = staff.getDeptId();
                loginProvince = "";
            }
        }

        params.put("loginAccount", loginAccount);
        params.put("loginProvince", loginProvince);
        params.put("loginDeptId", loginDeptId);
        params.put("currentAccount", staff.getCode());

        int totalCount = innovateBudgetInfodao.InnovateBudgetCountNew(params);
        List<Map<String, Object>> list = innovateBudgetInfodao.InnovateBudgetRearchNew(params, pageNo, pageSize);
        if (list.size()>0) {
            for (Map<String, Object> map : list) {
                String researchanddeunitData = (String) map.get("RESEARCHANDDEUNIT");
                String formtemplate_ = (String) map.get("FORMTEMPLATE_");
                String processId = map.get("PROCESS_ID")+"";
                String researchAndDeUnit = null;
                if (researchanddeunitData == null) {
                    if ("否".equals(formtemplate_)) {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit1");
                    } else {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit");
                    }
                } else {
                    //判断是否可以转换为数字类型
                    researchAndDeUnit = researchanddeunitData;
                    if (pattern.matcher(researchAndDeUnit).matches()) {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    } else {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    }
                }
                map.put("YFDW", researchAndDeUnit);
                String Number = innovateWorkloadReportService.getNumberByPProcessId(Long.valueOf(processId));
                map.put("CYRS", Number);
            }
        }
        return new Page(pageNo, pageSize, totalCount, list);
    }

    String GetWhereInValuesSql(String column, List<String> values,int num) {
        // sql语句
        String sql = "(";
        // 值的个数
        int valueSize = values.size();
        // 批次数
        int batchSize = valueSize / num + (valueSize % num == 0 ? 0 : 1);
        for (int i = 0; i < batchSize; i++) {
            if (i > 0) {
                sql += ") or ";
            }
            sql += column + " in (";
            for (int j = i * num; (j < (i + 1) * num) && j < valueSize; j++) {
                if (j > i * num) {
                    sql += ",";
                }
                sql += "'" + values.get(j) + "'";
            }
        }
        sql += "))";
        return sql;
    }

        /**
         * @author power
         * <p>
         * 获取数字字典list
         */
    public List<String> getDomainValueList(String domainCode) {
        return innovateBudgetInfodao.getDomainValueList(domainCode);
    }

    /**
     * @return
     * @throws NotLoginException
     */
    public String queryRole() throws NotLoginException {
        String role = "";
        Staff staff = userCenterService.getCurrentStaff();
        InnovateConfigRole innovateConfigRole = innovateConfigRoleService.getRole(staff.getCode(), "通信技术研究院", "总部科技管理岗");
        InnovateConfigRole innovateConfigRole1 = innovateConfigRoleService.getRole2(staff.getCode(), "通信技术研究院");
        if (innovateConfigRole == null) {
            if (innovateConfigRole1 == null) {
                role = "1";
            } else {
                role = "2";
            }
        } else {
            role = "3";
        }
        return role;
    }

    /**
     * 创新项目excel导出
     *
     * @param params   查询参数
     * @param pageNo   当前页
     * @param pageSize 每页大小
     * @return
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public List<Map<Object, Object>> InnovateBudgeExcelExportData(Map<String, String> params, Integer pageNo, Integer pageSize) {
        String createStart = params.get("createStart");
        String professionLine = params.get("professionLine");
        String costType = params.get("costType");
        String createEnd = "";
        if (StringUtils.isNotBlank(createStart)) {
            String[] temp = createStart.split("至");
            createStart = temp[0];
            createEnd = temp[1];
        }
        params.put("createStart", createStart);
        params.put("createEnd", createEnd);
        String lineValues = innovatev4Projectservice.getMajorValues("专业条线", professionLine);
        String costTypeNew = innovatev4Projectservice.getMajorValues("项目支出类型", costType);//costType
        params.put("professionLine",lineValues);
        params.put("costType",costTypeNew);
        return innovateBudgetInfodao.InnovateBudgetRearch(params, pageNo, pageSize);
    }
    /**
     * 创新项目综合查询导出(新)
     *
     * @param params   查询参数
     * @param pageNo   当前页
     * @param pageSize 每页大小
     * @return
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public List<Map<String, Object>> InnovateBudgeExcelExportDataNew(Map<String, String> params, Integer pageNo, Integer pageSize) throws NotLoginException {
        String createStart = params.get("createStart");
        String professionLine = params.get("professionLine");
        String costType = params.get("costType");
        String createEnd = "";
        if (StringUtils.isNotBlank(createStart)) {
            String[] temp = createStart.split("至");
            createStart = temp[0];
            createEnd = temp[1];
        }
        params.put("createStart", createStart);
        params.put("createEnd", createEnd);
        String province = params.get("province") + "";
        if(StringUtils.isNotEmpty(province)){
            String[] provinceArray = province.split(",");
            List<String> childOrgIdList = new ArrayList<String>();
            for (String item : provinceArray) {
                List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(item);
                if(childOrgId != null && childOrgId.size()>0){
                    childOrgIdList.addAll(childOrgId);
                }
            }
            if(childOrgIdList != null){
                province = GetWhereInValuesSql("info.RESEARCHANDDEUNIT", childOrgIdList, 1000);
            }
            params.put("province", province);
        }
        String lineValues = innovatev4Projectservice.getMajorValues("专业条线", professionLine);
        String costTypeNew = innovatev4Projectservice.getMajorValues("项目支出类型", costType);//costType
        params.put("professionLine",lineValues);
        params.put("costType",costTypeNew);

        Staff staff = userCenterService.getCurrentStaff();
        logger.info("登录人账号："+staff.getCode()+",登录人省份："+staff.getProvince()+",登录人部门id："+staff.getDeptId());
        String loginAccount = staff.getCode();
        String loginProvince = "";
        String loginDeptId = "";

        List<String> manCostCanList = this.getManCostCanShow("创新项目综合查询");
        if(manCostCanList != null && manCostCanList.size()>0){
            for (String userCode : manCostCanList) {
                if(loginAccount.equals(userCode)){
                    loginAccount = "";
                    break;
                }
            }
        }
        if(StringUtils.isNotEmpty(loginAccount)){
            //创新项目立项各环节审批人
            List<InnovateConfigRole> innovateConfigRoleList2 = innovateConfigRoleService.getRole5("创新项目立项",loginAccount);
            if(innovateConfigRoleList2 != null){
                for(InnovateConfigRole innovateConfigRole : innovateConfigRoleList2){
                    if(StringUtils.isNotEmpty(innovateConfigRole.getAccount())){
                        String[] accounts = innovateConfigRole.getAccount().split(",");
                        for (String acc : accounts) {
                            if(loginAccount.equals(acc)){
                                loginProvince = staff.getProvince();
                                loginAccount = "";
                                break;
                            }
                        }
                    }
                    if(StringUtils.isNotEmpty(loginProvince)){
                        break;
                    }
                }
            }
        }

        if(StringUtils.isNotEmpty(loginProvince)){
            if("总部".equals(loginProvince)){
                loginDeptId = staff.getDeptId();
                loginProvince = "";
            }
        }

        params.put("loginAccount", loginAccount);
        params.put("loginProvince", loginProvince);
        params.put("loginDeptId", loginDeptId);
        params.put("currentAccount", staff.getCode());

        return innovateBudgetInfodao.InnovateBudgetRearchNew(params, pageNo, pageSize);
    }
    /**
     * 获取日志
     */
    public List<ProcessLog> findProcessesLogs(final Long processId) {
        return innovateBudgetInfodao.findProcessesLogs(processId);
    }

    /**
     * 组织创新流程结单
     * 1推所有的子流程到关单
     * 2离线将创新结果装成pdf格式文档并上传
     *
     * @param mainProcess
     */
    public void complateMainProcess(ProcessInfo mainProcess) {
        Long mainProcessId = mainProcess.getId();
        List<InnovateChildInfo> members = innovateChildInfoService.getGroupMemberInfoByProcess(mainProcessId);
        if (members != null && !members.isEmpty()) {
            for (InnovateChildInfo member : members) {
                //判断子流程是否已经结束了，如果没有结束，就推到结束
                ProcessInfo memberProcess = processService.get(member.getProcessId());
                if (memberProcess.getEnd() == null) {
                    processService.signal(memberProcess, "结束");
                }
            }
        }
    }

    /**
     * 生成预算编码
     *
     * @return
     */
    public String createBudgetCode() {
        StringBuffer code = new StringBuffer();
        code.append("XNYS");
        code.append(Calendar.getInstance().getTimeInMillis());
        List<String> codeSix = innovateBudgetSearchdao.getCodeSix();
        long l = 0;
        if (codeSix.size() > 0) {
            String substring = codeSix.get(0).substring(codeSix.get(0).length() - 6);
            Long aLong = Long.valueOf(substring);
            l = aLong + 1;
        } else {
            l = 1;
        }
        String newStrNum = String.format("%06d", l);
        code.append(newStrNum);
        return code.toString();
    }

    /**
     * 生成需求编号
     *
     * @return
     */
    public String createRequestId(Long processId) {
        StringBuffer code = new StringBuffer();
        code.append("CHNTZCP");
        String number = this.generate14DigitFast();
        code.append(number);
        code.append(String.valueOf(processId));
        return code.toString();
    }

    public  String generate14DigitFast() {
        Random random = new Random();
        char[] digits = new char[14];

        // 第一位（1-9）
        digits[0] = (char) ('1' + random.nextInt(9));

        // 剩余13位（0-9）
        for (int i = 1; i < 14; i++) {
            digits[i] = (char) ('0' + random.nextInt(10));
        }

        return new String(digits);
    }

    public List<Map<String, Object>> getData(Long processId) {
        return innovateBudgetInfodao.getData(processId);
    }

    /**
     * 推送pms数据
     * @param processId
     * @return
     */
    public List<Map<String, Object>> getSendPmsDataNew(Long processId) {
        return innovateBudgetInfodao.getSendPmsDataNew(processId);
    }

    /**
     * 通过主流程查询子流程
     *
     * @param processId
     * @return
     */
    public List<InnovateChildInfo> getChildInfoByProcess(Long processId) {
        return innovateBudgetInfodao.findChildByProcess(processId);
    }

    public Staff getNowStaff() throws NotLoginException {
        return userCenterService.getCurrentStaff();
    }

    public Staff getCreator(Long processId) throws NotLoginException {
        List<InnovativeInfo> innovate = innovateBudgetInfodao.getInnovate(processId);
        if (innovate.size()>0){
            return userCenterService.getStaff(innovate.get(0).getCreator());
        }
        return null;
    }
    public void deleteByProcessId(long processId){
        innovateBudgetInfodao.deleteByProcessId(processId);
    }

    public List<String> getRegionalCodeByProvince(String province) {
        return innovateBudgetInfodao.getRegionalCodeByProvince(province);
    }
    public List<String> getManCostCanShow(String processName) {
        return innovateBudgetInfodao.getManCostCanShow(processName);
    }

    public Integer pushFinanceFailByProcessId(Long processId){
        WebServiceLog webServiceLog = innovateBudgetSearchdao.getPushToFinaceFailByProcessId(processId);
        if (webServiceLog==null){
            webServiceLog = innovateBudgetSearchdao.getPushToFinaceFailByParentProcessId(processId);
        }
        if (webServiceLog!=null) {
            String dataFinance = webServiceLog.getRequest();
            String s = webServiceClientSynInnovationProjectInfoNew(dataFinance);
            webServiceLog.setCreateTime(new Date());
            webServiceLog.setRequest(dataFinance);
            webServiceLog.setRespose(s);
            webServiceLogService.update(webServiceLog);
            return 1;
        }else {
            return 2;
        }
    }
    private String webServiceClientSynInnovationProjectInfoNew (String paramStr) {
        try {
            String esbUrl = PropertiesUtil.getExtendsValByKey("esb_inter_url");
            //String esbUrl = "http://120.52.96.35:14680/cwbase/service/jtgl/InnovateProInfo.asmx?wsdl";
            //String esbUrl="http://10.34.6.21:9000/proxy";
            //String esbUrl="http://10.180.17.6:9000/proxy";
            log.info(esbUrl+"esb地址======================================");
            org.apache.axis.client.Service service = new org.apache.axis.client.Service();
            Call call = (Call) service.createCall();
            //call.setTargetEndpointAddress("http://123.126.34.135:9000/proxy"); //ESB测试连接URL
            //call.setTargetEndpointAddress("http://123.126.34.135:9100/proxy"); //ESB正式连接URL
            //call.setTargetEndpointAddress("http://192.168.13.201:9000/proxy"); //ESB正式连接URL
            call.setTargetEndpointAddress(esbUrl);
            call.setOperationName(new QName("http://tempuri.org/", "InnovateProInfoReve")); //接口方法名

            //ESB头部配置信息 start
            QName qname = new QName("Esb");
            SOAPHeaderElement soapHeaderElement = new SOAPHeaderElement(qname);
            QName route = new QName("Route");
            SOAPHeaderElement routeEl = new SOAPHeaderElement(route);
            soapHeaderElement.addChildElement(routeEl);
            routeEl.addChildElement("Sender").setValue("30.3012");
            SimpleDateFormat df = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss.sss");
            routeEl.addChildElement("Time").setValue(df.format(new Date()));
            routeEl.addChildElement("ServCode").setValue("40.4001.InnovateProInfoReve");
            df = new SimpleDateFormat("yyyyMMddHHmmsssss");
            routeEl.addChildElement("MsgId").setValue("40.4001_" + df.format(new Date()));
            call.addHeader(soapHeaderElement);
            //ESB头部配置信息 end

            call.addParameter(new QName("http://tempuri.org/", "info"), org.apache.axis.encoding.XMLType.XSD_STRING, javax.xml.rpc.ParameterMode.IN); //参数类型设置
            call.setSOAPActionURI("http://tempuri.org/InnovateProInfoReve"); //接口定义的空间名
            call.setReturnType(org.apache.axis.encoding.XMLType.XSD_STRING);// 设置返回类型
            call.setUseSOAPAction(true);

            log.info("推送财务管理系统报文:" + paramStr);
            Object[] obj = new Object[] { paramStr }; // 给方法传递参数，并且调用方法
            String res = (String) call.invoke(obj);
            log.info("推送财务管理系统返回信息:" + res);
            log.info("==============给财务管理系统推送日志结束2======================");
            return res;
        } catch (Throwable e) {
            log.info("推送人力报错信息:" + e.getMessage());
            log.info("==============给财务管理系统推送日志结束2======================");
            log.info(e);
            return e.getMessage();
        }
    }

    public List<InnovativeInfo> getInfoByBudgetCoding(String budgetCoding) {
        return innovateBudgetInfodao.getInfoByBudgetCoding(budgetCoding);
    }

    /**
     * 通过key查询研发项目
     * @param key
     * @return
     */
    public InnovativeInfo findInfoByKey(String key) {
        return innovateBudgetInfodao.findInfoByKey(key);
    }

    public Map<String, Object> getPeople(String code) {
        Staff staff=null;
        String province=null;
        if (StringUtils.isNotEmpty(code)){
            staff = userCenterService.getStaff(code);
        }
        if (staff!=null){
            province=staff.getProvince();
        }
        Map<String, Object> map = new HashMap<String, Object>();
        List<Map<String,String>> mapList =new ArrayList<Map<String,String>>();
        List<InnovateConfigRole> innovateConfigRoleList = innovateConfigRoleService.getInnovateConfigRoleByDept(province, "项目经理");
        if (innovateConfigRoleList!=null&&innovateConfigRoleList.size()>0){
            String staffCode =  innovateConfigRoleList.get(0).getAccount();
            String staffName =  innovateConfigRoleList.get(0).getAccountName();
            String[] staffCodeSum = staffCode.split(",");
            String[] staffCodeName = staffName.split(",");
            for(int i=0;i<staffCodeSum.length;i++){
                Staff staff1 = userCenterService.getStaff(staffCodeSum[i]);
                if (staff1!=null) {
                    Map<String,String> letMap =new HashMap<String, String>();
                    letMap.put("id", staffCodeSum[i]);
                    letMap.put("name", staffCodeName[i]);
                    mapList.add(letMap);
                }
            }
            map.put("data",mapList);
        }

        return map;
    }

    /**
     * 查询项目经理数据
     * @param code
     * @return
     */
    public List<InnovateConfigRole> getProjectManager(String code) {
        Staff staff=null;
        String province=null;
        if (StringUtils.isNotEmpty(code)){
            staff = userCenterService.getStaff(code);
        }
        if (staff!=null){
            province=staff.getProvince();
        }
        Map<String, Object> map = new HashMap<String, Object>();
        List<Map<String,String>> mapList =new ArrayList<Map<String,String>>();
        List<InnovateConfigRole> innovateConfigRoleList = innovateConfigRoleService.getInnovateConfigRoleByDept(province, "项目经理");
        return innovateConfigRoleList;
    }


    /**
     * 推送财务点击事件方法
     * @param processId
     * @return
     */
    public Integer pushFinanceFailByProcessIdClick(Long processId){
        WebServiceLog webServiceLog = innovateBudgetSearchdao.getPushToFinaceFailByProcessId(processId);
        if (webServiceLog==null){
            webServiceLog = innovateBudgetSearchdao.getPushToFinaceFailByParentProcessId(processId);
        }
        if (webServiceLog!=null) {
            String dataFinance = webServiceLog.getRequest();
            String getWay = DemandUtil.getAppUrl("getWay.url");
            String ReveUrl = DemandUtil.getAppUrl("pushDataInnovateProInfoReve.url");
            //String jsonParam=JSON.toJSONString(map);//参数
            log.info("推送财务管理系统json数据"+dataFinance);
            String s = getPersonMessageService.httpUpdateGatewayPost(getWay+ReveUrl, dataFinance);
            webServiceLog.setCreateTime(new Date());
            webServiceLog.setRequest(dataFinance);
            webServiceLog.setRespose(s);
            webServiceLogService.update(webServiceLog);
            if (s.contains("ReturnCode")){
                Map retMsgMap = (Map) JSON.parse(s);
                String returnCode = (String) retMsgMap.get("ReturnCode");
                if("000".equals(returnCode)){
                    return 1;
                }else {
                    return 2;
                }
            }else {
                return 2;
            }
        }else {
            //获取表单编号
            ProcessInfo processInfo = processService.get(processId);
            Map<String, Object> map = new HashMap<String, Object>();//数据map集合
            Date create = processInfo.getCreate();//创建时间
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String Createtime = format.format(create);
            String SubjectCityNum = processInfo.getKey();//创新项目编码
            InnovativeInfo innovativeInfo = this.findMainInfoByProcessId(processInfo.getId());
            String SubjectCityName = innovativeInfo.getProjectname();//创新项目名称
            String creator = processInfo.getCreator();//发起人
            String RegionalCode=null;//地域编码
            Staff staff = userCenterService.getStaff(creator);
            if (staff!=null){
                String province=staff.getProvince();
                if (StringUtils.isNotEmpty(province)){
                    List<String> list = this.getRegionalCodeByProvince(province);
                    if (list.size()>0){
                        RegionalCode=list.get(0);
                    }
                }
            }
            map.put("SysCode","CX");
            map.put("RegionalCode",RegionalCode);
            map.put("SubjectCityNum",SubjectCityNum);
            map.put("SubjectCityName",SubjectCityName);
            map.put("Createtime",Createtime);
            String json = new Gson().toJson(map);
            String getWay = DemandUtil.getAppUrl("getWay.url");
            String ReveUrl = DemandUtil.getAppUrl("pushDataInnovateProInfoReve.url");
            //String jsonParam=JSON.toJSONString(map);//参数
            log.info("推送财务管理系统json数据"+json);
            String s = getPersonMessageService.httpUpdateGatewayPost(getWay+ReveUrl, json);
            log.info("给财务管理系统推送日志链接返回----------");
            log.info("财务管理系统返回的报文"+s);
            //WebService接口日志   type --> 0:财务成本性预算同步发送、1:同步结项状态发送、2:财务成本性预算同步接收、3:通过站址编码获取站址资源、4:站址资源数据发送给PMS、5:获取站址编码项目状态、6：公共库同步信息至创新管理平台、7：同步已支付的订单信息、8：创新结题查询财务状态接口 9:预算同步
            //11: hr推送数据到创新平台   12:创新数据推送人力  13:创新数据推送财务
            WebServiceLog webServiceLogNew = new WebServiceLog(processInfo.getId(),json , s, 13);
            webServiceLogService.save(webServiceLogNew);
            log.info("----------------------------给财务管理系统推送日志结束1--------------------------------------");
            if (s.contains("ReturnCode")){
                Map retMsgMap = (Map) JSON.parse(s);
                String returnCode = (String) retMsgMap.get("ReturnCode");
                if("000".equals(returnCode)){
                    return 1;
                }else {
                    return 2;
                }
            }else {
                return 2;
            }
        }
    }

    /**
     * 参与人数累计参与人员明细功能
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<String, Object>> queryParticipantNumberExport(Map<String, String> params, Integer pageNo, Integer pageSize) throws NotLoginException {
        String createStart = params.get("createStart");
        String professionLine = params.get("professionLine");
        String costType = params.get("costType");
        String createEnd = "";
        if (StringUtils.isNotBlank(createStart)) {
            String[] temp = createStart.split("至");
            createStart = temp[0];
            createEnd = temp[1];
        }
        params.put("createStart", createStart);
        params.put("createEnd", createEnd);
        String province = params.get("province") + "";
        if(StringUtils.isNotEmpty(province)){
            String[] provinceArray = province.split(",");
            List<String> childOrgIdList = new ArrayList<String>();
            for (String item : provinceArray) {
                List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(item);
                if(childOrgId != null && childOrgId.size()>0){
                    childOrgIdList.addAll(childOrgId);
                }
            }
            if(childOrgIdList != null){
                province = GetWhereInValuesSql("info.RESEARCHANDDEUNIT", childOrgIdList, 1000);
            }
            params.put("province", province);
        }
        String lineValues = innovatev4Projectservice.getMajorValues("专业条线", professionLine);
        String costTypeNew = innovatev4Projectservice.getMajorValues("项目支出类型", costType);//costType
        params.put("professionLine",lineValues);
        params.put("costType",costTypeNew);

        Staff staff = userCenterService.getCurrentStaff();
        logger.info("登录人账号："+staff.getCode()+",登录人省份："+staff.getProvince()+",登录人部门id："+staff.getDeptId());
        String loginAccount = staff.getCode();
        String loginProvince = "";
        String loginDeptId = "";

        List<String> manCostCanList = this.getManCostCanShow("创新项目综合查询");
        if(manCostCanList != null && manCostCanList.size()>0){
            for (String userCode : manCostCanList) {
                if(loginAccount.equals(userCode)){
                    loginAccount = "";
                    break;
                }
            }
        }
        if(StringUtils.isNotEmpty(loginAccount)){
            //创新项目立项各环节审批人
            List<InnovateConfigRole> innovateConfigRoleList2 = innovateConfigRoleService.getRole5("创新项目立项",loginAccount);
            if(innovateConfigRoleList2 != null){
                for(InnovateConfigRole innovateConfigRole : innovateConfigRoleList2){
                    if(StringUtils.isNotEmpty(innovateConfigRole.getAccount())){
                        String[] accounts = innovateConfigRole.getAccount().split(",");
                        for (String acc : accounts) {
                            if(loginAccount.equals(acc)){
                                loginProvince = staff.getProvince();
                                loginAccount = "";
                                break;
                            }
                        }
                    }
                    if(StringUtils.isNotEmpty(loginProvince)){
                        break;
                    }
                }
            }
        }

        if(StringUtils.isNotEmpty(loginProvince)){
            if("总部".equals(loginProvince)){
                loginDeptId = staff.getDeptId();
                loginProvince = "";
            }
        }

        params.put("loginAccount", loginAccount);
        params.put("loginProvince", loginProvince);
        params.put("loginDeptId", loginDeptId);
        params.put("currentAccount", staff.getCode());

        //查询出来的研发项目
        List<Map<String, Object>> list = innovateBudgetInfodao.InnovateBudgetRearchNew(params, pageNo, pageSize);
        //最终的集合
        List<Map<String, Object>> listALL = new ArrayList<Map<String, Object>>();
        if(list.size()>0){
            for (Map<String, Object> map : list) {
                String processId = map.get("PROCESS_ID") + "";
                //通过研发项目查询出来的参与人数集合
                List<Map<String, Object>> listNumber = workloadReportThresholdValueDao.queryParticipantNumber(Long.valueOf(processId));
                if(listNumber.size()>0){
                    for (Map<String, Object> numberMap : listNumber) {
                        numberMap.put("BUDGETCODING",map.get("BUDGETCODING"));
                    }
                }
                //累计参与人数集合添加到最终的集合
                listALL.addAll(listNumber);
            }
        }
        return listALL;
    }

    /**
     * 查询工作量的数据流程ID集合
     * @param processID
     * @return
     */
    public List<String> queryWorkLoadData(Long processID) {
       return innovateBudgetInfodao.queryWorkLoadData(processID);
    }

}
