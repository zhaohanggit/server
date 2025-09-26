package com.winter.mapper;

import com.winter.mapperVO.SysLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface SysLogMapper {

    int insertSysLog(SysLog sysLog);

    List<SysLog> queryLogs(@Param("userName") String userName,
                           @Param("description") String description,
                           @Param("startTime") Date startTime, @Param("endTime") Date endTime);
}
