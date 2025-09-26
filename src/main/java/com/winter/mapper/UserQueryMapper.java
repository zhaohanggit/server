package com.winter.mapper;

import com.winter.mapperVO.UserQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface UserQueryMapper {
    // 分页查询用户信息，动态根据用户名和创建时间范围
    List<UserQuery> getUsersByNameAndCreateTime(@Param("userName") String username, @Param("enabled") Integer enabled, @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    List<UserQuery> getUsersByNameOrId(@Param("userName") String username,@Param("userId") Long userId);

    int insertUser(@Param("user") UserQuery user);

    // 根据用户 ID 更新用户信息
    int updateUserById(@Param("user") UserQuery user);

    // 根据用户 ID 删除用户角色关联
    int deleteUserRolesByUserId(@Param("userId") Long userId);
    // 根据用户ID数组删除用户
    int deleteUserByIds(@Param("userIds") List<Long> userIds);

    int deleteUserAndRolesByUserIds(@Param("userIds") List<Long> userIds);
    // 插入用户角色关联
    int insertUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);

    // 批量插入用户角色关联
    int insertUserRoles(@Param("userId") Long userId, @Param("roleIds") List<Long> roleIds);



}
