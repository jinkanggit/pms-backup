package com.jinkang.ossservice.service.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.common.auth.CredentialsProviderFactory;
import com.aliyun.oss.common.auth.EnvironmentVariableCredentialsProvider;
import com.aliyuncs.exceptions.ClientException;
import com.jinkang.ossservice.service.upload;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;

@Service
@Slf4j
public class uploadImpl implements upload {

    // Endpoint以华东1（杭州）为例，其它Region请按实际情况填写。
    private static final String endpoint = "https://oss-cn-chengdu.aliyuncs.com";

    // 填写Bucket名称，例如exampleBucket。
    private static final String bucketName = "personal-blog-2024";

    // 填写Object完整路径，例如exampled/example-object.txt。Object完整路径中不能包含Bucket名称。
    private static final String objectDir = "dateBase/";

    @Override
    public void uploadFileToOss(String fileName) {
        // 从环境变量中获取访问凭证。运行本代码示例之前，请确保已设置环境变量OSS_ACCESS_KEY_ID和OSS_ACCESS_KEY_SECRET。
        EnvironmentVariableCredentialsProvider credentialsProvider = null;
        try {
            credentialsProvider = CredentialsProviderFactory.newEnvironmentVariableCredentialsProvider();
        } catch (ClientException e) {
            log.error("从系统环境变量中获取ak、sk出错", e);
        }

        // 创建OSSClient实例。
        OSS ossClient = new OSSClientBuilder().build(endpoint, credentialsProvider);

        try {
            String content = "Hello OSS";
            ossClient.putObject(bucketName, fileName, new ByteArrayInputStream(content.getBytes()));
        } catch (OSSException oe) {
            log.error("捕获到一个OSSException异常，这意味着您的请求向OSS发出，但由于某种原因被拒绝，并返回一个错误响应。", oe);
            log.error("Error Message:{},Error Code:{},Request ID:{},Host ID:{}", oe.getErrorMessage(), oe.getErrorCode(), oe.getRequestId(), oe.getHostId());
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }
}
