package com.winter.enums;

import lombok.Getter;

/**
 * Author: Li
 * Date: 6/8/2025 14:21
 * Description: ViewContentType
 */
@Getter
public enum FileContentType {
    DEFAULT("default","application/octet-stream"),
    JPG("jpg", "image/jpeg"),
    TIFF("tiff", "image/tiff"),
    GIF("gif", "image/gif"),
    JFIF("jfif", "image/jpeg"),
    PNG("png", "image/png"),
    TIF("tif", "image/tiff"),
    ICO("ico", "image/x-icon"),
    JPEG("jpeg", "image/jpeg"),
    WBMP("wbmp", "image/vnd.wap.wbmp"),
    FAX("fax", "image/fax"),
    NET("net", "image/pnetvue"),
    JPE("jpe", "image/jpeg"),
    RP("rp", "image/vnd.rn-realpix");

    private final String prefix;
    private final String type;

    FileContentType(String prefix, String type) {
        this.prefix = prefix;
        this.type = type;
    }
}
