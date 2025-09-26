package com.winter.controller;


import com.winter.annotation.Log;
import com.winter.exception.BadRequestException;
import com.winter.mapperVO.SysDictDetail;
import com.winter.pojo.ResponseResult;
import com.winter.service.DictDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/dictDetail")
public class DictDetailController {

    private final DictDetailService dictDetailService;

    private static final String ENTITY_NAME = "dictDetail";

    @Log("查询字典详情")
    @GetMapping
    public ResponseResult<?> getDictDetails(
            @RequestParam(required = false) Long dictId,
            int pageNum, int pageSize) {
        try {

            return ResponseResult.success(dictDetailService.selectSysDictDetailByDictId(dictId, pageNum, pageSize));

        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }

    @Log("新增字典详情")
    @PostMapping
    public ResponseResult<?> createDetail(@RequestBody SysDictDetail resources) {
        if (resources.getDetailId() != null) {
            throw new BadRequestException("A new " + ENTITY_NAME + " cannot already have an ID");
        }
        try {
            resources.setCreateTime(new Date());
            dictDetailService.createDetail(resources);
            return ResponseResult.success("新增字典详情成功");
        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }

    //
    @Log("修改字典详情")
    @PutMapping
//    @PreAuthorize("@dokit.check('dict:edit')")
    public ResponseResult<?> updateDetail(@RequestBody SysDictDetail resources) {

        try {
            resources.setUpdateTime(new Date());
            dictDetailService.updateDetail(resources);
            return ResponseResult.success("修改字典详情成功");
        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }

    @Log("删除字典详情")
    @DeleteMapping
    public ResponseResult<?> delete(@RequestBody List<Long> ids) {
        try {
            dictDetailService.deteleDetail(ids);
            return ResponseResult.success("删除字典详情成功");
        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }
}
