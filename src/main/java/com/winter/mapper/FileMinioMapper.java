package com.winter.mapper;

import com.winter.pojo.FileMinio;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Delete;

import java.util.Date;
import java.util.List;

@Mapper
public interface FileMinioMapper {

    // 查询所有文件
    List<FileMinio> getAllFiles();

    // 根据任务ID查询文件
    FileMinio getFileByTaskId(@Param("taskId") String taskId);

    // 插入新文件
    int insertFile(FileMinio fileMinio);

    // 更新文件信息
    int updateFile(FileMinio fileMinio);

    // 删除文件
    int deleteFile(@Param("fileName") String fileName);

    List<FileMinio> getFileListByCondition(String fileName, String fileType, String taskId, Date startTime, Date endTime);

    FileMinio getNewMonthFileListByCondition(String taskId);

    FileMinio getNewTaskFileListByCondition(String taskId);


}