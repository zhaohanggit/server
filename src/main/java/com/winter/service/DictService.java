package com.winter.service;


import com.github.pagehelper.PageInfo;
import com.winter.mapperVO.SysDict;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface DictService {


    PageInfo<SysDict> queryDict(String name, Date startTime, Date endTime, int pageNum, int pageSize);


    void createDict(SysDict sysDict);


    void updateDict(SysDict sysDict);


    void deleteDict(List<Long> ids);


}
