package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.dao.ContractFileDao;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractFile;
import com.ultra.uflow.module.file.model.Attach;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author lsl
 */
@Service
public class ContractFileService extends BaseService<ContractFile> {

    @Autowired
    private ContractFileDao contractFileDao;
    @Override
    protected BaseDao<ContractFile> getDao() {
        return contractFileDao;
    }

    //根据合同ID、附件字段名查询查询附件
    public List<Attach> getAttachByProcessInfo(String contractId) {
        ArrayList<Attach> attachList = new ArrayList<Attach>();
        List<ContractFile> contractFileList = contractFileDao.getContractFileByContractId(Long.valueOf(contractId));
        for (ContractFile contractFile : contractFileList) {
            Long attachId = contractFile.getAttachId();
            Attach attach = contractFileDao.getAttachByAttachId(attachId);
            attachList.add(attach);
        }
        return attachList;
    }

    public void addToExtProcessAttach(String fileId, String contractId, String fileName) {
        if (fileId != null && !fileId.equals("") && fileName != null && !fileName.equals("") && contractId != null && !contractId.equals("")) {
            ContractFile contractFile = new ContractFile();
            contractFile.setContractId(Long.valueOf(contractId));
            contractFile.setCreateTime(new Date());
            contractFile.setAttachId(Long.valueOf(fileId));
            contractFile.setFileName(fileName);
            contractFile.setStates("1");
            contractFileDao.save(contractFile);
        }
    }

    public void deleteContractFile(String attachId) {
        if (StringUtils.isNotEmpty(attachId)) {
            ContractFile contractFile = contractFileDao.getContractFileByAttachId(Long.valueOf(attachId));
            if (contractFile != null){
                contractFile.setStates("2");
                contractFileDao.update(contractFile);
            }
        }
    }

    public List<ContractFile> getContractFileByContractId(Long contractId) {
        List<ContractFile> contractFileList = contractFileDao.getContractFileByContractId(contractId);
        return contractFileList;
    }
}
