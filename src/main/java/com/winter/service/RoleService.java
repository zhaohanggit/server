package com.winter.service;
//
//import com.github.pagehelper.PageInfo;
//import com.perye.dokit.mapperVO.RoleQuery;

import com.github.pagehelper.PageInfo;
import com.winter.mapperVO.RoleQuery;

import java.io.IOException;
import java.util.Date;
import java.util.List;

public interface RoleService {


    int create(RoleQuery roleQuery)throws Exception;


    int update(RoleQuery resources);


    void delete(List<Long> ids);


    PageInfo<RoleQuery> getRolesWithUsers(String name, Integer enabled, Date startTime, Date endTime, int pageNum, int pageSize);

    List<Long> verification(List<Long> ids);

}

