package com.ultra.uflow.extend.innovatev4.workloadreport.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.workloadreport.dao.WorkloadChildDao;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.InnovateWorkloadReport;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.WorkloadChildInfo;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class WorkloadChildService extends BaseService<WorkloadChildInfo>{

	@Autowired
    private WorkloadChildDao workloadChildDao;

	
	private Logger logger = Logger.getLogger(WorkloadChildService.class);
	
	@Override
	protected BaseDao<WorkloadChildInfo> getDao() {
		return workloadChildDao;
	}
	
	/**
	 * 根据工单id，获取工作量数据
	 * @param processId
	 * @return
	 */
	public WorkloadChildInfo findInnovateInfoByProcessId(Long processId){
		return workloadChildDao.findInnovateInfoByProcessId(processId);
	}

	/**
	 * 通过流程ID查询主要成员的记录
	 * @param primaryProcessId
	 * @return
	 */
	public List<WorkloadChildInfo> getGroupMemberInfoByProcess(Long primaryProcessId) {
		return workloadChildDao.findMemebersByProcess(primaryProcessId);
	}

   public List<InnovateWorkloadReport> getLastMessage(Long processId,String flowName) {
		if ("工作量上报流程".equals(flowName)){
			List<InnovateWorkloadReport> reportList = workloadChildDao.getLastMessage(processId);
			if (reportList.size()>0){
				for (InnovateWorkloadReport workloadReport : reportList) {
					if (StringUtils.isEmpty(workloadReport.getMajor())){
						//通过账号查询最新填写的专业
						List<InnovateWorkloadReport> list = this.getMajor(workloadReport.getStaffAccount());
						if (list.size()>0){
							workloadReport.setMajor(list.get(0).getMajor());
						}
					}
				}
			}
			return reportList;
		}else {
			List<InnovateWorkloadReport> reportListChild = workloadChildDao.getLastMessageTwo(processId);
			if (reportListChild.size()>0){
				for (InnovateWorkloadReport workloadReport : reportListChild) {
					if (StringUtils.isEmpty(workloadReport.getMajor())){
						//通过账号查询最新填写的专业
						List<InnovateWorkloadReport> list = this.getMajor(workloadReport.getStaffAccount());
						if (list.size()>0){
							workloadReport.setMajor(list.get(0).getMajor());
						}
					}
				}
			}
			return reportListChild;
		}

   }

	public List<InnovateWorkloadReport> getMajor(String account) {
		return workloadChildDao.getMajor(account);
	}

	}
