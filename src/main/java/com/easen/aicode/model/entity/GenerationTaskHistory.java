package com.easen.aicode.model.entity;

import com.mybatisflex.annotation.Column;
import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.mybatisflex.core.keygen.KeyGenerators;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 生成任务历史实体。
 *
 * @author <a>easen</a>
 */
@Data
@Table("generation_task_history")
public class GenerationTaskHistory implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id(keyType = KeyType.Generator, value = KeyGenerators.snowFlakeId)
    private Long id;

    @Column("appId")
    private Long appId;

    @Column("userId")
    private Long userId;

    @Column("taskType")
    private String taskType;

    @Column("status")
    private String status;

    @Column("startTime")
    private LocalDateTime startTime;

    @Column("finishTime")
    private LocalDateTime finishTime;

    @Column("durationSeconds")
    private Long durationSeconds;

    @Column("partialContentLength")
    private Integer partialContentLength;

    @Column("errorMessage")
    private String errorMessage;

    @Column("createTime")
    private LocalDateTime createTime;

    @Column("updateTime")
    private LocalDateTime updateTime;

    @Column(value = "isDelete", isLogicDelete = true)
    private Integer isDelete;
}
