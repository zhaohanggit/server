package com.winter.controller;


import com.github.pagehelper.PageInfo;
import com.winter.annotation.Log;
import com.winter.mapper.SysLogMapper;
import com.winter.mapperVO.SysLog;
import com.winter.pojo.ResponseResult;
import com.winter.service.LogService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;


import java.util.Date;

@RestController
@RequiredArgsConstructor
@RequestMapping("/logs")
//@Api(tags = "系统：日志管理")
public class LogController {

    private final LogService logService;
    @Autowired
    SysLogMapper sysLogMapper;

    @Log("日志查询")
    @GetMapping("/queryLog")
    public ResponseResult<?> query(@RequestParam(required = false) String userName, @RequestParam(required = false) String description, @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startTime, @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime, int pageNum, int pageSize) {

        try {
            PageInfo<SysLog> sysLogPageInfo = logService.queryLogs(userName, description, startTime, endTime, pageNum, pageSize);
            return ResponseResult.success(sysLogPageInfo);

        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }



    public String getCurrentLoginUserID_str() {

        return "1";

    }

    @PostMapping("/insertLog")
    public ResponseResult<?> insertLog(@RequestBody SysLog sysLog) {
        try {
            sysLog.setUserName(getCurrentLoginUserID_str());
            sysLog.setCreateTime(new Date());
            int i = sysLogMapper.insertSysLog(sysLog);
            return ResponseResult.success("插入日志成功");
        } catch (Exception e) {
            return ResponseResult.fail(500, "插入日志失败");
        }
    }


}
