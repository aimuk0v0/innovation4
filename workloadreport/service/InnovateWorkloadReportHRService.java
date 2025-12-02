package com.ultra.uflow.extend.innovatev4.workloadreport.service;



import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;

import com.ultra.uflow.common.service.BaseService;

import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovate.extend.service.InnovateConfigRoleService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.workloadreport.dao.InnovateWorkloadReportDao;
import com.ultra.uflow.extend.innovatev4.workloadreport.dao.InnovateWorkloadReportHRDao;

import com.ultra.uflow.extend.innovatev4.workloadreport.model.InnovateWorkloadReportHr;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import java.util.Map;

@Service
@Transactional
public class InnovateWorkloadReportHRService extends BaseService<InnovateWorkloadReportHr>{

	@Autowired
    private InnovateWorkloadReportHRDao innovateWorkloadReportHRDao;
	@Autowired
	private InnovateWorkloadReportDao innovateWorkloadReportDao;
	@Autowired
	private UserCenterService userCenterService;
	@Autowired
	private InnovateConfigRoleService innovateConfigRoleService;
	@Autowired
	private InnovateBudgetInfoService innovateBudgetInfoService;
	
	@Override
	protected BaseDao<InnovateWorkloadReportHr> getDao() {
		return innovateWorkloadReportHRDao;
	}

	/**
	 * 通过预算编号查询
	 * @param ProjectCode
	 * @return
	 */
	public List<InnovateWorkloadReportHr> getProjectCode(String ProjectCode){
		return innovateWorkloadReportHRDao.getProjectCode(ProjectCode);
	}

	public List<Map<Object, Object>> InnovateBudgeExcelExportData(Map<String, String> params, Integer pageNo, Integer pageSize) throws NotLoginException {

		Staff staff = userCenterService.getCurrentStaff();
		logger.info("登录人账号："+staff.getCode()+",登录人省份："+staff.getProvince()+",登录人部门id："+staff.getDeptId());
		String loginAccount = staff.getCode();
		String loginProvince = "";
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

		return innovateWorkloadReportDao.getWorkloadFile(pageNo, pageSize, params);
	}

	/**
	 * 通过项目 编码,上报月份,省分
	 * @param projectCode
	 * @param reportMonth
	 * @param region
	 * @return
	 */
	public List<InnovateWorkloadReportHr> getHRListData(String projectCode,String reportMonth,String region) {
		return innovateWorkloadReportHRDao.getHRListData(projectCode, reportMonth, region);
	}

}
