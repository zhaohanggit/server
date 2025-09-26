//package com.winter.controller;
//
//import com.winter.annotation.Log;
//import com.winter.mapperVO.UserQuery;
//import com.winter.pojo.ResponseResult;
//import com.winter.service.UserService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.format.annotation.DateTimeFormat;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.Date;
//import java.util.List;
//
//@RestController
//@RequiredArgsConstructor
//@RequestMapping("/users")
//public class UserController {
//
//    private final UserService userService;
//
//    @Log("查询用户")
//    @GetMapping
//    public ResponseResult<?> query(@RequestParam(required = false) String userName, @RequestParam(required = false) Integer enabled, @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startTime, @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime, int pageNum, int pageSize) {
//        boolean enabledBoo;
//
//        try {
//            return ResponseResult.success(userService.getUsersByNameAndCreateTime(userName, enabled,startTime, endTime, pageNum, pageSize));
//
//        } catch (Exception e) {
//            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
//        }
//    }
//
//    @Log("新增用户")
//    @PostMapping
//    public ResponseResult<?> create(@RequestBody UserQuery resources) {
//        try {
//            userService.create(resources);
//            return ResponseResult.success("创建用户成功");
//
//        } catch (Exception e) {
//            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
//        }
//    }
//
//
//    @Log("修改用户")
//    @PutMapping
//    public ResponseResult<?> update( @RequestBody UserQuery resources) {
//
//        try {
//            resources.setUpdateTime(new Date()); // 设置更新时间
//            userService.update(resources);
//            return ResponseResult.success("用户信息更新成功");
//
//        } catch (Exception e) {
//            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
//        }
//    }
//
//
//    @Log("删除用户")
//    @DeleteMapping
//    public ResponseResult<?> delete(@RequestBody List<Long> userIds) {
//
//        try {
//            userService.delete(userIds);
//            return ResponseResult.success("删除用户成功");
//
//        } catch (Exception e) {
//            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
//        }
//    }
//}
//
