package com.ultra.uflow.extend.innovatev4.importExcel.controller;

import com.ultra.uflow.extend.innovatev4.importExcel.util.ImportExcelUtil;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/*
 * @description:excel导入
 * @author: minghui
 * @date: 2022/8/19 14:38
 **/
@Controller
@RequestMapping(value = "/multipartFile/importExcelController.do")
public class ImportExcelController {

    @ResponseBody
    @RequestMapping(params = "method=importExcel")
    public Map<String,Object> importExcel(@RequestParam(value = "file") MultipartFile file) throws Exception {
        return ImportExcelUtil.excelFileToObject(file);
    }
}
