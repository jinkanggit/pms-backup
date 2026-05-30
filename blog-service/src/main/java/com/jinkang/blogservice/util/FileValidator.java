package com.jinkang.blogservice.util;

import com.jinkang.blogservice.exception.FileUploadException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

@Slf4j
public class FileValidator {

    public static final Map<String, List<byte[]>> IMAGE_MAGIC_NUMBERS = new HashMap<>();
    public static final Map<String, List<byte[]>> AUDIO_MAGIC_NUMBERS = new HashMap<>();
    public static final Map<String, List<byte[]>> DOCUMENT_MAGIC_NUMBERS = new HashMap<>();

    public static final Set<String> ALLOWED_IMAGE_EXTENSIONS = new HashSet<>(Arrays.asList(
            ".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp", ".svg"
    ));

    public static final Set<String> ALLOWED_AUDIO_EXTENSIONS = new HashSet<>(Arrays.asList(
            ".mp3", ".wav", ".ogg", ".flac", ".aac", ".m4a"
    ));

    public static final Set<String> ALLOWED_DOCUMENT_EXTENSIONS = new HashSet<>(Arrays.asList(
            ".pdf", ".doc", ".docx", ".xls", ".xlsx", ".ppt", ".pptx", ".txt", ".md", ".html"
    ));

    public static final Set<String> ALLOWED_ALL_EXTENSIONS = new HashSet<>();

    static {
        IMAGE_MAGIC_NUMBERS.put(".jpg", Arrays.asList(
                new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}
        ));
        IMAGE_MAGIC_NUMBERS.put(".jpeg", Arrays.asList(
                new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}
        ));
        IMAGE_MAGIC_NUMBERS.put(".png", Arrays.asList(
                new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47}
        ));
        IMAGE_MAGIC_NUMBERS.put(".gif", Arrays.asList(
                new byte[]{0x47, 0x49, 0x46, 0x38}
        ));
        IMAGE_MAGIC_NUMBERS.put(".bmp", Arrays.asList(
                new byte[]{0x42, 0x4D}
        ));
        IMAGE_MAGIC_NUMBERS.put(".webp", Arrays.asList(
                new byte[]{0x52, 0x49, 0x46, 0x46}
        ));

        AUDIO_MAGIC_NUMBERS.put(".mp3", Arrays.asList(
                new byte[]{(byte) 0xFF, (byte) 0xFB},
                new byte[]{(byte) 0xFF, (byte) 0xF3},
                new byte[]{(byte) 0xFF, (byte) 0xF2},
                new byte[]{0x49, 0x44, 0x33}
        ));
        AUDIO_MAGIC_NUMBERS.put(".wav", Arrays.asList(
                new byte[]{0x52, 0x49, 0x46, 0x46}
        ));
        AUDIO_MAGIC_NUMBERS.put(".ogg", Arrays.asList(
                new byte[]{0x4F, 0x67, 0x67, 0x53}
        ));
        AUDIO_MAGIC_NUMBERS.put(".flac", Arrays.asList(
                new byte[]{0x66, 0x4C, 0x61, 0x43}
        ));
        AUDIO_MAGIC_NUMBERS.put(".aac", Arrays.asList(
                new byte[]{(byte) 0xFF, (byte) 0xF1},
                new byte[]{(byte) 0xFF, (byte) 0xF9}
        ));
        AUDIO_MAGIC_NUMBERS.put(".m4a", Arrays.asList(
                new byte[]{0x00, 0x00, 0x00, 0x20, 0x66, 0x74, 0x79, 0x70}
        ));

        DOCUMENT_MAGIC_NUMBERS.put(".pdf", Arrays.asList(
                new byte[]{0x25, 0x50, 0x44, 0x46}
        ));
        DOCUMENT_MAGIC_NUMBERS.put(".doc", Arrays.asList(
                new byte[]{(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0}
        ));
        DOCUMENT_MAGIC_NUMBERS.put(".docx", Arrays.asList(
                new byte[]{0x50, 0x4B, 0x03, 0x04}
        ));
        DOCUMENT_MAGIC_NUMBERS.put(".xls", Arrays.asList(
                new byte[]{(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0}
        ));
        DOCUMENT_MAGIC_NUMBERS.put(".xlsx", Arrays.asList(
                new byte[]{0x50, 0x4B, 0x03, 0x04}
        ));
        DOCUMENT_MAGIC_NUMBERS.put(".ppt", Arrays.asList(
                new byte[]{(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0}
        ));
        DOCUMENT_MAGIC_NUMBERS.put(".pptx", Arrays.asList(
                new byte[]{0x50, 0x4B, 0x03, 0x04}
        ));

        ALLOWED_ALL_EXTENSIONS.addAll(ALLOWED_IMAGE_EXTENSIONS);
        ALLOWED_ALL_EXTENSIONS.addAll(ALLOWED_AUDIO_EXTENSIONS);
        ALLOWED_ALL_EXTENSIONS.addAll(ALLOWED_DOCUMENT_EXTENSIONS);
    }

    public static void validateImageFile(MultipartFile file) {
        validateFile(file, ALLOWED_IMAGE_EXTENSIONS, IMAGE_MAGIC_NUMBERS, "图片");
    }

    public static void validateAudioFile(MultipartFile file) {
        validateFile(file, ALLOWED_AUDIO_EXTENSIONS, AUDIO_MAGIC_NUMBERS, "音频");
    }

    public static void validateDocumentFile(MultipartFile file) {
        validateFile(file, ALLOWED_DOCUMENT_EXTENSIONS, DOCUMENT_MAGIC_NUMBERS, "文档");
    }

    public static void validateAnyFile(MultipartFile file) {
        validateFile(file, ALLOWED_ALL_EXTENSIONS, null, "文件");
    }

    private static void validateFile(MultipartFile file, Set<String> allowedExtensions,
                                     Map<String, List<byte[]>> magicNumbersMap, String fileType) {
        if (file == null || file.isEmpty()) {
            throw new FileUploadException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            throw new FileUploadException("文件名不能为空");
        }

        if (originalFilename.contains("..") || originalFilename.contains("/") || originalFilename.contains("\\")) {
            throw new FileUploadException("文件名包含非法字符");
        }

        String extension = FileUtils.getExtName(originalFilename).toLowerCase();
        if (!allowedExtensions.contains(extension)) {
            throw new FileUploadException("不支持的" + fileType + "类型，仅支持: " + String.join(", ", allowedExtensions));
        }

        if (magicNumbersMap != null && !magicNumbersMap.isEmpty()) {
            validateMagicNumber(file, magicNumbersMap, extension, fileType);
        }

        log.info("文件验证通过: {} (类型: {}, 大小: {} bytes)", originalFilename, fileType, file.getSize());
    }

    private static void validateMagicNumber(MultipartFile file, Map<String, List<byte[]>> magicNumbersMap,
                                            String extension, String fileType) {
        List<byte[]> expectedMagicNumbers = magicNumbersMap.get(extension);
        if (expectedMagicNumbers == null || expectedMagicNumbers.isEmpty()) {
            log.warn("未找到 {} 类型的魔数配置，跳过魔数校验", extension);
            return;
        }

        byte[] fileHeader = readFileHeader(file, 16);
        if (fileHeader == null || fileHeader.length == 0) {
            throw new FileUploadException("无法读取文件头信息");
        }

        boolean matched = false;
        for (byte[] expected : expectedMagicNumbers) {
            if (matchMagicNumber(fileHeader, expected)) {
                matched = true;
                break;
            }
        }

        if (!matched) {
            throw new FileUploadException("文件内容与实际类型不匹配，请上传正确的" + fileType + "文件");
        }
    }

    private static byte[] readFileHeader(MultipartFile file, int length) {
        try (InputStream inputStream = file.getInputStream()) {
            byte[] header = new byte[length];
            int bytesRead = inputStream.read(header, 0, length);
            if (bytesRead == -1) {
                return new byte[0];
            }
            return Arrays.copyOf(header, bytesRead);
        } catch (IOException e) {
            log.error("读取文件头失败: {}", e.getMessage());
            throw new FileUploadException("读取文件失败", e);
        }
    }

    private static boolean matchMagicNumber(byte[] fileHeader, byte[] expectedMagicNumber) {
        if (fileHeader.length < expectedMagicNumber.length) {
            return false;
        }
        for (int i = 0; i < expectedMagicNumber.length; i++) {
            if (fileHeader[i] != expectedMagicNumber[i]) {
                return false;
            }
        }
        return true;
    }
}
