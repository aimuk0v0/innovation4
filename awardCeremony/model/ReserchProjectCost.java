package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.io.Serializable;
import java.math.BigDecimal;
import javax.persistence.*;

/**
 * 研发项目费用-组件表(ReserchProjectCost)实体类
 *
 * @author makejava
 * @since 2024-11-16 17:42:01
 */

@Entity
@Table(name = "RESERCH_PROJECT_COST")
public class ReserchProjectCost implements Serializable {
    private static final long serialVersionUID = -66169253743788227L;
    /**
     * 数据来源
     */
    @Column(name = "DATA_COME")
    private String dataCome;
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ID_")
    private Long id_;
    /**
     * 流程ID
     */     
    @Column(name = "PROCESS_ID")
    private Long processId;
    /**
     * 获奖名称
     */     
    @Column(name = "PROJECT_NAME")
    private String projectName;
         
    @Column(name = "FILE_LINK_ID")
    private String fileLinkId;
    /**
     * 1:科学 2优秀奖
     */     
    @Column(name = "TYPE_")
    private String type_;
    /**
     * 实际研发投入(万元)
     */     
    @Column(name = "REAL_SEARCH_COST")
    private BigDecimal realSearchCost;
    /**
     * 委托研发(万元)
     */     
    @Column(name = "ENTRUST_SEARCH_COST")
    private BigDecimal entrustSearchCost;

    /**
     * 创新项目id
     */
    @Column(name = "CX_PROCESS_ID")
    private String cxProcessId;


    public String getDataCome() {
        return dataCome;
    }

    public void setDataCome(String dataCome) {
        this.dataCome = dataCome;
    }

    public Long getId_() {
        return id_;
    }

    public void setId_(Long id_) {
        this.id_ = id_;
    }

    public Long getProcessId() {
        return processId;
    }

    public void setProcessId(Long processId) {
        this.processId = processId;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getFileLinkId() {
        return fileLinkId;
    }

    public void setFileLinkId(String fileLinkId) {
        this.fileLinkId = fileLinkId;
    }

    public String getType_() {
        return type_;
    }

    public void setType_(String type_) {
        this.type_ = type_;
    }

    public BigDecimal getRealSearchCost() {
        return realSearchCost;
    }

    public void setRealSearchCost(BigDecimal realSearchCost) {
        this.realSearchCost = realSearchCost;
    }

    public BigDecimal getEntrustSearchCost() {
        return entrustSearchCost;
    }

    public void setEntrustSearchCost(BigDecimal entrustSearchCost) {
        this.entrustSearchCost = entrustSearchCost;
    }

    public String getCxProcessId() {
        return cxProcessId;
    }

    public void setCxProcessId(String cxProcessId) {
        this.cxProcessId = cxProcessId;
    }
}

