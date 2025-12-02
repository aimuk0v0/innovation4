package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.ChiefEngineerDetailsLogDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ChiefEngineerDetailsLog;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
@Service
@Transactional
public class ChiefEngineerDetailsLogService extends BaseService<ChiefEngineerDetailsLog> {

    @Autowired
    private ChiefEngineerDetailsLogDao chiefEngineerDetailsLogDao;

    @Override
    protected BaseDao<ChiefEngineerDetailsLog> getDao() {
        return chiefEngineerDetailsLogDao;
    }

    /**
     * 导出操作记录
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> zgDetailsLogExportData(Map<String, String> params, Integer pageNo, Integer pageSize){
        String intoTime = params.get("intoTime");//入库时间
        String intoTimeEnd =null;
        if (StringUtils.isNotBlank(intoTime)){
            if (intoTime.contains("至")){
                String[] temp = intoTime.split("至");
                intoTime = temp[0];
                intoTimeEnd = temp[1];
            }
        }
        params.put("intoTime",intoTime);
        params.put("intoTimeEnd",intoTimeEnd);
        List<Map<Object, Object>> zgDetailsLogExportData = chiefEngineerDetailsLogDao.zgDetailsLogExportData(params);
        return zgDetailsLogExportData;
    }
}
