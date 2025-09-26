package com.winter.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import com.winter.mapper.DictQueryMapper;
import com.winter.mapperVO.SysDict;
import com.winter.service.DictService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor

public class DictServiceImpl implements DictService {


    @Autowired
    DictQueryMapper dictQueryMapper;

    @Override
    public PageInfo<SysDict> queryDict(String name, Date startTime, Date endTime, int pageNum, int pageSize){
        PageHelper.startPage(pageNum, pageSize);
        List<SysDict> list =dictQueryMapper.getSysDictByNameAndCreateTime(name, startTime, endTime);
        // 封装分页结果
        PageInfo<SysDict> sysDictPageInfo = new PageInfo<>(list);
        return sysDictPageInfo;
    }
    @Override
    public void createDict(SysDict sysDict){
        dictQueryMapper.insertSysDict(sysDict);
    }



    @Override
    public void updateDict(SysDict sysDict){
        dictQueryMapper.updateSysDict(sysDict);
    }

    @Override
    public void  deleteDict(List<Long> dictIds){
        dictQueryMapper.deleteSysDictById(dictIds);
    }


}
