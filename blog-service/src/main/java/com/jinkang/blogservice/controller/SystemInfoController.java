package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

@Api(tags = "系统信息")
@RestController
@Slf4j
@RequestMapping("/system/info")
public class SystemInfoController {

    private final DataSource dataSource;

    public SystemInfoController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Value("${spring.application.name:personal-blog}")
    private String appName;

    @ApiOperation(value = "获取系统信息")
    @GetMapping
    public JsonResult<Object> getSystemInfo() {
        Map<String, Object> info = new HashMap<>();

        // Java 信息
        info.put("javaVersion", System.getProperty("java.version"));
        info.put("javaVendor", System.getProperty("java.vendor"));
        info.put("jvmName", System.getProperty("java.vm.name"));

        // OS 信息
        info.put("osName", System.getProperty("os.name"));
        info.put("osArch", System.getProperty("os.arch"));
        info.put("osVersion", System.getProperty("os.version"));

        // JVM 运行时间
        RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
        long uptimeMs = runtimeMXBean.getUptime();
        long uptimeHours = uptimeMs / (1000 * 60 * 60);
        long uptimeMinutes = (uptimeMs % (1000 * 60 * 60)) / (1000 * 60);
        info.put("jvmUptime", uptimeHours + "小时" + uptimeMinutes + "分钟");
        info.put("jvmStartTime", runtimeMXBean.getStartTime());

        // 内存信息
        Runtime runtime = Runtime.getRuntime();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        long maxMemory = runtime.maxMemory();
        info.put("totalMemory", formatBytes(totalMemory));
        info.put("usedMemory", formatBytes(usedMemory));
        info.put("maxMemory", formatBytes(maxMemory));
        info.put("freeMemory", formatBytes(freeMemory));
        info.put("memoryUsagePercent", Math.round((double) usedMemory / maxMemory * 100));

        // 磁盘信息
        File root = new File("/");
        info.put("diskTotal", formatBytes(root.getTotalSpace()));
        info.put("diskUsed", formatBytes(root.getTotalSpace() - root.getFreeSpace()));
        info.put("diskFree", formatBytes(root.getFreeSpace()));
        info.put("diskUsagePercent", Math.round((double) (root.getTotalSpace() - root.getFreeSpace()) / root.getTotalSpace() * 100));

        // Spring Boot 信息
        info.put("springBootVersion", SpringBootVersion.getVersion());
        info.put("appName", appName);

        // 数据库版本
        info.put("databaseVersion", getDatabaseVersion());

        // CPU 核数
        info.put("availableProcessors", runtime.availableProcessors());

        return JsonResult.success(info);
    }

    private String getDatabaseVersion() {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT VERSION()")) {
            if (rs.next()) {
                return rs.getString(1);
            }
        } catch (Exception e) {
            log.warn("获取数据库版本失败: {}", e.getMessage());
        }
        return "未知";
    }

    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024));
        return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
    }

    /**
     * 获取 Spring Boot 版本号
     */
    private static class SpringBootVersion {
        static String getVersion() {
            try {
                Class<?> clazz = Class.forName("org.springframework.boot.SpringBootVersion");
                java.lang.reflect.Method method = clazz.getMethod("getVersion");
                return (String) method.invoke(null);
            } catch (Exception e) {
                Package pkg = org.springframework.boot.SpringApplication.class.getPackage();
                return pkg != null && pkg.getImplementationVersion() != null
                        ? pkg.getImplementationVersion() : "未知";
            }
        }
    }
}
