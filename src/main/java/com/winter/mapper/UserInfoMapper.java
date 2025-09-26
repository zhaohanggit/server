package com.winter.mapper;

import com.winter.mapperVO.UserInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserInfoMapper {
    void insertUser(UserInfo userInfo);

    void deleteAllUsers();
}
