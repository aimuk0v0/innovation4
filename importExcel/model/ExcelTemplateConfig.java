package com.ultra.uflow.extend.innovatev4.importExcel.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * excel模板配置表
 */
@Entity
@Table(name = "EXCEL_TEMPLATE_CONFIG")
public class ExcelTemplateConfig implements Serializable {
    private Long id;//主键id
    private String templateFileName;//模板文件名称
    private String clazzPath;//实体类全路径

    @Id
    @Column(name = "ID_", unique = true, nullable = false, scale = 0)
    @GeneratedValue(strategy = GenerationType.AUTO)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Column(name = "TEMPLATE_FILE_NAME")
    public String getTemplateFileName() {
        return templateFileName;
    }

    public void setTemplateFileName(String templateFileName) {
        this.templateFileName = templateFileName;
    }

    @Column(name = "CLAZZ_PATH")
    public String getClazzPath() {
        return clazzPath;
    }

    public void setClazzPath(String clazzPath) {
        this.clazzPath = clazzPath;
    }
}
