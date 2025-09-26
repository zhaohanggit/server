package com.winter.mapper;

import com.winter.mapperVO.TaskAutoGen;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TaskAutoGenMapper {

    int insert(TaskAutoGen record);

    int deleteByPrimaryKey(String taskId);

    int updateByCondition(TaskAutoGen record);

    List<TaskAutoGen> selectByCondition(TaskAutoGen taskAutoGen);

    TaskAutoGen selectByTaskId(String taskId);

}
