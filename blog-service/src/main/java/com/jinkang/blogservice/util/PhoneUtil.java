package com.jinkang.blogservice.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 手机号验证工具类
 * 提供中国手机号格式验证功能
 * author: jinking
 * create: 2024-01-08
 */
public class PhoneUtil {

    /**
     * 验证手机号格式是否正确
     * 支持的手机号段：13x、14[1,2,3,5,7,8,9]、15x、166、191、17x、18x、19[8,9]
     *
     * @param mobile 待验证的手机号
     * @return 验证通过返回true，否则返回false
     */
    public static boolean checkMobile(String mobile) {
        // 手机号正则表达式，覆盖主流手机号段
        String phone_regex = "^((13[0-9])|(14[1,2,3,5,7,8,9])|(15[0-9])|(166)|(191)|(17[0,1,2,3,5,6,7,8])|(18[0-9])|(19[8|9]))\\d{8}$";
        
        // 首先检查长度是否为11位
        if (mobile == null || mobile.length() != 11) {
            return false;
        }
        
        // 使用正则表达式验证格式
        Pattern p = Pattern.compile(phone_regex);
        Matcher m = p.matcher(mobile);
        return m.matches();
    }
}

