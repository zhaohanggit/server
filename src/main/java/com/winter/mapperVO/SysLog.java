package com.winter.mapperVO;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Getter
@Setter
public class SysLog {
    private Long logId;
    private String description;
    private String logType;
    private String method;
    private String params;
    private String requestIp;
    private Long time;
    private String userName;
    private String address;
    private String browser;
    private String exceptionDetail;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date createTime;

    public SysLog(String logType, Long time) {
        this.logType = logType;
        this.time = time;
    }

    public SysLog(Long logId, String description, String logType, String method, String params, String requestIp, Long time, String userName, String address, String browser, String exceptionDetail, Date createTime) {
        this.logId = logId;
        this.description = description;
        this.logType = logType;
        this.method = method;
        this.params = params;
        this.requestIp = requestIp;
        this.time = time;
        this.userName = userName;
        this.address = address;
        this.browser = browser;
        this.exceptionDetail = exceptionDetail;
        this.createTime = createTime;
    }

    public SysLog() {
    }
}
