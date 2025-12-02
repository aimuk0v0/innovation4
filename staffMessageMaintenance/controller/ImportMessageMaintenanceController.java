package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.controller;

import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.ImportMessageMaintenanceService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.MessageMaintenanceService;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:总工信息维护流程-excel导入
 * </p>
 *
 * @author liZhiRong
 */
@Controller
@RequestMapping(value = "/multipartFile/importMessageExcelController.do")
public class ImportMessageMaintenanceController {

    @Autowired
    private ImportMessageMaintenanceService importMessageMaintenanceService;
    @Autowired
    private MessageMaintenanceService messageMaintenanceService;

    /**
     * 项目信息导入
     * @param file
     * @return
     * @throws Exception
     */
    @ResponseBody
    @RequestMapping(params = "method=importProjectInformationExcel")
    public Map<String,Object> importProjectInformationExcel(@RequestParam("file") MultipartFile file)  throws Exception  {
        JSONObject result = new JSONObject();
        JSONArray jsonArray = importMessageMaintenanceService.readFileToObject(file,"项目信息");
        for (int i = 0; i < jsonArray.size(); i++) {
            String companyProject = jsonArray.getJSONObject(i).get("companyProject").toString();
            if (StringUtils.isNotEmpty(companyProject) && companyProject.equals("是")){
                String projectKey = jsonArray.getJSONObject(i).get("projectKey").toString();
                String projectName = jsonArray.getJSONObject(i).get("projectName").toString();
                List<Map<String, String>> list = messageMaintenanceService.checkProjectNameKey(projectName,projectKey);
                if (list.size()==0){
                    result.put("errorMessage", "导入文件中第"+(i+1)+"条数据的项目名称与研发项目编号不匹配，请与创新平台项目中的信息保持一致。");
                    break;
                }
            }
        }
        result.put("values", jsonArray);
        result.put("status", "success");
        return result;
    }

    /**
     * 授权发明专利信息导入
     * @param file
     * @return
     * @throws Exception
     */
    @ResponseBody
    @RequestMapping(params = "method=importInventionPatentExcel")
    public Map<String,Object> importInventionPatentExcel(@RequestParam("file") MultipartFile file)  throws Exception  {
        JSONObject result = new JSONObject();
        JSONArray jsonArray = importMessageMaintenanceService.readFileToObject(file,"授权发明专利信息");
        result.put("values", jsonArray);
        result.put("status", "success");
        return result;
    }

    /**
     * 授权发明专利信息导入
     * @param file
     * @return
     * @throws Exception
     */
    @ResponseBody
    @RequestMapping(params = "method=importAwardInformationExcel")
    public Map<String,Object> importAwardInformationExcel(@RequestParam("file") MultipartFile file)  throws Exception  {
        JSONObject result = new JSONObject();
        JSONArray jsonArray = importMessageMaintenanceService.readFileToObject(file,"获奖信息");
        result.put("values", jsonArray);
        result.put("status", "success");
        return result;
    }
}
