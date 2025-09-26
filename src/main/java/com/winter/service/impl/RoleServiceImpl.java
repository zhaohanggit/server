package com.winter.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.winter.mapper.RoleQueryMapper;
import com.winter.mapperVO.RoleQuery;
import com.winter.mapperVO.UserQuery;
import com.winter.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor

public class RoleServiceImpl implements RoleService {
    @Autowired
    private RoleQueryMapper roleQueryMapper;

    // 分页查询角色信息，并关联用户信息
    public PageInfo<RoleQuery> getRolesWithUsers(String name, Integer enabled, Date startTime, Date endTime, int pageNum, int pageSize) {
        // 启动分页功能
        PageHelper.startPage(pageNum, pageSize);
        List<RoleQuery> roles = roleQueryMapper.getRolesByNameAndCreateTime(name, enabled, startTime, endTime);
        // 关联用户信息
        for (RoleQuery role : roles) {
            List<UserQuery> users = roleQueryMapper.getUsersByRoleId(role.getRoleId());
            role.setUsers(users);
        }
        // 封装分页结果
        PageInfo<RoleQuery> pageInfo = new PageInfo<>(roles);

        return pageInfo;
    }


    @Override
    public int create(RoleQuery role) throws Exception {
        if (roleQueryMapper.queryRoleByNameOrId(role.getName(), null) != null && roleQueryMapper.queryRoleByNameOrId(role.getName(), null).size() > 0) {
            throw new Exception("角色名称已存在");
        }
        return roleQueryMapper.insertRole(role);
    }

    @Override
    public int update(RoleQuery resources) {

        List<RoleQuery> roles = roleQueryMapper.queryRoleByNameOrId(null, resources.getRoleId());
        if (null == roles || roles.size() == 0) {
            return 0;
        }
        RoleQuery roleQuery = roles.get(0);
        roleQuery.setRoleId(resources.getRoleId());
        roleQuery.setName(resources.getName());
        roleQuery.setDescription(resources.getDescription());
        roleQuery.setDataScope(resources.getDataScope());
        roleQuery.setLevel(resources.getLevel());
        roleQuery.setMenu(resources.getMenu());
        roleQuery.setUpdateBy(resources.getUpdateBy());
        roleQuery.setUpdateTime(new Date());
        int count = roleQueryMapper.updateRoleById(roleQuery);
        return count;
    }

    @Override
    public void delete(List<Long> ids) {

        roleQueryMapper.deleteRolesByIds(ids);
    }

    @Override
    public List<Long> verification(List<Long> ids) {

        List<Long> role_ids = roleQueryMapper.selectRoleIdsWithUserAssociations(ids);
        return role_ids;


    }


}

