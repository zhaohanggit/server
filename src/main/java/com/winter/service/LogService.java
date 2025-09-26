package com.winter.service;

import com.github.pagehelper.PageInfo;
import com.winter.mapperVO.SysLog;
import org.apache.ibatis.annotations.Param;
import org.aspectj.lang.ProceedingJoinPoint;

import java.util.Date;

public interface LogService {

    PageInfo<SysLog> queryLogs(@Param("userName") String userName,
                               @Param("description") String description,
                               @Param("startTime") Date startTime, @Param("endTime") Date endTime, int pageNum, int pageSize);

    void save(String username, String browser, String ip, ProceedingJoinPoint joinPoint, SysLog log);

}