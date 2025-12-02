package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service;


import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.extend.innovate.achievementexhibition.model.InnovateAchiveExtension;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovate.extend.service.InnovateConfigRoleService;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.dao.InnovateDeclareInfoDao;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.InnovateDeclareInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateBudgetInfodao;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateSiteDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateSite;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.Innovatev4Projectservice;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.apache.cxf.jaxrs.client.Client;
import org.hibernate.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStreamReader;
import java.security.PublicKey;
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
public class InnovateDeclareInfoService extends BaseService<InnovateDeclareInfo> {
    private static final SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
    @Autowired
    private InnovateDeclareInfoDao innovateDeclareInfoDao;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private InnovateConfigRoleService innovateConfigRoleService;
    @Autowired
    private InnovateBudgetInfodao innovateBudgetInfodao;
    @Autowired
    private InnovateBudgetInfoService innovateBudgetInfoService;
    @Autowired
    private Innovatev4Projectservice innovatev4Projectservice;

    @Override
    protected BaseDao<InnovateDeclareInfo> getDao() {
        return innovateDeclareInfoDao;
    }


    public void saveOrUpdate(InnovateDeclareInfo entity) {
        innovateDeclareInfoDao.saveOrUpdate(entity);
    }

    /**
     * 通过流程ID查询申报业务数据
     * @param processId
     * @return
     */
    public InnovateDeclareInfo getDataOne(Long processId) {
        return innovateDeclareInfoDao.getDataOne(processId);
    }



    public Map<String, Object> getPeopleData(String code,String type) {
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
        List<InnovateConfigRole> innovateConfigRoleList=null;
        if ("业务组长".equals(type)){
            innovateConfigRoleList= innovateConfigRoleService.getInnovateConfigRoleByDept(province,  "业务组长");
        }else {
            innovateConfigRoleList= innovateConfigRoleService.getInnovateConfigRoleByDept(province,  "部门总经理");
        }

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
    //生成创新项目申报流程编码
    public  String  createKey(String user){
        //设置编号

        StringBuilder nextSerial = new StringBuilder();
        nextSerial.append("DX-");
        //根据省分 获取省分code
        Staff staff = userCenterService.getStaff(user);
        Properties sp = new Properties();
        String province=null;
        try {
            province = staff.getProvince();
            //province="湖南省";
            if (StringUtils.isNotBlank(province)) {
                province = province.replace("省", "");

                //解决乱码问题
                sp.load(new InputStreamReader(Client.class.getClassLoader().getResourceAsStream("provinceCode.properties"), "UTF-8"));
                String provinceCode = sp.getProperty(province);
                nextSerial.append(provinceCode);
            }
        } catch (Exception e) {
            throw new RuntimeException("生成编号出错");
        }
        if (StringUtils.isNotBlank(province)) {
            nextSerial.append("-");
        }
        nextSerial.append(format.format(new Date()));
        nextSerial.append("-");
        Integer number=1;
        InnovateDeclareInfo innovateDeclareInfo = innovateDeclareInfoDao.getDataOneOrder(nextSerial.toString());
        if (innovateDeclareInfo!=null){
            String key = innovateDeclareInfo.getKey_();
            if (key==null){
                nextSerial.append(number);
            }else {
                int lastIndex = key.lastIndexOf("-");
                String result = key.substring(lastIndex + 1);
                number=Integer.valueOf(result)+1;
                nextSerial.append(number);
            }

        }else {
            nextSerial.append(number);
        }
        return nextSerial.toString();
    }

    public Page<HashMap<String, Object>> innovateDeclareQuery(Map<String, String> params, int pageNo, int pageSize) throws NotLoginException {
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
                province = this.GetWhereInValuesSql("info.RESEARCHANDDEUNIT", childOrgIdList, 1000);
            }
            params.put("province", province);
        }
        Staff staff = userCenterService.getCurrentStaff();
        logger.info("登录人账号："+staff.getCode()+",登录人省份："+staff.getProvince()+",登录人部门id："+staff.getDeptId());
        String loginAccount = staff.getCode();
        String loginDeptId = "";

        List<String> manCostCanList = innovateBudgetInfoService.getManCostCanShow("创新项目综合查询");
        if(manCostCanList != null && manCostCanList.size()>0){
            for (String userCode : manCostCanList) {
                if(loginAccount.equals(userCode)){
                    loginAccount = "";
                    break;
                }
            }
        }
        params.put("loginAccount", loginAccount);

        loginDeptId = staff.getDeptId();
        if(StringUtils.isNotEmpty(loginDeptId)){
            params.put("loginDeptId", loginDeptId);

        }

        int totalCount = innovateDeclareInfoDao.preQueryCount(params);
        List<Map<String, Object>> list = innovateDeclareInfoDao.preQuery(params, pageNo, pageSize);
        return new Page(pageNo, pageSize, totalCount, list);
    }

    public List<HashMap<String, Object>> innovateDeclareQueryExportData(Map<String, String> params, Integer pageNo, Integer pageSize) throws NotLoginException {
        pageNo = 1;
        pageSize = 100000;
        String activityCostType = params.get("costType");//研发项目支出类型
        String costType = innovatev4Projectservice.getMajorValues("项目支出类型", activityCostType);
        params.put("costType",costType);
        String createTime = params.get("createStart");//查询开始日期
        String createEnd = "";
        if (StringUtils.isNotBlank(createTime)) {
            String[] temp = createTime.split("至");
            createTime = temp[0];
            createEnd = temp[1];
        }
        params.put("createStart", createTime);
        params.put("createEnd", createEnd);
        return this.innovateDeclareQuery(params,pageNo, pageSize).getData();
    }

    public  String GetWhereInValuesSql(String column, List<String> values,int num) {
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

    public Page<HashMap<String, Object>> innovateDeclareResultQuery(Map<String, String> params, int pageNo, int pageSize) throws NotLoginException {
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
                province = this.GetWhereInValuesSql("info.RESEARCHANDDEUNIT", childOrgIdList, 1000);
            }
            params.put("province", province);
        }
        Staff staff = userCenterService.getCurrentStaff();
        logger.info("登录人账号："+staff.getCode()+",登录人省份："+staff.getProvince()+",登录人部门id："+staff.getDeptId());
        String loginAccount = staff.getCode();
        String loginDeptId = "";

        List<String> manCostCanList = innovateBudgetInfoService.getManCostCanShow("创新项目综合查询");
        if(manCostCanList != null && manCostCanList.size()>0){
            for (String userCode : manCostCanList) {
                if(loginAccount.equals(userCode)){
                    loginAccount = "";
                    break;
                }
            }
        }
        params.put("loginAccount", loginAccount);

        loginDeptId = staff.getDeptId();
        if(StringUtils.isNotEmpty(loginDeptId)){
            params.put("loginDeptId", loginDeptId);

        }

        int totalCount = innovateDeclareInfoDao.preQueryResultCount(params);
        List<Map<String, Object>> list = innovateDeclareInfoDao.preQueryResult(params, pageNo, pageSize);
        return new Page(pageNo, pageSize, totalCount, list);
    }

    public List<HashMap<String, Object>> innovateDeclareQueryResultExportData(Map<String, String> params, Integer pageNo, Integer pageSize) throws NotLoginException {
        pageNo = 1;
        pageSize = 100000;
        String createTime = params.get("createStart");//查询开始日期
        String createEnd = "";
        if (StringUtils.isNotBlank(createTime)) {
            String[] temp = createTime.split("至");
            createTime = temp[0];
            createEnd = temp[1];
        }
        params.put("createStart", createTime);
        params.put("createEnd", createEnd);
        return this.innovateDeclareResultQuery(params,pageNo, pageSize).getData();
    }

    /**
     * 待评审项目查询
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    public Page<HashMap<String, Object>> expertReviewQuery(Map<String, String> params, int pageNo, int pageSize) throws NotLoginException {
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
                province = this.GetWhereInValuesSql("info.RESEARCHANDDEUNIT", childOrgIdList, 1000);
            }
            params.put("province", province);
        }

        int totalCount = innovateDeclareInfoDao.expertReviewCount(params);
        List<Map<String, Object>> list = innovateDeclareInfoDao.expertReviewResult(params, pageNo, pageSize);
        return new Page(pageNo, pageSize, totalCount, list);
    }

    /**
     * 待评审项目查询导出
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    public List<HashMap<String, Object>> expertReviewExportData(Map<String, String> params, Integer pageNo, Integer pageSize) throws NotLoginException {
        pageNo = 1;
        pageSize = 100000;
        return this.expertReviewQuery(params,pageNo, pageSize).getData();
    }

    public List<Map<String, Object>> getMaterialByProcessId(String processIds) {
        String data = this.formatProcessIds(processIds);
        return innovateDeclareInfoDao.getMaterialByProcessId(data);
    }


        /**
         * 将逗号分隔的字符串处理成 '1','2' 格式
         * @param processIds 逗号分隔的字符串
         * @return 处理后的字符串
         */
        public  String formatProcessIds(String processIds) {
            if (processIds == null || processIds.trim().isEmpty()) {
                return "";
            }

            // 分割字符串
            String[] ids = processIds.split(",");

            // 使用StringBuilder提高性能
            StringBuilder result = new StringBuilder();

            for (int i = 0; i < ids.length; i++) {
                // 去除每个ID前后的空格
                String id = ids[i].trim();
                if (!id.isEmpty()) {
                    result.append("'").append(id).append("'");
                    // 如果不是最后一个元素，添加逗号分隔
                    if (i < ids.length - 1) {
                        result.append(",");
                    }
                }
            }

            return result.toString();
        }

}
