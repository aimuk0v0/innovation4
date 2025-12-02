package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AuthorizedInventionPatentsDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuthorizedInventionPatentsTable;
import net.sf.json.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

/**
 * @author lizhancheng
 * @date 2024 11 18 上午 10:55
 */
@Service
@Transactional
public class AuthorizedInventionPatentsService extends BaseService<Serializable> {

    @Autowired
    private AuthorizedInventionPatentsDao authorizedInventionPatentsDao;
    @Override
    protected BaseDao<Serializable> getDao() {
        return null;
    }

    public JSONArray saveAwardData(List<Map<String,Object>> list, String processId) throws ParseException {
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        int num = authorizedInventionPatentsDao.queryData(processId);
        if (num > 0){
            authorizedInventionPatentsDao.deleteOldData(processId);
        }
        for (Map<String, Object> objectMap : list) {
            AuthorizedInventionPatentsTable authorizedInventionPatentsTable = new AuthorizedInventionPatentsTable();
            authorizedInventionPatentsTable.setProcessInfo_(Long.parseLong(processId));
            authorizedInventionPatentsTable.setApplicationNumber(objectMap.get("applicationNumber").toString());
            authorizedInventionPatentsTable.setTitle(objectMap.get("title").toString());
            authorizedInventionPatentsTable.setPatentType(objectMap.get("patentType").toString());
            authorizedInventionPatentsTable.setOriginalApplicant(objectMap.get("originalApplicant").toString());
            authorizedInventionPatentsTable.setApplicationDate(df.parse(objectMap.get("applicationDate").toString()));
            authorizedInventionPatentsTable.setAbstracts(objectMap.get("abstracts").toString());
            authorizedInventionPatentsTable.setCurrentApplicant(objectMap.get("currentApplicant").toString());
            authorizedInventionPatentsTable.setInventor(objectMap.get("inventor").toString());
            authorizedInventionPatentsTable.setAuthorizationDate(df.parse(objectMap.get("authorizationDate").toString()));
            authorizedInventionPatentsTable.setResponsibleUnit(objectMap.get("responsibleUnit").toString());
            authorizedInventionPatentsTable.setIsReviewed(objectMap.get("isReviewed").toString());
            authorizedInventionPatentsTable.setRightRequirementsNumber(objectMap.get("rightRequirementsNumber").toString());
            authorizedInventionPatentsTable.setSimilarPatentNumber(objectMap.get("similarPatentNumber").toString());
            authorizedInventionPatentsTable.setBattleNewClassification(objectMap.get("battleNewClassification").toString());
            authorizedInventionPatentsTable.setReferenceTimes(objectMap.get("referenceTimes").toString());
            authorizedInventionPatentsTable.setPatentWidth(objectMap.get("patentWidth").toString());
            authorizedInventionPatentsTable.setIpcClassificationNumber(objectMap.get("ipcClassificationNumber").toString());
            authorizedInventionPatentsTable.setPatentMaintenanceYears(objectMap.get("patentMaintenanceYears").toString());
            authorizedInventionPatentsTable.setAwardDeadline(df.parse(objectMap.get("awardDeadline").toString()));
            authorizedInventionPatentsDao.save(authorizedInventionPatentsTable);
        }
        return null;
    }
}
