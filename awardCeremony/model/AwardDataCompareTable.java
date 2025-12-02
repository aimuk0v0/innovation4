package com.ultra.uflow.extend.innovatev4.awardCeremony.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * (AwardDataCompareTable)实体类--数据对比
 *
 * @author lsl
 * @since 2024-11-07 16:12:38
 */

@Entity
@Table(name = "AWARD_DATA_COMPARE_TABLE")
public class AwardDataCompareTable implements Serializable {
    private static final long serialVersionUID = 940301600490880576L;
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
     * 指标数据
     */     
    @Column(name = "INDEX_DATA")
    private String indexData;
    /**
     * 不完全一致说明
     */     
    @Column(name = "EXPLAIN_")
    private String explain;
    /**
     * 证明材料附件ID关联
     */     
    @Column(name = "FILE_LINK_ID")
    private String fileLinkId;
    /**
     * 1:专利质量评价材料 2:技术先进性评价材料
     */     
    @Column(name = "TYPE_")
    private Long type_;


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

    public String getIndexData() {
        return indexData;
    }

    public void setIndexData(String indexData) {
        this.indexData = indexData;
    }

    public String getExplain() {
        return explain;
    }

    public void setExplain(String explain) {
        this.explain = explain;
    }

    public String getFileLinkId() {
        return fileLinkId;
    }

    public void setFileLinkId(String fileLinkId) {
        this.fileLinkId = fileLinkId;
    }

    public Long getType_() {
        return type_;
    }

    public void setType_(Long type_) {
        this.type_ = type_;
    }

}

