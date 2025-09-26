package com.winter.enums;

import lombok.Getter;

@Getter
public enum PortType {
    H5("H5", "手机端"),
    WEB("WEB","控制台");

    private final String type;
    private final String message;
    PortType(String type, String message){
        this.type = type;
        this.message = message;
    }

    public boolean isWeb(){
        return WEB.getType().equals(this.type);
    }
}
