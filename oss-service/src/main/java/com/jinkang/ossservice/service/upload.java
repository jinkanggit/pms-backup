package com.jinkang.ossservice.service;

import org.springframework.stereotype.Service;

@Service
public interface upload {


    void uploadFileToOss(String fileName);
}
