package com.jinkang.blogservice.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 任务执行日志实体
 */
@Data
@Entity
@Table(name = "task_execution_log")
public class TaskExecutionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "module", nullable = false, length = 50)
    private String module;

    @Column(name = "task_name", nullable = false, length = 100)
    private String taskName;

    @Column(name = "execute_time", nullable = false)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime executeTime;

    @Column(name = "duration_ms")
    private Long durationMs;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "result_summary", length = 500)
    private String resultSummary;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "create_time")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @PrePersist
    public void prePersist() {
        if (this.executeTime == null) {
            this.executeTime = LocalDateTime.now();
        }
        if (this.createTime == null) {
            this.createTime = LocalDateTime.now();
        }
    }
}
