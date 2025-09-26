package com.winter.service;

//import com.github.pagehelper.PageInfo;
//import com.perye.dokit.dto.DictDetailDto;
//import com.perye.dokit.entity.DictDetail;
//import com.perye.dokit.mapperVO.SysDictDetail;
//import com.perye.dokit.query.DictDetailQueryCriteria;
//import org.springframework.data.domain.Pageable;

import com.github.pagehelper.PageInfo;
import com.winter.mapperVO.SysDictDetail;

import java.util.List;
import java.util.Map;

public interface DictDetailService {

    /**
     * 创建
     *
     * @param resources /
     */
//    void create(DictDetail resources);

    void createDetail(SysDictDetail resources);

    /**
     * 编辑
     *
     * @param resources /
     */
//    void update(DictDetail resources);

    void updateDetail(SysDictDetail resources);


//    void delete(Long id);

    void deteleDetail(List<Long> dictDetailIds);

    void deleteSysDictDetailByDictId(List<Long> dictIds);

    PageInfo<SysDictDetail> selectSysDictDetailByDictId(Long dictId, int pageNum, int pageSize);

}
