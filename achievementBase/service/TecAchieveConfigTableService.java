package com.ultra.uflow.extend.innovatev4.achievementBase.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.extrafunc.po.RspBody;
import com.ultra.uflow.extend.innovatev4.achievementBase.controller.TecAchieveConfigTableController;
import com.ultra.uflow.extend.innovatev4.achievementBase.dao.TecAchieveConfigTableDao;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.TecAchieveConfigTable;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.model.Staff4Sv;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.jbpm.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:配置
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional
public class TecAchieveConfigTableService extends BaseService<TecAchieveConfigTable> {
    private static Logger logger = Logger.getLogger(TecAchieveConfigTableService.class);
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");

    @Autowired
    private TecAchieveConfigTableDao tecAchieveConfigTableDao;
    @Autowired
    private UserCenterService userCenterService;
    @Override
    protected BaseDao<TecAchieveConfigTable> getDao() {
        return tecAchieveConfigTableDao;
    }



    public List<HashMap<String,List<String>>> getData(){
        List<HashMap<String, List<String>>> list = new ArrayList<HashMap<String, List<String>>>();
        List<String> values = tecAchieveConfigTableDao.listDomainValues();

    // 每5个值分为一组
        int groupSize = 5;
        for (int i = 0; i < values.size(); i += groupSize) {
            HashMap<String, List<String>> map = new HashMap<String, List<String>>();
            List<String> group = new ArrayList<String>();

            // 获取当前组的5个值（或不足5个）
            int end = Math.min(i + groupSize, values.size());
            for (int j = i; j < end; j++) {
                group.add(values.get(j));
            }
            String key =  (i / groupSize + 1)+"";
            map.put(key, group);
            list.add(map);
        }
        return list;
    }

    public TecAchieveConfigTable queryConfigPerson(String unitId) {
        return tecAchieveConfigTableDao.queryConfigPerson(unitId);
    }

    public Page listtecAchieveConfigTable(String deptId, String expertCode,int pageNo, int pageSize,String type) {
        try {

            Page<HashMap<String, Object>> page = tecAchieveConfigTableDao.listtecAchieveConfigTable(deptId,expertCode,pageNo,pageSize,type);
            List<HashMap<String, Object>> data = page.getData();
          if (data!=null&&data.size()>0){
             for ( HashMap<String, Object> date:data){
                 String expert_code = (String) date.get("EXPERT_CODE");
                 Staff staff = userCenterService.getStaff(expert_code);
                 date.put("userOrgCode",staff.getUserOrgs());
             }
          }
            logger.info("数据查询"+page.toString());
            return page;
        }catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }


    /**
     * @param ids
     * @return
     */
    public String deleteConfig(String id) {

       try {
           tecAchieveConfigTableDao.deleteConfigById(Long.parseLong(id));
           return "0";
       }catch (Exception e){
            e.printStackTrace();
            return "false";
       }

    }

    /**
     *
     * @param tecAchieveConfigTable
     * @return
     */
    public RspBody saveConfig(TecAchieveConfigTable tecAchieveConfigTable) {
        RspBody<Object> rspBody = null;
        try {
           Staff staff = userCenterService.getStaff(tecAchieveConfigTable.getExpertCode());
           tecAchieveConfigTable.setExpertName(staff.getName());
           if(!tecAchieveConfigTable.getType_().equals("科创管理员")){
               //查询单位名称
               String  orgName= tecAchieveConfigTableDao.findOrgName(tecAchieveConfigTable.getDeptId());
               tecAchieveConfigTable.setDeptName(orgName);

           }
           tecAchieveConfigTable.setStates("0");
            //查询该单位下面是否有接口人
            TecAchieveConfigTable table= tecAchieveConfigTableDao.findByDeptId(tecAchieveConfigTable.getDeptId(),tecAchieveConfigTable.getType_());
            if(table!=null){
                rspBody = new RspBody<Object>(500, "该单位是已存在接口人记录", null);
                return rspBody;

            }else {
                tecAchieveConfigTableDao.save(tecAchieveConfigTable);
                rspBody = new RspBody<Object>(200, "保存成功", null);
                return rspBody;
            }
        }catch (Exception e){
            e.printStackTrace();

        }
        return rspBody;

    }

    public RspBody updateConfig(TecAchieveConfigTable tecAchieveConfigTable) {
        RspBody<Object> rspBody = null;
        Staff staff = userCenterService.getStaff(tecAchieveConfigTable.getExpertCode());
        //查询人员
        tecAchieveConfigTable.setExpertName(staff.getName());
        //设置状态
        tecAchieveConfigTable.setStates("0");
        try {
            //查询单位名称
            if(!"科创管理员".equals(tecAchieveConfigTable.getType_())){
                String  orgName= tecAchieveConfigTableDao.findOrgName(tecAchieveConfigTable.getDeptId());
                tecAchieveConfigTable.setDeptName(orgName);
            }else{
                tecAchieveConfigTable.setDeptName("科创管理员");
            }

         //   TecAchieveConfigTable table= tecAchieveConfigTableDao.findByDeptIdOne(tecAchieveConfigTable.getDeptId(),tecAchieveConfigTable.getType_(),tecAchieveConfigTable.getExpertCode());
            TecAchieveConfigTable table= tecAchieveConfigTableDao.findByDeptId(tecAchieveConfigTable.getDeptId(),tecAchieveConfigTable.getType_());
            if(table!=null){
               if(!table.getId_().equals(tecAchieveConfigTable.getId_())) {
                 rspBody = new RspBody<Object>(500, "该单位是已存在接口人记录", null);
                   return rspBody;
               }
                //查询该单位下面是否有接口人
                tecAchieveConfigTableDao.update(tecAchieveConfigTable);
                rspBody = new RspBody<Object>(200, "更新成功", null);
            }else {
                //查询该单位下面是否有接口人
                tecAchieveConfigTableDao.update(tecAchieveConfigTable);
                rspBody = new RspBody<Object>(200, "更新成功", null);
            }
        }catch (Exception e){
            e.printStackTrace();

        }
        return rspBody;
    }

    public TecAchieveConfigTable queryConfigPersonByType(String type) {
        return tecAchieveConfigTableDao.queryConfigPersonByType(type);
    }

    public TecAchieveConfigTable findByDeptId(String deptId, String type) {
        return tecAchieveConfigTableDao.findByDeptId(deptId,type);
    }


}
