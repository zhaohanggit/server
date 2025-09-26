package com.winter.mapper;

//import com.perye.dokit.mapperVO.RoleQuery;
//import com.perye.dokit.mapperVO.UserQuery;
import com.winter.mapperVO.RoleQuery;
import com.winter.mapperVO.UserQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface RoleQueryMapper {
    List<RoleQuery> getRolesByNameAndCreateTime(@Param("name") String name, @Param("enabled") Integer enabled, @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    List<UserQuery> getUsersByRoleId(@Param("roleId") Long roleId);

    // 新增角色
    int insertRole(@Param("role") RoleQuery role);

    List<RoleQuery> queryRoleByNameOrId(String name, Long roleId);

    // 根据角色 ID 修改角色信息
    int updateRoleById(@Param("role") RoleQuery role);

    // 根据角色 ID 列表查询是否存在关联
    List<Long> selectRoleIdsWithUserAssociations(@Param("roleIds") List<Long> roleIds);

    // 根据角色 ID 数组删除角色信息
    int deleteRolesByIds(@Param("roleIds") List<Long> roleIds);

    List<RoleQuery> getRolesByUserId(Long userId);

    List<Long> selectRoleIdsByUserId(Long userId);
}