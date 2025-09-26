package com.winter.controller;

import cn.hutool.json.JSONObject;
import com.winter.annotation.Log;
import com.winter.mapperVO.UserInfo;
import com.winter.mapperVO.UserQuery;
import com.winter.pojo.ResponseResult;
import com.winter.service.UserService;
import lombok.RequiredArgsConstructor;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.Date;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserInfoController {
    @Value("${model.getUserListUrl}")
    private String getUserListUrl;

    private final UserService userService;

    @Log("查询用户")
    @GetMapping
    public ResponseResult<?> query(@RequestParam(required = false) String userName, @RequestParam(required = false) Integer enabled, @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startTime, @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime, int pageNum, int pageSize) {

        try {
            return ResponseResult.success(userService.getUsersByNameAndCreateTime(userName, enabled, startTime, endTime, pageNum, pageSize));

        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }

    @Log("同步用户数据")
    @PostMapping("/addUser")
    public ResponseResult<?> create(@RequestBody List<UserInfo> userInfos) {
        try {
            for (UserInfo userInfo : userInfos) {
                try {
                    userService.insertUser(userInfo);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return ResponseResult.success("同步用户数据成功");

        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }

    @Log("前端调同步用户数据接口")
    @GetMapping("/synUserList")
    public ResponseResult<?> synUserList() {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpGet httpGet = new HttpGet(getUserListUrl);

        try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
            int statusCode = response.getStatusLine().getStatusCode();
            String responseString = EntityUtils.toString(response.getEntity());
            if (statusCode == 200) {
                System.out.println("Response: " + responseString);
                JSONObject jsonObject = new JSONObject(responseString);
                return ResponseResult.success(jsonObject);
            } else {
                return ResponseResult.fail(500, responseString);
            }
        } catch (
                Exception e) {
            e.printStackTrace();
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }

    @Log("修改用户")
    @PutMapping
    public ResponseResult<?> update(@RequestBody UserQuery resources) {

        try {
            resources.setUpdateTime(new Date()); // 设置更新时间
            userService.update(resources);
            return ResponseResult.success("用户信息更新成功");

        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }


    @Log("删除用户")
    @DeleteMapping
    public ResponseResult<?> delete(@RequestBody List<Long> userIds) {

        try {
            userService.delete(userIds);
            return ResponseResult.success("删除用户成功");

        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }
}

