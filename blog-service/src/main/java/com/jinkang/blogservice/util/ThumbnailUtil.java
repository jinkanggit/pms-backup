package com.jinkang.blogservice.util;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;

/**
 * 图片缩略图工具类
 */
public class ThumbnailUtil {

    /**
     * 读取图片尺寸
     * @param inputStream 图片输入流
     * @return [width, height]，读取失败返回null
     */
    public static int[] getImageDimensions(InputStream inputStream) {
        try {
            BufferedImage image = ImageIO.read(inputStream);
            if (image != null) {
                return new int[]{image.getWidth(), image.getHeight()};
            }
        } catch (Exception e) {
            // 忽略，返回null
        }
        return null;
    }
}
