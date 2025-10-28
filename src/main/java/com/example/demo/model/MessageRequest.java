package com.example.demo.model;

import lombok.Data;

@Data
public class MessageRequest {

    private String sender;
    private String receiver;
    private String content;
}
