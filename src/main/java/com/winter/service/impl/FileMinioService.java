package com.winter.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.winter.mapper.FileMinioMapper;
import com.winter.mapper.TaskAutoGenMapper;
import com.winter.mapperVO.TaskAutoGen;
import com.winter.mapperVO.UserQuery;
import com.winter.pojo.FileMinio;
import com.winter.pojo.FileMonthAndTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;


import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class FileMinioService {

    @Autowired
    private FileMinioMapper fileMinioMapper;

    @Autowired
    private TaskAutoGenMapper taskAutoGenMapper;

    public List<FileMinio> getAllFiles() {
        return fileMinioMapper.getAllFiles();
    }

    public FileMinio getFileByTaskId(String taskId) {
        return fileMinioMapper.getFileByTaskId(taskId);
    }

    @Transactional(rollbackFor = Exception.class)
    public int insertFile(FileMinio fileMinio) {
        return fileMinioMapper.insertFile(fileMinio);
    }

    @Transactional(rollbackFor = Exception.class)
    public int updateFile(FileMinio fileMinio) {
        return fileMinioMapper.updateFile(fileMinio);
    }

    @Transactional(rollbackFor = Exception.class)
    public int deleteFile(String fileName) {
        return fileMinioMapper.deleteFile(fileName);
    }

    public PageInfo<FileMinio> getFileListByCondition(String fileName, String fileType, String taskId, Date startTime, Date endTime, int pageNum, int pageSize) {
        // 启动分页功能
        PageHelper.startPage(pageNum, pageSize);
        List<FileMinio> fileListByCondition = fileMinioMapper.getFileListByCondition(fileName, fileType, taskId, startTime, endTime);
        return new PageInfo<>(fileListByCondition);
    }

    public FileMonthAndTask getNewFileListByCondition(String taskId) {
        FileMonthAndTask fileList = new FileMonthAndTask();
        FileMinio file1 = fileMinioMapper.getNewMonthFileListByCondition(taskId);
        FileMinio file2 = fileMinioMapper.getNewTaskFileListByCondition(taskId);
        TaskAutoGen taskAutoGen = taskAutoGenMapper.selectByTaskId(taskId);
        if(taskAutoGen!=null ){
            fileList.setGenDate(taskAutoGen.getGenDate());
            fileList.setIsOrNot(taskAutoGen.getIsOrNot());
        }

        fileList.setFileNewestMonth(file1);
        fileList.setFileNewestTask(file2);
        return fileList;
    }
}