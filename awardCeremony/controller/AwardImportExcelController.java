package com.ultra.uflow.extend.innovatev4.awardCeremony.controller;

import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuthorizedInventionPatentsService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.PromotionStatusTechnologicalAchievementsService;
import com.ultra.uflow.extend.innovatev4.importExcel.util.AwardImportExcelUtil;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * @author lizhancheng
 * @date 2024 11 15 下午 07:31
 */
@Controller
@RequestMapping(value = "/multipartFile/AwardImportExcelController.do")
public class AwardImportExcelController {
    @Autowired
    private AuthorizedInventionPatentsService authorizedInventionPatentsService;
    @Autowired
    private PromotionStatusTechnologicalAchievementsService promotionStatusTechnologicalAchievementsService;

    @ResponseBody
    @RequestMapping(params = "method=importExcel")
    public Map<String,Object> importExcel(@RequestParam(value = "file") MultipartFile file, HttpServletRequest request) throws Exception {
        String processId = request.getParameter("processId");
        Map<String, Object> map = AwardImportExcelUtil.excelFileToObject(file);
        //返回的结果集
        JSONObject result = new JSONObject();
        System.out.println(map);
        if (map.size()>1){
            //size大于1表示有报错信息
            result.put("status", "error");
            result.put("message", map.get("message"));
        }else {
            List<Map<String,Object>> list = (List) map.get("values");
            if (file.getOriginalFilename().contains("授权发明专利清单")){
                JSONArray jsonArray = authorizedInventionPatentsService.saveAwardData(list, processId);
                result.put("values", jsonArray);
            }else if (file.getOriginalFilename().contains("科技成果推广状态清单")){
                JSONArray jsonArray =  promotionStatusTechnologicalAchievementsService.saveAwardData(list,processId);
                result.put("values", jsonArray);
            }

        }
        return result;
    }

}
