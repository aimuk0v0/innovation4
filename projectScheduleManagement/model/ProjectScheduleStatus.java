/*
 * FileName: NewDemandStatus.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model;

import javax.persistence.*;
import java.io.Serializable;

/**
 * <p>
 * Description:需求状态定义表
 *               1、提出
 *               2、初审
 *               3、审核
 *               4、分析
 *               5、设计
 *               6、开发测试
 *               7、UAT测试
 *               8、测试审核
 *               9、上线
 *               10、完成
 *               11、挂起
 *               12、撤销
 * </p>
 *
 * @author lzy
 * @version 4.1

 * <p>
 * History:
 *
 * Date                     Author         Version     Description
 * ---------------------------------------------------------------------------------
 * 2017年10月20日 下午2:37:48          lzy        4.1         To create
 * </p>
 *
 * @since
 * @see
 */
@Entity
@Table(name = "PROJECT_SCHEDULE_STATUS")
public class ProjectScheduleStatus implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;//主键id
    private String statusName;//状态名称
    private String order;//排序
    private String parentId;//父id
    private String link;//环节

    @Id
    @Column(name = "ID_", unique = true, nullable = false, scale = 0)
    @GeneratedValue(strategy = GenerationType.AUTO)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Column(name = "STATUS_NAME")
    public String getStatusName() {
        return statusName;
    }

    public void setStatusName(String statusName) {
        this.statusName = statusName;
    }

    @Column(name = "ORDER_")
    public String getOrder() {
        return order;
    }

    public void setOrder(String order) {
        this.order = order;
    }

    @Column(name = "PARENT_ID")
    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    @Column(name = "LINK_")
    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

}
