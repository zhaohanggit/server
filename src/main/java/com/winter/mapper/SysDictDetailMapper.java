package com.winter.mapper;


//import com.perye.dokit.mapperVO.SysDictDetail;

import com.winter.mapperVO.SysDictDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@Mapper
public interface SysDictDetailMapper {

    void insertSysDictDetail(SysDictDetail sysDictDetail);

    List<SysDictDetail> selectSysDictDetailByDictId(Long dictId);

    void updateSysDictDetail(SysDictDetail sysDictDetail);

    void deleteSysDictDetailById(@Param("detailIds") List<Long> detailIds);

    void deleteSysDictDetailByDictId(@Param("dictIds") List<Long> dictIds);
}