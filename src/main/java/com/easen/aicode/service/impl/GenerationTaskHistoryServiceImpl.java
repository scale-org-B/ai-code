package com.easen.aicode.service.impl;

import cn.hutool.core.util.StrUtil;
import com.easen.aicode.mapper.GenerationTaskHistoryMapper;
import com.easen.aicode.model.dto.GenerationTaskHistoryQueryRequest;
import com.easen.aicode.model.entity.GenerationTaskHistory;
import com.easen.aicode.model.vo.GenerationTaskHistoryVO;
import com.easen.aicode.service.GenerationTaskHistoryService;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 生成任务历史服务实现。
 *
 * @author <a>easen</a>
 */
@Slf4j
@Service
public class GenerationTaskHistoryServiceImpl extends ServiceImpl<GenerationTaskHistoryMapper, GenerationTaskHistory>
        implements GenerationTaskHistoryService {

    private static final int MAX_ERROR_MESSAGE_LENGTH = 1024;

    private static final int MAX_PAGE_SIZE = 50;

    @Override
    public void recordStart(Long appId, String taskType, Long userId) {
        if (appId == null || appId <= 0 || userId == null || userId <= 0 || StrUtil.isBlank(taskType)) {
            log.warn("跳过生成任务开始记录，参数不完整: appId={}, taskType={}, userId={}", appId, taskType, userId);
            return;
        }
        GenerationTaskHistory history = new GenerationTaskHistory();
        history.setAppId(appId);
        history.setTaskType(taskType);
        history.setUserId(userId);
        history.setStatus(STATUS_RUNNING);
        history.setStartTime(LocalDateTime.now());
        history.setPartialContentLength(0);
        this.save(history);
    }

    @Override
    public void recordSuccess(Long appId, Integer partialContentLength) {
        finishLatestRunningTask(appId, STATUS_SUCCESS, partialContentLength, null);
    }

    @Override
    public void recordFailed(Long appId, Integer partialContentLength, String errorMessage) {
        finishLatestRunningTask(appId, STATUS_FAILED, partialContentLength, errorMessage);
    }

    @Override
    public void recordCanceled(Long appId, Integer partialContentLength) {
        finishLatestRunningTask(appId, STATUS_CANCELED, partialContentLength, null);
    }

    @Override
    public List<GenerationTaskHistory> listRecent(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 20));
        return this.list(QueryWrapper.create()
                .orderBy("startTime", false)
                .limit(safeLimit));
    }

    @Override
    public QueryWrapper getQueryWrapper(GenerationTaskHistoryQueryRequest queryRequest) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        if (queryRequest == null) {
            return queryWrapper.orderBy("startTime", false);
        }
        queryWrapper.eq("appId", queryRequest.getAppId())
                .eq("userId", queryRequest.getUserId())
                .eq("taskType", queryRequest.getTaskType())
                .eq("status", queryRequest.getStatus());
        if (queryRequest.getStartTimeFrom() != null) {
            queryWrapper.ge("startTime", queryRequest.getStartTimeFrom());
        }
        if (queryRequest.getStartTimeTo() != null) {
            queryWrapper.le("startTime", queryRequest.getStartTimeTo());
        }
        String sortField = queryRequest.getSortField();
        String sortOrder = queryRequest.getSortOrder();
        if (StrUtil.isNotBlank(sortField)) {
            queryWrapper.orderBy(sortField, "ascend".equals(sortOrder));
        } else {
            queryWrapper.orderBy("startTime", false);
        }
        return queryWrapper;
    }

    @Override
    public GenerationTaskHistoryVO getGenerationTaskHistoryVO(GenerationTaskHistory history) {
        if (history == null) {
            return null;
        }
        GenerationTaskHistoryVO historyVO = new GenerationTaskHistoryVO();
        historyVO.setId(String.valueOf(history.getId()));
        historyVO.setAppId(String.valueOf(history.getAppId()));
        historyVO.setUserId(String.valueOf(history.getUserId()));
        historyVO.setTaskType(history.getTaskType());
        historyVO.setStatus(history.getStatus());
        historyVO.setStartTime(history.getStartTime());
        historyVO.setFinishTime(history.getFinishTime());
        historyVO.setDurationSeconds(history.getDurationSeconds());
        historyVO.setPartialContentLength(history.getPartialContentLength());
        historyVO.setErrorMessage(history.getErrorMessage());
        return historyVO;
    }

    @Override
    public Page<GenerationTaskHistoryVO> listGenerationTaskHistoryVOByPage(GenerationTaskHistoryQueryRequest queryRequest) {
        if (queryRequest == null) {
            queryRequest = new GenerationTaskHistoryQueryRequest();
        }
        long pageNum = Math.max(queryRequest.getPageNum(), 1);
        long pageSize = Math.max(1, Math.min(queryRequest.getPageSize(), MAX_PAGE_SIZE));
        Page<GenerationTaskHistory> historyPage = this.page(Page.of(pageNum, pageSize), getQueryWrapper(queryRequest));
        Page<GenerationTaskHistoryVO> historyVOPage = new Page<>(pageNum, pageSize, historyPage.getTotalRow());
        historyVOPage.setRecords(historyPage.getRecords().stream()
                .map(this::getGenerationTaskHistoryVO)
                .toList());
        return historyVOPage;
    }

    private void finishLatestRunningTask(Long appId, String status, Integer partialContentLength, String errorMessage) {
        if (appId == null || appId <= 0) {
            log.warn("跳过生成任务结束记录，appId 无效: {}", appId);
            return;
        }
        GenerationTaskHistory latestRunningTask = this.getOne(QueryWrapper.create()
                .eq("appId", appId)
                .eq("status", STATUS_RUNNING)
                .orderBy("startTime", false)
                .limit(1));
        if (latestRunningTask == null) {
            log.warn("未找到运行中的生成任务历史: appId={}, status={}", appId, status);
            return;
        }
        LocalDateTime finishTime = LocalDateTime.now();
        GenerationTaskHistory updateEntity = new GenerationTaskHistory();
        updateEntity.setId(latestRunningTask.getId());
        updateEntity.setStatus(status);
        updateEntity.setFinishTime(finishTime);
        updateEntity.setDurationSeconds(calculateDurationSeconds(latestRunningTask.getStartTime(), finishTime));
        updateEntity.setPartialContentLength(partialContentLength == null ? 0 : partialContentLength);
        updateEntity.setErrorMessage(truncateErrorMessage(errorMessage));
        this.updateById(updateEntity);
    }

    private Long calculateDurationSeconds(LocalDateTime startTime, LocalDateTime finishTime) {
        if (startTime == null || finishTime == null) {
            return 0L;
        }
        return Math.max(Duration.between(startTime, finishTime).getSeconds(), 0L);
    }

    private String truncateErrorMessage(String errorMessage) {
        if (StrUtil.isBlank(errorMessage)) {
            return null;
        }
        return StrUtil.maxLength(errorMessage, MAX_ERROR_MESSAGE_LENGTH);
    }
}
