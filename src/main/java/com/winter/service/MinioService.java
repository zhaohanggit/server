package com.winter.service;


import com.winter.pojo.FileInfoDTO;
import io.minio.*;
import io.minio.errors.MinioException;
import io.minio.http.Method;
import io.minio.messages.Item;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;


@Slf4j
@Service
@RequiredArgsConstructor
public class MinioService {
    private final MinioClient minioClient;

//    private final MinioConfig minioConfig;
    @Value("${minio.bucket-name}")
    private  String bucketName;
//    @Resource
//    private MinioClient minioClient;


    /**
     * 获取文件访问URL
     *
     * @param objectName 对象名称
     * @return 文件访问URL
     */
    public String getFileUrl(String objectName) {
        try {
            return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder().bucket(bucketName).object(objectName).method(Method.GET).expiry(7, TimeUnit.DAYS) // URL有效期7天
                    .build());
        } catch (Exception e) {
            log.error("获取文件URL失败: {}", e.getMessage(), e);
            return "";
        }
    }

    /**
     * 从MinIO下载文件
     *
     * @param objectName 对象名称
     * @return 文件输入流
     */
    public InputStream downloadFile(String objectName) {
        try {
            return minioClient.getObject(GetObjectArgs.builder().bucket(bucketName).object(objectName).build());
        } catch (Exception e) {
            log.error("从MinIO下载文件失败: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 删除MinIO中的文件
     *
     * @param objectName 对象名称
     * @return 是否删除成功
     */
    public boolean deleteFile(String objectName) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder().bucket(bucketName).object(objectName).build());
            return true;
        } catch (Exception e) {
            log.error("删除MinIO文件失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 获取MinIO中所有文件的列表
     *
     * @return 文件信息列表
     */
    public List<FileInfoDTO> listFiles() {
        List<FileInfoDTO> fileList = new ArrayList<>();
        try {
            // 列出存储桶中的所有对象
            Iterable<Result<Item>> results = minioClient.listObjects(ListObjectsArgs.builder().bucket(bucketName).build());

            for (Result<Item> result : results) {
                Item item = result.get();
                String objectName = item.objectName();

                // 跳过目录对象
                if (objectName.endsWith("/")) {
                    continue;
                }

                // 获取文件名和扩展名
                String fileName = objectName;
                String fileExtension = "";
                int dotIndex = objectName.lastIndexOf('.');
                if (dotIndex > 0) {
                    fileExtension = objectName.substring(dotIndex + 1);
                }

                // 获取文件键（去除扩展名）
                String fileKey = dotIndex > 0 ? objectName.substring(0, dotIndex) : objectName;

                // 获取文件URL
                String fileUrl = getFileUrl(objectName);

                // 创建文件信息对象
                FileInfoDTO fileInfo = new FileInfoDTO();
                fileInfo.setFileName(fileName);
                fileInfo.setFileUrl(fileUrl);
                fileInfo.setFileType(fileExtension);
                fileInfo.setFileKey(fileKey);

                // 将上传时间设置为最后修改时间
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//                fileInfo.setUploadTime(Long.parseLong(dateFormat.format(new Date(item.lastModified().toEpochSecond() * 1000))));

                fileList.add(fileInfo);
            }
        } catch (Exception e) {
            log.error("获取文件列表失败: {}", e.getMessage(), e);
        }

        // 按最后修改时间降序排序
        fileList.sort((a, b) -> {
            try {
                SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Date dateA = format.parse(String.valueOf(a.getUploadTime()));
                Date dateB = format.parse(String.valueOf(b.getUploadTime()));
                return dateB.compareTo(dateA);
            } catch (Exception e) {
                return 0;
            }
        });

        return fileList;
    }
}
