package com.easen.aicode.model.dto;

import com.easen.aicode.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Generation task history query request.
 *
 * @author <a>easen</a>
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class GenerationTaskHistoryQueryRequest extends PageRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long appId;

    private Long userId;

    private String taskType;

    private String status;

    private LocalDateTime startTimeFrom;

    private LocalDateTime startTimeTo;
}
