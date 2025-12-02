package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * <p>
 * Description:Description:做这个的目的：总工信息维护流程下-项目信息、授权发明专利信息、获奖信息三个组件的excel导入
 * </p>
 *
 * @author liZhiRong
 */
@Service
@Transactional
public class ImportMessageMaintenanceService extends BaseService<Serializable> {
    @Override
    protected BaseDao<Serializable> getDao() {
        return null;
    }

    public JSONArray readFileToObject(MultipartFile file,String componentName){
        InputStream is = null;
        Workbook workbook = null;
        try {
            //  创建excel工作簿（workbook）
            is = file.getInputStream();
            //获取文件名
            String fileName = file.getOriginalFilename();
            if (fileName.endsWith(".xls")) {
                //POIFSFileSystem类对象可以把Excel文件作为数据流来进行传入传出。
                POIFSFileSystem fileSystem = new POIFSFileSystem(file.getInputStream());
                //创建一个workbook
                workbook = new HSSFWorkbook(fileSystem);
            } else if (fileName.endsWith(".xlsx")) {
                InputStream inputStream = file.getInputStream();
                workbook = new XSSFWorkbook(inputStream);
            }

            // 2. 获取要解析的工作表（sheet）
            Sheet sheet = workbook.getSheetAt(0); // 获取第一个sheet

            // 3. 获取表格中的每一行，排除表头，从第二行开始
            JSONArray finallyArray2 = new JSONArray();
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i); // 获取第i行
                //列不为空
                if (row != null) {
                    JSONObject aJo= new JSONObject();
                    if (componentName.equals("项目信息")){
                        //获取单元格
                        Cell cell0 = row.getCell(0);
                        Cell cell1 = row.getCell(1);
                        Cell cell2 = row.getCell(2);
                        Cell cell3 = row.getCell(3);
                        Cell cell4 = row.getCell(4);
                        Cell cell5 = row.getCell(5);
                        Cell cell6 = row.getCell(6);
                        Cell cell7 = row.getCell(7);
                        Cell cell8 = row.getCell(8);
                        Cell cell9 = row.getCell(9);
                        //单元格不为空
                        if (cell0 != null && cell1 != null) {
                            //项目名称
                            String projectKey = getCellValue(cell0);
                            aJo.put("projectKey", projectKey);
                            //项目名称
                            String projectName = getCellValue(cell1);
                            if (projectName.length()>250){
                                projectName = projectName.substring(0,250);
                            }
                            aJo.put("projectName", projectName);
                            //是否属于公司项目
                            String companyProject = getCellValue(cell2);
                            aJo.put("companyProject", companyProject);
                            //项目立项计划日期
                            SimpleDateFormat sdfOutput  = new SimpleDateFormat("yyyy-MM-dd");
                            if (cell3 != null){
                                try {
                                    Date date = cell3.getDateCellValue(); // 获取日期值
                                    String formattedDate = sdfOutput.format(date);
                                    aJo.put("projectPlanDate", formattedDate);
                                }catch (Exception e){
                                    aJo.put("projectPlanDate", "");
                                }
                            }
                            //项目立项完成日期
                            if (cell4 != null){
                                try {
                                    Date date3 = cell4.getDateCellValue(); // 获取日期值
                                    String projectCompleteDate = sdfOutput.format(date3);
                                    aJo.put("projectCompleteDate", projectCompleteDate);
                                }catch (Exception e){
                                    aJo.put("projectCompleteDate", "");
                                }
                            }
                            //项目结项计划日期
                            if (cell5 != null){
                                try {
                                    Date date4 = cell5.getDateCellValue(); // 获取日期值
                                    String conclusionPlanDate = sdfOutput.format(date4);
                                    aJo.put("conclusionPlanDate", conclusionPlanDate);
                                }catch (Exception e){
                                    aJo.put("conclusionPlanDate", "");
                                }

                            }
                            //项目结项完成日期
                            if (cell6 != null){
                                try {
                                    Date date5 = cell6.getDateCellValue(); // 获取日期值
                                    String conclusionCompleteDate = sdfOutput.format(date5);
                                    aJo.put("conclusionCompleteDate", conclusionCompleteDate);
                                }catch (Exception e){
                                    aJo.put("conclusionCompleteDate", "");
                                }
                            }

                            //攻关领域
                            String stringCellValue6 = getCellValue(cell7);
                            aJo.put("keyResearchAreas", stringCellValue6);
                            //项目类型
                            String stringCellValue7 = getCellValue(cell8);
                            aJo.put("projectType", stringCellValue7);
                            //项目归属业务
                            String stringCellValue8 = getCellValue(cell9);
                            aJo.put("projectOwnershipBusiness", stringCellValue8);
                            finallyArray2.add(aJo);
                        }
                    }else if (componentName.equals("授权发明专利信息")){
                        Cell cell0 = row.getCell(0);
                        Cell cell1 = row.getCell(1);
                        Cell cell2 = row.getCell(2);
                        Cell cell3 = row.getCell(3);
                        Cell cell4 = row.getCell(4);
                        Cell cell5 = row.getCell(5);//发明人
                        Cell cell6 = row.getCell(6);//授权日
                        Cell cell7 = row.getCell(7);//简单法律状态
                        //单元格不为空
                        if (cell0 != null) {
                            //申请号
                            String applicationNumber = getCellValue(cell0);
                            if (applicationNumber.length()>250){
                                applicationNumber = applicationNumber.substring(0,250);
                            }
                            aJo.put("applicationNumber", applicationNumber);
                            //标题
                            String projectTitle = getCellValue(cell1);
                            if (projectTitle.length()>250){
                                projectTitle = projectTitle.substring(0,250);
                            }
                            aJo.put("projectTitle", projectTitle);
                            //原始申请(专利权)人
                            String originalApplicant = getCellValue(cell2);
                            if (originalApplicant.length()>250){
                                originalApplicant = originalApplicant.substring(0,250);
                            }
                            aJo.put("originalApplicant", originalApplicant);
                            SimpleDateFormat sdfOutput  = new SimpleDateFormat("yyyy-MM-dd");
                            //申请日
                            if (cell3 != null){
                                try {
                                    Date date3 = cell3.getDateCellValue(); // 获取日期值
                                    String filingDate = sdfOutput.format(date3);
                                    aJo.put("filingDate", filingDate);
                                }catch (Exception e){
                                    aJo.put("filingDate", "");
                                }

                            }
                            //当前第一申请(专利权)人
                            String firstApplicant = getCellValue(cell4);
                            if (firstApplicant.length()>250){
                                firstApplicant = firstApplicant.substring(0,250);
                            }
                            aJo.put("firstApplicant", firstApplicant);
                            //发明人
                            String inventor = getCellValue(cell5);
                            if (inventor.length()>250){
                                inventor = inventor.substring(0,250);
                            }
                            aJo.put("inventor", inventor);
                            //授权日
                            if (cell6 != null){
                                try {
                                    Date date6 = cell6.getDateCellValue(); // 获取日期值
                                    String grantDate = sdfOutput.format(date6);
                                    aJo.put("grantDate", grantDate);
                                }catch (Exception e){
                                    aJo.put("grantDate", "");
                                }
                            }
                            //简单法律状态
                            String simpleLegalStatus = getCellValue(cell7);
                            aJo.put("simpleLegalStatus", simpleLegalStatus);
                            finallyArray2.add(aJo);
                        }
                    }else if (componentName.equals("获奖信息")){
                        Cell cell0 = row.getCell(0);
                        Cell cell1 = row.getCell(1);
                        Cell cell2 = row.getCell(2);
                        Cell cell3 = row.getCell(3);
                        Cell cell4 = row.getCell(4);
                        Cell cell5 = row.getCell(5);
                        Cell cell6 = row.getCell(6);
                        Cell cell7 = row.getCell(7);
                        Cell cell8 = row.getCell(8);
                        Cell cell9 = row.getCell(9);
                        Cell cell10 = row.getCell(10);
                        //单元格不为空
                        if (cell0 != null) {
                            //单位名称
                            String unitName = getCellValue(cell0);
                            if (unitName.length()>250){
                                unitName = unitName.substring(0,250);
                            }
                            aJo.put("unitName", unitName);
                            //所属类别
                            String category = getCellValue(cell1);
                            aJo.put("category", category);
                            //项目名称
                            String projectName = getCellValue(cell2);
                            if (projectName.length()>250){
                                projectName = projectName.substring(0,250);
                            }
                            aJo.put("projectName", projectName);
                            //奖项级别
                            String awardLevel = getCellValue(cell3);
                            aJo.put("awardLevel", awardLevel);
                            //奖项颁发部门
                            String awardAwardingDepartment = getCellValue(cell4);
                            if (awardAwardingDepartment.length()>250){
                                awardAwardingDepartment = awardAwardingDepartment.substring(0,250);
                            }
                            aJo.put("awardAwardingDepartment", awardAwardingDepartment);
                            SimpleDateFormat sdfOutput  = new SimpleDateFormat("yyyy-MM-dd");
                            //获奖时间
                            if (cell5 != null){
                                try {
                                    Date date5 = cell5.getDateCellValue(); // 获取日期值
                                    String awardTime = sdfOutput.format(date5);
                                    aJo.put("awardTime", awardTime);
                                }catch (Exception e){
                                    aJo.put("awardTime", "");
                                }
                            }
                            //奖项名称
                            String awardName = getCellValue(cell6);
                            if (awardName.length()>250){
                                awardName = awardName.substring(0,250);
                            }
                            aJo.put("awardName", awardName);
                            //奖项等级
                            String awardGrade = getCellValue(cell7);
                            aJo.put("awardGrade", awardGrade);
                            //获奖等级补充说明
                            String additionalRemarks = getCellValue(cell8);
                            if (additionalRemarks.length()>250){
                                additionalRemarks = additionalRemarks.substring(0,250);
                            }
                            aJo.put("additionalRemarks", additionalRemarks);
                            //获奖人
                            String awardee = getCellValue(cell9);
                            if (awardee.length()>250){
                                awardee = awardee.substring(0,250);
                            }
                            aJo.put("awardee", awardee);
                            //备注
                            String remark = getCellValue(cell10);
                            if (remark.length()>250){
                                remark = remark.substring(0,250);
                            }
                            aJo.put("remark", remark);
                            finallyArray2.add(aJo);
                        }
                    }
                }
            }
            return finallyArray2;
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("导入失败");
        } finally {
            try {
                if (is != null) {
                    is.close();
                }

            } catch (IOException e) {
                e.printStackTrace();
                throw new RuntimeException("导入失败");
            }
        }
    }

    public static String getCellValue(Cell cell) {
        String re = "";
        if (null != cell) {
            switch (cell.getCellType()) {
                // 数字
                case HSSFCell.CELL_TYPE_NUMERIC:
                    re = cell.getNumericCellValue() + "";
                    break;
                // 字符串
                case HSSFCell.CELL_TYPE_STRING:
                    re = cell.getStringCellValue();
                    break;
                // Boolean
                case HSSFCell.CELL_TYPE_BOOLEAN:
                    re = cell.getBooleanCellValue() + "";
                    break;
                // 公式
                case HSSFCell.CELL_TYPE_FORMULA:
                    re = cell.getCellFormula() + "";
                    break;
                // 空值
                case HSSFCell.CELL_TYPE_BLANK:
                    re = "";
                    break;
                // 故障
                case HSSFCell.CELL_TYPE_ERROR:
                    re = "";
                    break;
                default:
                    re = "";
                    break;
            }
        }
        return re;
    }
}
