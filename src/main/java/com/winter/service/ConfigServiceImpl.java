package com.winter.service;

import cn.hutool.core.util.StrUtil;
import com.onlyoffice.model.documenteditor.config.EditorConfig;
import com.onlyoffice.manager.security.JwtManager;
import com.onlyoffice.model.common.User;
import com.onlyoffice.model.documenteditor.Config;
import com.onlyoffice.model.documenteditor.config.Document;
import com.onlyoffice.model.documenteditor.config.document.*;
import com.onlyoffice.model.documenteditor.config.document.permissions.CommentGroups;
import com.onlyoffice.model.documenteditor.config.editorconfig.*;
import com.onlyoffice.model.documenteditor.config.editorconfig.customization.Goback;
import io.minio.MinioClient;
import io.minio.StatObjectArgs;
import io.minio.StatObjectResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
//import org.hibernate.service.spi.ServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Author: Li
 * Date: 6/15/2025 23:12
 * Description: 获取配置信息，该配置决定了页面的按钮及菜单的显示
 * 文档地址：https://api.onlyoffice.com/zh-CN/docs/docs-api/usage-api/config/editor
 */
@Component
@Slf4j
public class ConfigServiceImpl implements ConfigService {
    @Resource
    private JwtManager jwtManager;
    @Value("${docservice.security.key}")
    private String secretKey;
    @Value("${docservice.security.enable}")
    private Boolean securityEnable;
    @Value("${docservice.callback}")
    private String callback;
    @Value("${minio.bucket-name}")
    private  String bucketName;
    @Resource
    private MinioClient minioClient;

    public Config createConfig(final String fileUrl, final Mode mode, final Type pageType) {
        // @TODO fileUrl可以是fileId, 在这里可以根据fileId查询数据库中具体的文件信息进行填充
        DocumentType documentType = this.getDocumentType(fileUrl);
        // 文档配置
        Document document = this.getDocument(fileUrl, pageType);
        // 编辑器配置
        EditorConfig editorConfig = this.getEditorConfig(fileUrl, mode, pageType);
        Config config = Config.builder()
                .width("100%")
                .height("100%")
                .type(pageType)
                .documentType(documentType)
                .document(document)
                .editorConfig(editorConfig)
                .build();
        // 是否开启jwt签名秘钥
        if (Boolean.TRUE.equals(this.securityEnable)) {
            String token = this.jwtManager.createToken(config, secretKey);
            config.setToken(token);
        }
        return config;
    }

    /**
     * 编辑器配置，设置文档转换服务回调地址
     */
    public EditorConfig getEditorConfig(String fileUrl, Mode mode, Type type)  {
        Permissions permissions = this.getPermissions();
        EditorConfig editorConfig = EditorConfig.builder()
                // 设置文档创建的接口地址，这里禁止在编辑器中创建文档，设置为null，文档编辑器将隐藏创建文档的按钮
                .createUrl(null)
                .lang("zh") // zh | en
                .mode(mode)
                .user(this.getUser())
                .recent(null)
                .templates(null)
                .customization(this.getCustomization())
                .plugins(null)
                .build();
        if (permissions != null && (Boolean.TRUE.equals(permissions.getEdit()) || Boolean.TRUE.equals(permissions.getFillForms()) || Boolean.TRUE.equals(permissions.getComment()) || Boolean.TRUE.equals(permissions.getReview())) && mode.equals(Mode.EDIT)) {
            //！！！编辑时的回调地址，文档转换服务将会调用该接口，完成文档保存更新
            String callbackUrl = null;
            try {
                callbackUrl = StrUtil.format("{}?fileUrl={}", this.callback, URLEncoder.encode(fileUrl, "UTF-8"));
            } catch (UnsupportedEncodingException e) {
                throw new RuntimeException(e);
            }
            editorConfig.setCallbackUrl(callbackUrl);
        }
        return editorConfig;
    }

    /**
     * 获取文档相关的配置
     */
    public Document getDocument(String fileUrl, Type type)  {
        // 文档标题
        String documentName = this.getDocumentName(fileUrl);
        /*
         * 定义服务用来识别文档的唯一文档标识符。如果发送了已知key，则将从缓存中获取文档。
         * 每次编辑和保存文档时，都必须重新生成key。文档 url 可以用作 key，但不能使用特殊字符，长度限制为 128 个符号。
         * :::请注意， 对于连接到同一文档服务器的所有独立服务，密钥必须是唯一的。
         * 否则，服务可能会从编辑器缓存中打开其他人的文件。如果多个第三方集成商连接到同一文档服务器，他们也必须提供唯一的密钥。
         * 可以使用的关键字符： 0-9, a-z, A-Z, -._=。 最大密钥长度为 128 个字符。 :::
         *
         * ！！！！这里获取minio中的文件名+最后修改时间生成hash随机字符串作为key，这样key值和文件版本对应有效利用文档转换服务中的缓存策略
         * key的生成策略非常重要！！！，如果每次都生成新的key会造成文件的缓存失效，文档转换服务将重新下载文件，可能导致文件不一致
         */
        String key;
        try {
            StatObjectResponse stat = this.minioClient.statObject(StatObjectArgs.builder()
                    .bucket(this.bucketName)
                    .object(documentName)
                    .build());
            ZonedDateTime zonedDateTime = stat.lastModified();
            // 将 ZonedDateTime 转换为 Instant
            Instant instant = zonedDateTime.toInstant();
            // 获取时间戳（毫秒）
            long timestamp = instant.toEpochMilli();
            key = DigestUtils.sha256Hex(documentName + timestamp);;
        }catch (Exception e) {
            key = UUID.randomUUID().toString();
            log.error("获取文件信息失败", e);
        }
        String suffix = this.getExtension(fileUrl);
        return Document.builder()
                // docx | pptx | xlsx | pdf ， 获取文件后缀
                .fileType(suffix)
                .key(key)
                .title(documentName)
                // 文档下载地址，这个地址提供给文档转换服务，用于下载文档。
                .url(fileUrl)
                .info(this.getInfo())
                .permissions(this.getPermissions())
                .build();
    }

    public DocumentType getDocumentType(String fileUrl) {
        if (Pattern.matches(".*\\.docx$", fileUrl)) {
            return DocumentType.WORD;
        } else if (Pattern.matches(".*\\.pptx$", fileUrl)) {
            return DocumentType.SLIDE;
        } else if (Pattern.matches(".*\\.xlsx$", fileUrl)) {
            return DocumentType.CELL;
        } else if (Pattern.matches(".*\\.pdf$", fileUrl)) {
            // ！！！这里不是写错了，而是onlyoffice默认读取pdf为word，所以这里返回WORD
            return DocumentType.WORD;
        } else {
            throw new RuntimeException("未知的文件类型");
        }
    }

    public String getDocumentName(String fileUrl) {
        String fileName = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
        if (StringUtils.isEmpty(fileName)) {
            throw new RuntimeException("文件名不能为空");
        }
        return fileName.split("\\?")[0];
    }

    public String getExtension(String fileUrl) {
        String suffix = fileUrl.substring(fileUrl.lastIndexOf(".") + 1);
        if (StringUtils.isEmpty(suffix)) {
            throw new RuntimeException("无法读取文件扩展名");
        }
        String ext = suffix.split("\\?")[0];
        if (!Pattern.matches("docx|pptx|xlsx|pdf", ext)) {
            throw new RuntimeException("文件扩展名不合法");
        }
        return ext;
    }

    /**
     * 包含文档的附加参数（文档所有者、存储文档的文件夹、上传日期、共享设置）；
     */
    public Info getInfo() {
        // @TODO 查询数据库获取当前文档的信息填充
        return Info.builder()
                .owner("文档所有人")
                .favorite(false)
                // 文档上传时间
                .uploaded("20250607")
                .build();
    }

    /**
     * 获取当前用户对文件的权限
     */
    public Permissions getPermissions() {
        // @TODO 获取当前登录的用户，查询他对该文件的权限
        return Permissions.builder()
                .chat(false)
                .comment(true)
                .commentGroups(new CommentGroups())
                .copy(true)
                .download(true)
                .edit(true)
                .fillForms(true)
                .modifyContentControl(true)
                .modifyFilter(true)
                .print(true)
                .protect(false)
                .review(true)
                .reviewGroups(new ArrayList<>(0))
                .userInfoGroups(new ArrayList<>(0))
                .build();
    }

    /**
     * 获取当前登录人的用户信息，作为文档编辑人显示
     */
    public User getUser() {
        // @TODO 获取当前登录人信息
        User user = User.builder()
                .id("1")
                .name("winter")
                .image("")
                .build();
        return user;
    }

    /**
     * 定义编辑器需要显示的按钮、菜单
     */
    public Customization getCustomization() {
        Goback goback = Goback.builder()
                .url("")
                .build();
        // 允许自定义编辑器界面，使其看起来像您的其他产品（如果有），并更改附加按钮、链接、更改徽标和编辑器所有者详细信息的显示或不显示
        Customization customization = Customization.builder()
                .autosave(true) // if the Autosave menu option is enabled or disabled
                .comments(true) // if the Comments menu button is displayed or hidden
                .compactHeader(false) /* if the additional action buttons are displayed
    in the upper part of the editor window header next to the logo (false) or in the toolbar (true) */
                .compactToolbar(false) // if the top toolbar type displayed is full (false) or compact (true)
                .forcesave(false)/* add the request for the forced file saving to the callback handler
    when saving the document within the document editing service */
                .help(false)  //  if the Help menu button is displayed or hidden
                .hideRightMenu(false) // if the right menu is displayed or hidden on first loading
                .hideRulers(false) // if the editor rulers are displayed or hidden
                .feedback(false)
                .goback(goback)
                .plugins(false)
                .build();

        return customization;
    }
}
