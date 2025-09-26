package com.winter.controller;

import com.winter.annotation.Log;
import com.winter.exception.BadRequestException;
import com.winter.mapperVO.SysDict;
import com.winter.pojo.ResponseResult;
import com.winter.service.DictDetailService;
import com.winter.service.DictService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
//@Api(tags = "系统：字典管理")
@RequiredArgsConstructor
@RequestMapping("/dict")
public class DictController {
    @Autowired
    private final DictService dictService;

    @Autowired
    DictDetailService dictDetailService;

    private static final String ENTITY_NAME = "dict";

    @Log("查询字典")
    @GetMapping
    public ResponseResult<?> getDict(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime, int pageNum, int pageSize) {
        try {
            pageNum = pageNum - 1;
            return ResponseResult.success(dictService.queryDict(name, startTime, endTime, pageNum, pageSize));

        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }

    @Log("新增字典")
    @PostMapping
    public ResponseResult<?> createDict(@RequestBody SysDict resources) {

        try {
            if (resources.getDictId() != null) {
                throw new BadRequestException("A new " + ENTITY_NAME + " cannot already have an ID");
            }
            resources.setCreateTime(new Date());
            dictService.createDict(resources);
            return ResponseResult.success("新增字典成功");

        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }

    @Log("修改字典")
    @PutMapping
    public ResponseResult<?> update(@RequestBody SysDict resources) {

        try {
            resources.setUpdateTime(new Date());
            dictService.updateDict(resources);
            return ResponseResult.success("修改字典成功");

        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }

    @Log("删除字典")
    @DeleteMapping
    public ResponseResult<?> deleteDict(@RequestBody List<Long> ids) {

        try {
            dictService.deleteDict(ids);
            dictDetailService.deleteSysDictDetailByDictId(ids);
            return ResponseResult.success("删除字典成功");

        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }

}
