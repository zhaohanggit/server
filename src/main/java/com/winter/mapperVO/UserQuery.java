package com.winter.mapperVO;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

@Getter
@Setter
public class UserQuery {
    private Long userId; // ID
    private Long deptId; // 部门ID
    private String userName; // 用户名
    private String nickName; // 昵称
    private String gender; // 性别
    private String phone; // 手机号码
    private String email; // 邮箱
    private String avatarName; // 头像地址
    private String avatarPath; // 头像真实路径
    private String password; // 密码
    private boolean isAdmin; // 是否为admin账号
    private Integer enabled; // 状态：1启用、0禁用
    private String createBy; // 创建者
    private String updateBy; // 更新者
    private Date pwdResetTime; // 修改密码的时间
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date createTime; // 创建日期
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date updateTime; // 更新时间
    private List<Long> roleIds;//用户对应的角色id数据
}