package com.winter.mapperVO;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;
@Getter
@Setter
public class RoleQuery {
    private Long roleId; // ID
    private String name; // 名称
    private Integer level; // 角色级别
    private String description; // 描述
    private String dataScope; // 数据权限
    private String createBy; // 创建者
    private String updateBy; // 更新者
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date createTime; // 创建日期
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date updateTime; // 更新时间
    private Integer enabled; // 状态：1启用、0禁用
    private List<UserQuery> users; // 关联的用户列表
    private String menu;//角色可查看的菜单权限

}