package com.winter.pojo;

import lombok.Data;

import java.util.List;
@Data
public class MonthReportParam {
    private int taskId;
    private String taskStartTime;
    private String taskEndTime;
    private List<TimeVO> times;

}
