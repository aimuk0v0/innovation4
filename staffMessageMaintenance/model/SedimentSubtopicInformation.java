package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * <p>
 * Description:数据沉淀子课题信息表
 * </p>
 *
 * @author liZhiRong
 */
@Entity
@Table(name = "SEDIMENT_SUBTOPIC_INFORMATION")
public class SedimentSubtopicInformation implements Serializable {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID")
    private Long id;
    /**
     * 对应总工库-项目信息表数据ID
     */
    @Column(name = "PROJECT_INFORMATION_ID")
    private Long projectInformationId;
    /**
     * 子课题负责人账号
     */
    @Column(name = "SUB_PROJECT_CODE")
    private String subProjectCode;
    /**
     * 子课题负责人姓名
     */
    @Column(name = "SUB_PROJECT_NAME")
    private String subProjectName;
    /**
     * 负责子课题名称
     */
    @Column(name = "TOPIC_NAME")
    private String topicName;
    /**
     * 排序
     */
    @Column(name = "NUM_BER")
    private Long number;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProjectInformationId() {
        return projectInformationId;
    }

    public void setProjectInformationId(Long projectInformationId) {
        this.projectInformationId = projectInformationId;
    }

    public String getSubProjectCode() {
        return subProjectCode;
    }

    public void setSubProjectCode(String subProjectCode) {
        this.subProjectCode = subProjectCode;
    }

    public String getSubProjectName() {
        return subProjectName;
    }

    public void setSubProjectName(String subProjectName) {
        this.subProjectName = subProjectName;
    }

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }

    public Long getNumber() {
        return number;
    }

    public void setNumber(Long number) {
        this.number = number;
    }
}
