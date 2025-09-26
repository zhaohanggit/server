package com.winter.service.impl;
//
//import com.github.pagehelper.PageHelper;
//import com.github.pagehelper.PageInfo;
//import com.perye.dokit.dto.DictDetailDto;
//import com.perye.dokit.entity.Dict;
//import com.perye.dokit.entity.DictDetail;
//import com.perye.dokit.mapper.SysDictDetailMapper;
//import com.perye.dokit.mapperVO.SysDictDetail;
//import com.perye.dokit.mapstruct.DictDetailMapper;
//import com.perye.dokit.query.DictDetailQueryCriteria;
//import com.perye.dokit.repository.DictDetailRepository;
//import com.perye.dokit.repository.DictRepository;
//import com.perye.dokit.service.DictDetailService;
//import com.perye.dokit.utils.PageUtil;
//import com.perye.dokit.utils.QueryHelp;
//import com.perye.dokit.utils.RedisUtils;
//import com.perye.dokit.utils.ValidationUtil;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.winter.mapper.SysDictDetailMapper;
import com.winter.mapperVO.SysDictDetail;
import com.winter.service.DictDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@CacheConfig(cacheNames = "dict")
public class DictDetailServiceImpl implements DictDetailService {

    @Autowired
    SysDictDetailMapper sysDictDetailMapper;


    @Override
    public void createDetail(SysDictDetail resources) {
        sysDictDetailMapper.insertSysDictDetail(resources);
    }


    @Override
    public void updateDetail(SysDictDetail resources) {
        sysDictDetailMapper.updateSysDictDetail(resources);
    }

    @Override
    public void deteleDetail(List<Long> ids) {
        sysDictDetailMapper.deleteSysDictDetailById(ids);
    }

    @Override

    public void deleteSysDictDetailByDictId(List<Long> dictId) {
        sysDictDetailMapper.deleteSysDictDetailByDictId(dictId);
    }


    public PageInfo<SysDictDetail> selectSysDictDetailByDictId(Long dictId, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysDictDetail> sysDictDetails = sysDictDetailMapper.selectSysDictDetailByDictId(dictId);

        return new PageInfo<SysDictDetail>(sysDictDetails);
    }
}
