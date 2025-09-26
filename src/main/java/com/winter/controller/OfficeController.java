package com.winter.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.onlyoffice.model.documenteditor.Callback;
import com.onlyoffice.model.documenteditor.config.document.Type;
import com.onlyoffice.model.documenteditor.config.editorconfig.Mode;
import com.onlyoffice.service.documenteditor.callback.CallbackService;
import com.winter.annotation.Log;
import com.winter.mapper.TaskAutoGenMapper;
import com.winter.mapperVO.TaskAutoGen;
import com.winter.pojo.*;
import com.winter.service.ConfigService;
import com.winter.service.MinioService;
import com.winter.service.impl.FileMinioService;
import com.winter.utils.DateUtils;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;
import com.onlyoffice.model.documenteditor.Config;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Base64;
import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.regex.Pattern;

/**
 * Author: Li
 * Date: 6/7/2025 20:32
 * Description: OfficeController
 */
@CrossOrigin("*")
@RestController
@Slf4j
public class OfficeController {
    @Resource
    private ConfigService configService;
    @Resource
    private MinioClient minioClient;
    @Resource
    private CallbackService callbackService;
    @Value("${minio.endpoint}")
    private String endpoint;
    @Value("${minio.bucket-name}")
    private String bucketName;
    @Autowired
    MinioService minioService;
    @Value("${model.model_url}")
    private String model_url;

    @Value("${monthreport.monthreport_url}")
    private String monthreport_url;

    @Value("${monthreport.taskreport_url}")
    private String taskreport_url;

    @Value("${monthreport.taskList_url}")
    private String taskList_url;
    @Value("${minio.file-url}")
    private String file_url;

    @Autowired
    FileMinioService fileMinioService;
    @Autowired
    TaskAutoGenMapper taskAutoGenMapper;
    /* 在控制器里注入 */
    private final Executor reportExecutor = AsyncConfig.REPORT_EXEC;

    @GetMapping("/config")
    public Response<Config> getConfig(@RequestParam String fileUrl, @RequestParam Mode mode) {
        fileUrl = file_url + "/winter/" + fileUrl;
        Config config = this.configService.createConfig(fileUrl, mode, Type.DESKTOP);
        return Response.success(config);
    }

    @PostMapping("/callback")
    public String callback(final HttpServletRequest request,  // track file changes
                           @RequestParam("fileUrl") final String fileUrl,
                           @RequestBody final Callback body) {
        Callback callback;
        try {
            String authorization = request.getHeader("Authorization");
            if (StringUtils.isEmpty(authorization)) {
                return "{\"error\":1,\"message\":\"Request payload is empty\"}";
            }
            String token = authorization.replace("Bearer ", "");
            callback = this.callbackService.verifyCallback(body, token);
            this.callbackService.processCallback(callback, fileUrl);
        } catch (Exception e) {
            log.error("", e);
            return "{\"error\":1,\"message\":\"Request payload is empty\"}";
        }
        return "{\"error\":\"0\"}";
    }

    @PostMapping("/upload")
    public Response<String> uploadFile(@RequestParam("file") MultipartFile file, @RequestParam(required = false) String taskId) {
        try {        // 存储桶不存在则创建
            if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(this.bucketName).build())) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(this.bucketName).build());
//                System.out.printf("%s,创建成功\n", this.bucketName);
                log.info(this.bucketName + "创建bucket成功");
            } else {
                System.out.printf("%s,已存在\n", this.bucketName);
                log.info(this.bucketName + "bucket已存在");
            }
        } catch (Exception e) {
            log.error("", e);
            return Response.failed();
        }
        // 上传文件到 MinIO
        try (InputStream inputStream = file.getInputStream()) {
            String fileName = file.getOriginalFilename();
            if (StringUtils.isEmpty(fileName)) {
                return Response.failed("文件名不能为空");
            }
            String suffix = fileName.substring(fileName.lastIndexOf("."));
            if (StringUtils.isEmpty(suffix)) {
                return Response.failed("文件后缀不能为空");
            }
//            String fileNameNoSuffix=getFileNameWithoutSuffix(fileName);
//            String newFileName = fileNameNoSuffix+"-"+UUID.randomUUID() + suffix;
//            log.info("新的文件名字是"+newFileName);
            String newFileName = fileName;
            String contentType;
            // 将文档设置成下载类型
            if (Pattern.matches(".*\\.(docx|xlsx|pdf|pptx)$", fileName)) {
                contentType = "application/octet-stream";
            } else {
                contentType = file.getContentType();
            }
            PutObjectArgs args = PutObjectArgs.builder()
                    .bucket(this.bucketName)
                    .object(newFileName)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(contentType)
                    .build();
            this.minioClient.putObject(args);
            String url = StrUtil.format("{}/{}/{}", this.file_url, this.bucketName, newFileName);
            FileMinio fileMinio = new FileMinio();
            fileMinio.setCreateTime(new Date());
            fileMinio.setFileName(fileName);
            fileMinio.setFileUrl(null);
            if (fileName != null && fileName.contains("数据关联分析")) {//代表文件是模型分析的
                fileMinio.setFileType(0);
                fileMinio.setTaskId(taskId);
            } else if (fileName != null && fileName.contains("月")) {//代表文件是月度报告
                fileMinio.setFileType(1);
                fileMinio.setTaskId(taskId);
            } else {//2代表是任务报告
                fileMinio.setFileType(2);
                fileMinio.setTaskId(taskId);//待填入任务id
            }
            fileMinioService.insertFile(fileMinio);
            return Response.success(fileName);
        } catch (Exception e) {
            log.error("", e);
            return Response.failed();
        }
    }

    public String getFileNameWithoutSuffix(String fileName) {
        // 找到最后一个点的位置
        int lastDotIndex = fileName.lastIndexOf(".");
        // 如果文件名中没有点，或者点在文件名的开头，直接返回文件名
        if (lastDotIndex <= 0) {
            return fileName;
        }
        // 截取从开头到点之前的部分
        return fileName.substring(0, lastDotIndex);
    }

    /**
     * 文件下载
     *
     * @param fileName 文件名
     * @param response 响应
     * @return 成功 ？ 失败
     */
    @GetMapping("/download")
    @ResponseBody
    public void downloadFile(@RequestParam String fileName, HttpServletResponse response) {
        Map<String, Object> res = new HashMap<>();
        try (InputStream inputStream = minioService.downloadFile(fileName)) {

            // 文件名进行编码
            String encodedFileName = URLEncoder.encode(fileName, "UTF-8")
                    .replaceAll("\\+", "%20");

            // 设置响应内容类型
            response.setContentType("application/octet-stream");
            // 设置响应头，告知浏览器进行下载处理
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodedFileName);

            // 获取响应输出流
            ServletOutputStream outputStream = response.getOutputStream();
            // 文件内容写入响应输出流
            byte[] buffer = new byte[1024];

            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.flush();

        } catch (Exception e) {
            log.error("文件下载失败", e);

        }

    }

    /**
     * 删除文件
     *
     * @param
     * @return 删除结果
     */
    @GetMapping("/deleteFile")
    public ResponseResult<?> deleteFile(@RequestParam String fileName) {
        fileName = file_url + "/winter/" + fileName;

        try {
            Map<String, Object> response = new HashMap<>();
            boolean deleted = minioService.deleteFile(fileName);
            fileMinioService.deleteFile(fileName);
            if (deleted) {
                response.put("success", true);
                response.put("message", "文件删除成功");
                return ResponseResult.success("文件删除成功");
            } else {
                response.put("success", false);
                response.put("message", "文件删除失败");
                return ResponseResult.fail("文件删除失败");
            }

        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }

    /**
     * 获取文件列表
     *
     * @return 文件列表
     */
    @GetMapping("/files")
    public ResponseEntity<List<FileInfoDTO>> getFiles() {
        List<FileInfoDTO> files = minioService.listFiles();
        return ResponseEntity.ok(files);
    }


    @Log("查询文件列表")
    @GetMapping("/getFileListByCondition")
    public ResponseResult<?> getFileListByCondition(@RequestParam(required = false) String fileName, @RequestParam(required = false) String fileType, @RequestParam(required = false) String taskId, @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startTime, @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endTime, int pageNum, int pageSize) {

        try {
            return ResponseResult.success(fileMinioService.getFileListByCondition(fileName, fileType, taskId, startTime, endTime, pageNum, pageSize));

        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }

    @Log("查询最新月报和任务文件")
    @GetMapping("/getNewFileListByCondition")
    public ResponseResult<?> getNewFileListByCondition(@RequestParam(required = false) String taskId) {

        try {
            return ResponseResult.success(fileMinioService.getNewFileListByCondition(taskId));

        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }


    @PostMapping("/model")
    public ResponseResult<?> model(@RequestBody String jsonInputString) {
        System.out.println(jsonInputString);
        try {
            // 创建 HttpClient
            CloseableHttpClient httpClient = HttpClients.createDefault();

            // 设置请求地址
            String url = model_url;
            HttpPost httpPost = new HttpPost(url);

            // 对 JSON 输入字符串进行 Base64 编码
            String base64EncodedString = Base64.getEncoder().encodeToString(jsonInputString.getBytes("UTF-8"));
            // 设置请求体
            String data = "{\"key\": \"" + base64EncodedString + "\"}";
            // 设置请求头
            httpPost.setHeader("Content-Type", "application/json; charset=UTF-8");
            httpPost.setHeader("Content-Encoding", "base64");  // 可选：告知服务器请求体是 Base64 编码

            // 设置请求体为 Base64 编码后的字符串
            httpPost.setEntity(new StringEntity(data));

            // 发送请求
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                // 获取响应内容
                int statusCode = response.getStatusLine().getStatusCode();
                String responseString = EntityUtils.toString(response.getEntity());
                if (statusCode == 200) {
                    System.out.println("Response: " + responseString);
                    JSONObject jsonObject = new JSONObject(responseString);
                    // 返回响应内容
                    return ResponseResult.success(jsonObject);
                } else {
                    return ResponseResult.fail(500, "调用模型失败");

                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            // 返回错误信息
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }

    @PostMapping("/month_report")
    public ResponseResult<?> monthReport(
            @RequestBody MonthReportParam monthReportParam) {
        CompletableFuture.supplyAsync(() -> doMonthReportSync(monthReportParam),
                reportExecutor);
        // 这一行就是全部异步化：把原来所有同步代码扔进城池里
        return ResponseResult.success(200);  // 自定义线程池，见下
    }

    /* --------------- 下面这段就是你原来整段逻辑，原封不动 --------------- */
    private ResponseResult<?> doMonthReportSync(MonthReportParam monthReportParam) {
        try {
            Gson gson = new Gson();
            String jsonInputString = gson.toJson(monthReportParam);
            System.out.println("月度报告入参：" + jsonInputString);

            CloseableHttpClient httpClient = HttpClients.createDefault();
            HttpPost httpPost = new HttpPost(monthreport_url);

            String base64EncodedString =
                    Base64.getEncoder().encodeToString(jsonInputString.getBytes("UTF-8"));
            String data = "{\"key\": \"" + base64EncodedString + "\"}";

            httpPost.setHeader("Content-Type", "application/json; charset=UTF-8");
            httpPost.setEntity(new StringEntity(data));

            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                int statusCode = response.getStatusLine().getStatusCode();
                String responseString = EntityUtils.toString(response.getEntity());
                if (statusCode == 200) {
                    System.out.println("Response: " + responseString);
                    JSONObject jsonObject = new JSONObject(responseString);
                    return ResponseResult.success(jsonObject);
                } else {
                    return ResponseResult.fail(500, responseString);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }

    @PostMapping("/task_report")
    public ResponseResult<?> taskReport(
            @RequestBody MonthReportParam monthReportParam) {
        CompletableFuture.supplyAsync(() -> dotaskReportSync(monthReportParam),
                reportExecutor);
        // 这一行就是全部异步化：把原来所有同步代码扔进城池里
        return ResponseResult.success(200);  // 自定义线程池，见下
    }

    private ResponseResult<?> dotaskReportSync(MonthReportParam monthReportParam) {
        try {
            Gson gson = new Gson();
            String jsonInputString = gson.toJson(monthReportParam);
            System.out.println("任务报告入参：" + jsonInputString);

            CloseableHttpClient httpClient = HttpClients.createDefault();
            HttpPost httpPost = new HttpPost(taskreport_url);

            String base64EncodedString =
                    Base64.getEncoder().encodeToString(jsonInputString.getBytes("UTF-8"));
            String data = "{\"key\": \"" + base64EncodedString + "\"}";

            httpPost.setHeader("Content-Type", "application/json; charset=UTF-8");
            httpPost.setEntity(new StringEntity(data));

            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                int statusCode = response.getStatusLine().getStatusCode();
                String responseString = EntityUtils.toString(response.getEntity());
                if (statusCode == 200) {
                    System.out.println("Response: " + responseString);
                    JSONObject jsonObject = new JSONObject(responseString);
                    return ResponseResult.success(jsonObject);
                } else {
                    return ResponseResult.fail(500, responseString);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }

    @Log("获取当前登录人id")
    @GetMapping("/getCurrentLoginUserID")
    public ResponseResult<?> getCurrentLoginUserID() {

        try {
            return ResponseResult.success("1");

        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }


    @PostMapping("/updateOpen")
    public ResponseResult<?> updateOpen(@RequestBody TaskAutoGen taskAutoGen) {
        try {

            TaskAutoGen taskAutoGen1 = taskAutoGenMapper.selectByTaskId(taskAutoGen.getTaskId());
            if (taskAutoGen1 != null) {
                taskAutoGenMapper.updateByCondition(taskAutoGen);
            } else {
                taskAutoGenMapper.insert(taskAutoGen);
            }
            return ResponseResult.success("更新报告日期和开关成功");
        } catch (Exception e) {
            return ResponseResult.fail(500, "服务器错误：" + e.getMessage());
        }
    }


//    @Scheduled(cron = "0 0 6 * * ?")
//    @Scheduled(cron = "* * * * * ?")
    public void runAt6AM() {
        // TODO: 查询开关为 Y 的任务并调用生成逻辑
        System.out.println(LocalDateTime.now() + " >>> 6 点定时任务开始执行...");
        CloseableHttpClient httpClient = HttpClients.createDefault();
        String url = taskList_url + "?current=1&size=1000&taskStatus=1";

        // 2. 创建 GET 请求
        HttpGet httpGet = new HttpGet(url);

        // 发送请求
        List<String> taskids = new ArrayList<>();
        try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
            // 获取响应内容
            int statusCode = response.getStatusLine().getStatusCode();
            String responseString = EntityUtils.toString(response.getEntity());
            if (statusCode == 200) {
                System.out.println("Response: " + responseString);
                JSONObject jsonObject = new JSONObject(responseString);
                // 2. 只取 records 数组

                JSONArray records = jsonObject.getJSONObject("data")
                        .getJSONArray("records");
                for (int i = 0; i < records.size(); i++) {
                    JSONObject task = records.getJSONObject(i);
                    String taskId = task.getStr("id");
                    taskids.add((taskId));
                }

            } else {
                return;
            }

            TaskAutoGen taskAutoGen = new TaskAutoGen();
            taskAutoGen.setIsOrNot("Y");//查出开关为打开的
            List<TaskAutoGen> taskAutoGens = taskAutoGenMapper.selectByCondition(taskAutoGen);
            if (taskids != null && taskAutoGens != null) {
                for (TaskAutoGen autoGen : taskAutoGens) {
                    if (taskids.contains(autoGen.getTaskId())) {//代表任务在进行中
                        String[] dates = DateUtils.currentAndLastMonth(autoGen.getGenDate());
                        MonthReportParam monthReportParam = new MonthReportParam();
                        ArrayList<TimeVO> timeVOS = new ArrayList<>();
                        TimeVO timeVO = new TimeVO();
                        timeVO.setStartTime(dates[0]);
                        timeVO.setEndTime(dates[1]);
                        timeVOS.add(timeVO);
                        monthReportParam.setTaskId(Integer.valueOf(autoGen.getTaskId()));
                        monthReportParam.setTaskStartTime(autoGen.getTaskStartTime());
                        monthReportParam.setTaskEndTime(autoGen.getTaskEndTime());
                        monthReportParam.setTimes(timeVOS);
                        taskReport(monthReportParam);

                    }

                }
            }
        } catch (Exception e) {
            e.printStackTrace();

        }

    }
}
