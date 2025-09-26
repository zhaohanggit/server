package com.winter.mapper;

//import com.perye.dokit.mapperVO.SysDict;
import com.winter.mapperVO.SysDict;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface DictQueryMapper {
    void insertSysDict(SysDict sysDict);

    void deleteSysDictById(@Param("dictIds") List<Long> dictIds);

    void updateSysDict(SysDict sysDict);

    List<SysDict> getSysDictByNameAndCreateTime(@Param("name") String name, @Param("startTime") Date startTime,@Param("endTime")  Date endTime);
}
