package com.winter.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.winter.mapper.RoleQueryMapper;
import com.winter.mapper.UserInfoMapper;
import com.winter.mapper.UserQueryMapper;
import com.winter.mapperVO.UserInfo;
import com.winter.mapperVO.UserQuery;
import com.winter.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
@CacheConfig(cacheNames = "user")
public class UserServiceImpl implements UserService {

    @Autowired
    UserQueryMapper userQueryMapper;
    @Autowired
    RoleQueryMapper roleQueryMapper;

    @Autowired
    UserInfoMapper userInfoMapper;
    // 分页查询用户信息，动态根据用户名和创建时间范围

    public PageInfo<UserQuery> getUsersByNameAndCreateTime(String userName, Integer enabled, Date startTime, Date endTime, int pageNum, int pageSize) {
        // 启动分页功能
        PageHelper.startPage(pageNum, pageSize);

        List<UserQuery> users = userQueryMapper.getUsersByNameAndCreateTime(userName, enabled, startTime, endTime);
        for (UserQuery user : users) {
            List<Long> roleIds = roleQueryMapper.selectRoleIdsByUserId(user.getUserId());
            user.setRoleIds(roleIds);
        }
        return new PageInfo<UserQuery>(users);
    }

    @Override
    public void create(UserQuery resources) throws Exception {

        if (userQueryMapper.getUsersByNameOrId(resources.getUserName(), null) != null && userQueryMapper.getUsersByNameOrId(resources.getUserName(), null).size() > 0) {
            throw new Exception("用户名已存在");
        }
        resources.setCreateTime(new Date());
        userQueryMapper.insertUser(resources);
        if (resources.getRoleIds() != null && resources.getRoleIds().size() > 0) {
            userQueryMapper.insertUserRoles(resources.getUserId(), resources.getRoleIds());
        }

    }

    @Override
    public void update(UserQuery resources) {
        userQueryMapper.updateUserById(resources);
        userQueryMapper.deleteUserRolesByUserId(resources.getUserId());
        if (resources.getRoleIds() != null && resources.getRoleIds().size() > 0) {
            userQueryMapper.insertUserRoles(resources.getUserId(), resources.getRoleIds());
        }
    }

    @Override
    public void delete(List<Long> ids) {

        userQueryMapper.deleteUserAndRolesByUserIds(ids);

        userQueryMapper.deleteUserByIds(ids);
    }

    public void insertUser(UserInfo userInfo) {
        userInfoMapper.insertUser(userInfo);
    }

    public void deleteAllUsers(){
        userInfoMapper.deleteAllUsers();
    }
}

