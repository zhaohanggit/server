package com.winter.service.impl;

import cn.hutool.json.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.winter.mapper.SysLogMapper;
import com.winter.mapperVO.SysLog;
import com.winter.service.LogService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.lang.reflect.Method;
import java.util.*;

@Service
@RequiredArgsConstructor
public class LogServiceImpl implements LogService {

    private static final Logger log = LoggerFactory.getLogger(LogServiceImpl.class);

    @Autowired
    private SysLogMapper sysLogMapper;


    @Override
    public PageInfo<SysLog> queryLogs(String userName,
                                      String description,
                                      Date startTime, Date endTime, int pageNum, int pageSize) {
        // 启动分页功能
        PageHelper.startPage(pageNum, pageSize);
        List<SysLog> sysLogs = sysLogMapper.queryLogs(userName, description, startTime, endTime);
        // 封装分页结果
        return new PageInfo<SysLog>(sysLogs);

    }


    @Override
    public void save(String userName, String browser, String ip, ProceedingJoinPoint joinPoint, SysLog log) {

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        com.winter.annotation.Log aopLog = method.getAnnotation(com.winter.annotation.Log.class);

        // 方法路径
        String methodName = joinPoint.getTarget().getClass().getName() + "." + signature.getName() + "()";

        StringBuilder params = new StringBuilder("{");
        //参数值
        List<Object> argValues = new ArrayList<>(Arrays.asList(joinPoint.getArgs()));
        //参数名称
        for (Object argValue : argValues) {
            params.append(argValue).append(" ");
        }
        // 描述
        if (log != null) {
            log.setDescription(aopLog.value());
        }
        assert log != null;
        log.setRequestIp(ip);

        String loginPath = "login";
        if (loginPath.equals(signature.getName())) {
            try {
                userName = new JSONObject(argValues.get(0)).get("userName").toString();
            } catch (Exception e) {
                LogServiceImpl.log.error(e.getMessage(), e);
            }
        }
        log.setMethod(methodName);
        log.setUserName(userName);
        log.setParams(params.toString() + " }");
        log.setBrowser(browser);
        log.setCreateTime(new Date());
        sysLogMapper.insertSysLog(log);
    }


}