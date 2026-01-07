package com.fotonhanh.controller;

import com.fotonhanh.model.ResultInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class TestController {

    @GetMapping("/ping")
    public String create(){
        return "pingggg";
    }

    @GetMapping("/pong")
    public ResultInfo<?> pong(){
        return ResultInfo.builder()
                .message("Ponggg V2.2").build();
    }
}
