package com.easen.aicode;

import com.easen.aicode.model.dto.GenerationTaskHistoryQueryRequest;
import com.easen.aicode.model.entity.GenerationTaskHistory;
import com.easen.aicode.model.vo.GenerationTaskHistoryVO;
import com.easen.aicode.service.GenerationTaskHistoryService;
import com.easen.aicode.service.impl.GenerationTaskHistoryServiceImpl;
import com.mybatisflex.core.query.QueryWrapper;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Generation task history service tests.
 */
class GenerationTaskHistoryServiceTest {

    private final GenerationTaskHistoryServiceImpl generationTaskHistoryService = new GenerationTaskHistoryServiceImpl();

    @Test
    void getQueryWrapperShouldApplyFiltersAndDefaultSort() {
        GenerationTaskHistoryQueryRequest queryRequest = new GenerationTaskHistoryQueryRequest();
        queryRequest.setAppId(1001L);
        queryRequest.setUserId(2001L);
        queryRequest.setTaskType("vue_project");
        queryRequest.setStatus(GenerationTaskHistoryService.STATUS_FAILED);
        queryRequest.setStartTimeFrom(LocalDateTime.of(2026, 5, 1, 0, 0));
        queryRequest.setStartTimeTo(LocalDateTime.of(2026, 5, 27, 23, 59));

        QueryWrapper queryWrapper = generationTaskHistoryService.getQueryWrapper(queryRequest);
        String sql = queryWrapper.toSQL();

        assertTrue(sql.contains("appId"));
        assertTrue(sql.contains("userId"));
        assertTrue(sql.contains("taskType"));
        assertTrue(sql.contains("status"));
        assertTrue(sql.contains("startTime"));
        assertTrue(sql.contains("ORDER BY startTime DESC"));
    }

    @Test
    void getGenerationTaskHistoryVOShouldConvertLongIdentityFieldsToString() {
        GenerationTaskHistory history = new GenerationTaskHistory();
        history.setId(311442507966320641L);
        history.setAppId(311442507966320642L);
        history.setUserId(311442507966320643L);
        history.setTaskType("vue_project");
        history.setStatus(GenerationTaskHistoryService.STATUS_SUCCESS);
        history.setDurationSeconds(42L);
        history.setPartialContentLength(512);

        GenerationTaskHistoryVO historyVO = generationTaskHistoryService.getGenerationTaskHistoryVO(history);

        assertEquals("311442507966320641", historyVO.getId());
        assertEquals("311442507966320642", historyVO.getAppId());
        assertEquals("311442507966320643", historyVO.getUserId());
        assertEquals("vue_project", historyVO.getTaskType());
        assertEquals(GenerationTaskHistoryService.STATUS_SUCCESS, historyVO.getStatus());
        assertEquals(42L, historyVO.getDurationSeconds());
        assertEquals(512, historyVO.getPartialContentLength());
    }
}
