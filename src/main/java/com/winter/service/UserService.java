package com.winter.service;


import com.github.pagehelper.PageInfo;
import com.winter.mapperVO.UserInfo;
import com.winter.mapperVO.UserQuery;

import java.util.Date;
import java.util.List;

public interface UserService {

    void create(UserQuery resources) throws Exception;

    void update(UserQuery resources);

    void delete(List<Long> userIds);

    PageInfo<UserQuery> getUsersByNameAndCreateTime(String userName, Integer enabled, Date startTime, Date endTime, int pageNum, int pageSize);

    void insertUser(UserInfo userInfo);
    void deleteAllUsers();
}

