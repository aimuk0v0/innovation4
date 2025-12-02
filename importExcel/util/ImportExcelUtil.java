package com.ultra.uflow.extend.innovatev4.importExcel.util;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.extend.innovatev4.importExcel.annotation.Excel;
import com.ultra.uflow.extend.innovatev4.importExcel.annotation.SelectValueCheck;
import com.ultra.uflow.extend.innovatev4.importExcel.dao.ExcelTemplateConfigDao;
import com.ultra.uflow.extend.innovatev4.importExcel.model.ExcelTemplateConfig;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class ImportExcelUtil {

    private static Log log = LogFactory.getLog(ImportExcelUtil.class);

    private static final String SET = "set";

    private static final ExcelTemplateConfigDao excelTemplateConfigDao = Constants.WEB_APPLICATION_CONTEXT.getBean(ExcelTemplateConfigDao.class);


    /**
     * 将Excel文件转换为指定对象
     *
     * @param file 传入的Excel
     * @return
     * @throws IOException
     * @throws IllegalAccessException
     * @throws InstantiationException
     */
    public static Map<String, Object> excelFileToObject(MultipartFile file){
        //返回的结果集
        JSONObject result = new JSONObject();
        try{
            //获取文件名
            String fileName = file.getOriginalFilename();
            if(!(fileName.endsWith(".xls")) && !(fileName.endsWith(".xlsx"))){
                result.put("status","error");
                result.put("message","只能上传.xls或.xlsx文件");
                return result;
            }

            //查询文件名对应的实体类
            ExcelTemplateConfig excelTemplateConfig = excelTemplateConfigDao.queryByTemplateFileName(fileName.substring(0, fileName.lastIndexOf('.')));
            if(excelTemplateConfig == null){
                result.put("status","error");
                result.put("message","未查到相应的模板配置");
                return result;
            }
            String clazzPath = excelTemplateConfig.getClazzPath();

            Class c = Class.forName(clazzPath);

            //key为反射得到的下标,value为对应的set方法
            Map<Integer, String> methodMap = new HashMap<Integer, String>();
            //保存第一列的值与对应的下标,用于验证用户是否删除了该列,key为下标,value为名字
            Map<Integer, String> startRowNameMap = new HashMap<Integer, String>();
            //用来记录当前参数是否为必须的
            Map<Integer, Boolean> fieldIsMustMap = new HashMap<Integer, Boolean>();
            //得到所有的字段
            Field[] fields = c.getDeclaredFields();
            for (Field field : fields) {
                Excel excel = field.getAnnotation(Excel.class);
                if (excel == null) {
                    continue;
                }
                String startName = field.getName().substring(0, 1);
                String endName = field.getName().substring(1, field.getName().length());
                String methodName = new StringBuffer(SET).append(startName.toUpperCase()).append(endName).toString();
                methodMap.put(excel.columnIndex(), methodName);
                startRowNameMap.put(excel.columnIndex(), excel.columnName());
                fieldIsMustMap.put(excel.columnIndex(), excel.isMust());
            }

            Workbook wb = null;
            if(fileName.endsWith(".xls")){
                //POIFSFileSystem类对象可以把Excel文件作为数据流来进行传入传出。
                POIFSFileSystem fileSystem = new POIFSFileSystem(file.getInputStream());
                //创建一个workbook
                wb = new HSSFWorkbook(fileSystem);
            }else if(fileName.endsWith(".xlsx")){
                InputStream inputStream = file.getInputStream();
                wb = new XSSFWorkbook(inputStream);
            }
            Sheet sheet = wb.getSheetAt(0);
            Row sheetRow = sheet.getRow(0);
            for (Cell cell : sheetRow) {
                Integer columnIndex = cell.getColumnIndex();
                if (cell.getCellType() != Cell.CELL_TYPE_STRING) {
                    result.put("status","error");
                    result.put("message","excel校验失败, 请勿删除文件中的第一行数据标题行 !!!");
                    return result;
                }
                String value = cell.getStringCellValue();
                String columnName = startRowNameMap.get(columnIndex);
                if (columnName == null) {
                    result.put("status","error");
                    result.put("message","excel校验失败,请勿移动文件中任何列的顺序!!!");
                    return result;
                }
                if (!columnName.equals(value)) {
                    result.put("status","error");
                    result.put("message","excel校验失败," + columnName + "列被删除,请勿删除文件中任何列 !!!");
                    return result;
                }
            }
            sheet.removeRow(sheetRow);//第一行是不需要被反射赋值的
            JSONArray array = new JSONArray();
            for (Row row : sheet) {
                if (row == null || !checkRow(row)) {
                    continue;
                }
                Object obj = c.newInstance();//创建新的实例化对象
                Class excelModelClass = obj.getClass();
                for (Map.Entry<Integer, String> entry : startRowNameMap.entrySet()) {

                    Integer index = entry.getKey();
                    Cell cell = row.getCell(index);
                    String methodName = methodMap.get(index);
                    if (StringUtils.isEmpty(methodName)) {
                        return null;
                    }

                    List<Method> methodList = new ArrayList<Method>();
                    for(Method method : excelModelClass.getMethods()){
                        if(method.getName().startsWith(SET)){
                            methodList.add(method);
                        }
                    }

                    String rowName = startRowNameMap.get(index);//列的名字
                    for (Method method : methodList) {
                        if (!method.getName().startsWith(methodName)) {
                            continue;
                        }
                        //检测value属性
                        if (cell == null && fieldIsMustMap.get(index)) {
                            result.put("status","error");
                            result.put("message","excel校验失败," + rowName + "中的数据禁止单个删除");
                            return result;
                        }
                        String value = null;
                        if (cell != null) {
                            cell.setCellType(Cell.CELL_TYPE_STRING);
                            value = cell.getStringCellValue();
                            if ((value == null || value.trim().isEmpty()) && fieldIsMustMap.get(index)) {
                                result.put("status","error");
                                result.put("message","excel校验失败," + rowName + "中的数据禁止单个删除");
                                return result;
                            }
                        }

                        //开始进行调用方法反射赋值
                        String res = methodInvokeHandler(obj, method, value);
                        if(StringUtils.isNotEmpty(res)){
                            result.put("status","error");
                            result.put("message",res);
                            return result;
                        }
                    }
                }
                array.add(convert(obj));
            }
            result.put("values", array);
        } catch (Exception e){
            e.printStackTrace();
            result.put("status","error");
            result.put("message","未知错误"+e.getMessage());
            return result;
        }
        return result;
    }

    /**
     * 反射赋值的处理的方法
     *
     * @param obj    循环创建的需要赋值的对象
     * @param method 当前对象期中一个set方法
     * @param value  要被赋值的内容
     */
    private static String methodInvokeHandler(Object obj, Method method, String value){
        try {
            Class<?> parameterType = method.getParameterTypes()[0];
            if (parameterType == null) {
                method.invoke(obj);
                return "";
            }
            String name = parameterType.getName();
            if (name.equals(String.class.getName())) {
                Annotation annotation = method.getAnnotation(SelectValueCheck.class);
                if(annotation instanceof SelectValueCheck){
                    boolean bool = false;
                    String[] str = ((SelectValueCheck) annotation).selectValue().split(",");
                    for(String s:str){
                        if (s.contains("\"\"") || s.contains("null")){
                            bool = true;
                            break;
                        }
                        if(s.equals(value)){
                            bool = true;
                            break;
                        }
                    }
                    if(bool==false){
                        return "可选值不符合要求错误值:"+value+"可选值范围:"+((SelectValueCheck) annotation).selectValue();
                    }
                }
                method.invoke(obj, value);
                return "";
            }
            if (name.equals(Long.class.getName())) {
                method.invoke(obj, Long.valueOf(value));
                return "";
            }
            if (name.equals(Double.class.getName())) {
                method.invoke(obj, Double.valueOf(value));
                return "";
            }
            if (name.equals(Date.class.getName())) {
                Annotation annotation = method.getAnnotation(DateTimeFormat.class);
                String dateFormat = "yyyy-MM-dd HH:mm:ss";
                if(annotation instanceof DateTimeFormat){
                    dateFormat = ((DateTimeFormat) annotation).pattern();
                }
                SimpleDateFormat df = new SimpleDateFormat(dateFormat);
                method.invoke(obj, df.parse(value));
            }
        }catch (IllegalAccessException e) {
            e.printStackTrace();
            return "反射赋值时未知错误"+value;
        } catch (ParseException e) {
            e.printStackTrace();
            return "请检查,不符合示例的日期值:"+value;
        } catch (InvocationTargetException e) {
            e.printStackTrace();
            return "反射赋值时未知错误"+value;
        }
        return "";
    }

    private static boolean checkRow(Row row) {
        if (row == null) {
            return false;
        }
        short firstCellNum = row.getFirstCellNum();
        short lastCellNum = row.getLastCellNum();
        if (firstCellNum < 0 && lastCellNum < 0) {
            return false;
        }
        if (firstCellNum != 0) {
            for (short i = firstCellNum; i < lastCellNum; i++) {
                Cell cell = row.getCell(i);
                String cellValue = cell.getStringCellValue();
                if (!StringUtils.isBlank(cellValue)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }

    public static Map<String, Object> convert(Object object) throws Exception {
        Map<String, Object> map = new HashMap<String, Object>();
        Class<?> clazz = object.getClass();
        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);
            Object value = "";
            if(field.get(object) != null ){
                if (field.getType().equals(Date.class)) {
                    Annotation annotation = field.getAnnotation(DateTimeFormat.class);
                    String dateFormat = "yyyy-MM-dd HH:mm:ss";
                    if(annotation instanceof DateTimeFormat){
                        dateFormat = ((DateTimeFormat) annotation).pattern();
                    }
                    SimpleDateFormat df = new SimpleDateFormat(dateFormat);
                    value = df.format(field.get(object));
                }else{
                    value = field.get(object);
                }
            }
            map.put(field.getName(), value);
        }
        return map;
    }
}
