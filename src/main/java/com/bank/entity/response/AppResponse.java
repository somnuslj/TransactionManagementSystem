package com.bank.entity.response;

import lombok.Data;
import org.springframework.http.HttpStatus;

@Data
public class AppResponse {
    int code;
    String message;
    Object data;

    public static AppResponse success(Object data) {
        AppResponse appResponse = new AppResponse();
        appResponse.setCode((HttpStatus.OK.value()));
        appResponse.setData(data);
        return appResponse;
    }

    public static AppResponse success() {
        AppResponse appResponse = new AppResponse();
        appResponse.setCode((HttpStatus.OK.value()));
        return appResponse;
    }

    public static AppResponse failed(int code, String message) {
        AppResponse appResponse = new AppResponse();
        appResponse.setCode(code);
        appResponse.setMessage(message);
        return appResponse;
    }
}
