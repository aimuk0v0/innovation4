package com.ultra.uflow.extend.innovatev4.innovateproject.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/*******
 *
 *
 *
 * 人工费用显示人员配置
 *
 *
 *
 *
 * @author lsl
 *
 */
@Entity
@Table(name = "MAN_COST_USER")
public class ManCostUser implements Serializable {

    private Long id;                //主键
    private String UserName;        //权限人
    private String UserCode; //账号
    private String processName; //流程名称
    private Date createTime; //创建时间

    @Id
    @Column(name = "ID_", unique = true, nullable = false, scale = 0)
    @GeneratedValue(strategy = GenerationType.AUTO)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    @Column(name = "USER_NAME")
    public String getUserName() {
        return UserName;
    }

    public void setUserName(String userName) {
        UserName = userName;
    }

    @Column(name = "USER_CODE")
    public String getUserCode() {
        return UserCode;
    }

    public void setUserCode(String userCode) {
        UserCode = userCode;
    }

    @Column(name = "PROCESS_NAME_")
    public String getProcessName() {
        return processName;
    }

    public void setProcessName(String processName) {
        this.processName = processName;
    }


    @Column(name = "CREATE_TIME")
    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
