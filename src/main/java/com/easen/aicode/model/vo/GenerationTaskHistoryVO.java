package com.easen.aicode.model.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Generation task history view object.
 *
 * @author <a>easen</a>
 */
@Data
public class GenerationTaskHistoryVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String id;

    private String appId;

    private String userId;

    private String taskType;

    private String status;

    private LocalDateTime startTime;

    private LocalDateTime finishTime;

    private Long durationSeconds;

    private Integer partialContentLength;

    private String errorMessage;
}
