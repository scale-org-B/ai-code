package com.easen.aicode;

import com.easen.aicode.ai.GenerationTaskManager;
import com.easen.aicode.model.entity.GenerationTaskHistory;
import com.easen.aicode.model.enums.CodeGenTypeEnum;
import com.easen.aicode.model.vo.GenerationTaskHistoryVO;
import com.easen.aicode.model.vo.OpsDashboardVO;
import com.easen.aicode.service.AppService;
import com.easen.aicode.service.GenerationTaskHistoryService;
import com.easen.aicode.service.impl.OpsDashboardServiceImpl;
import com.mybatisflex.core.query.QueryWrapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 运营驾驶舱服务测试。
 */
@ExtendWith(MockitoExtension.class)
class OpsDashboardServiceTest {

    @Mock
    private AppService appService;

    @Mock
    private GenerationTaskManager generationTaskManager;

    @Mock
    private GenerationTaskHistoryService generationTaskHistoryService;

    @InjectMocks
    private OpsDashboardServiceImpl opsDashboardService;

    @Test
    void getSummaryShouldComposeDashboardMetrics() {
        when(appService.count()).thenReturn(12L);
        when(appService.count(any(QueryWrapper.class)))
                .thenReturn(8L)
                .thenReturn(5L)
                .thenReturn(3L)
                .thenReturn(6L)
                .thenReturn(4L)
                .thenReturn(2L);
        when(generationTaskManager.getActiveTaskCount()).thenReturn(2);
        GenerationTaskManager.GenerationTaskSnapshot taskSnapshot = new GenerationTaskManager.GenerationTaskSnapshot();
        taskSnapshot.setAppId(1001L);
        taskSnapshot.setTaskType("vue_project");
        taskSnapshot.setUserId(2001L);
        taskSnapshot.setStartTimeMillis(100000L);
        taskSnapshot.setRunningSeconds(360L);
        taskSnapshot.setPartialContentLength(128);
        taskSnapshot.setAttentionRequired(true);
        when(generationTaskManager.listActiveTaskSnapshots()).thenReturn(List.of(taskSnapshot));
        GenerationTaskHistory history = new GenerationTaskHistory();
        history.setId(3001L);
        history.setAppId(1001L);
        history.setUserId(2001L);
        history.setTaskType("vue_project");
        history.setStatus(GenerationTaskHistoryService.STATUS_SUCCESS);
        history.setStartTime(LocalDateTime.now().minusSeconds(10));
        history.setFinishTime(LocalDateTime.now());
        history.setDurationSeconds(10L);
        history.setPartialContentLength(256);
        when(generationTaskHistoryService.listRecent(8)).thenReturn(List.of(history));
        GenerationTaskHistoryVO historyVO = new GenerationTaskHistoryVO();
        historyVO.setId("3001");
        historyVO.setAppId("1001");
        historyVO.setUserId("2001");
        historyVO.setTaskType("vue_project");
        historyVO.setStatus(GenerationTaskHistoryService.STATUS_SUCCESS);
        historyVO.setStartTime(history.getStartTime());
        historyVO.setFinishTime(history.getFinishTime());
        historyVO.setDurationSeconds(10L);
        historyVO.setPartialContentLength(256);
        when(generationTaskHistoryService.getGenerationTaskHistoryVO(history)).thenReturn(historyVO);

        OpsDashboardVO summary = opsDashboardService.getSummary();

        assertEquals(12L, summary.getTotalAppCount());
        assertEquals(8L, summary.getDeployedAppCount());
        assertEquals(5L, summary.getPublicAppCount());
        assertEquals(3L, summary.getTeamAppCount());
        assertEquals(2, summary.getActiveGenerationTaskCount());
        assertEquals(67, summary.getDeployedRate());
        assertEquals(42, summary.getPublicRate());
        assertEquals(25, summary.getTeamRate());
        assertEquals(CodeGenTypeEnum.values().length, summary.getCodeGenTypeStats().size());
        assertEquals(CodeGenTypeEnum.HTML.getValue(), summary.getCodeGenTypeStats().get(0).getCode());
        assertEquals(6L, summary.getCodeGenTypeStats().get(0).getCount());
        assertEquals(3, summary.getHealthSignals().size());
        assertEquals("success", summary.getHealthSignals().get(0).getLevel());
        assertEquals("processing", summary.getHealthSignals().get(1).getLevel());
        assertEquals(1, summary.getActiveGenerationTasks().size());
        assertEquals("1001", summary.getActiveGenerationTasks().get(0).getAppId());
        assertEquals("vue_project", summary.getActiveGenerationTasks().get(0).getTaskType());
        assertEquals("2001", summary.getActiveGenerationTasks().get(0).getUserId());
        assertEquals(360L, summary.getActiveGenerationTasks().get(0).getRunningSeconds());
        assertEquals(128, summary.getActiveGenerationTasks().get(0).getPartialContentLength());
        assertEquals(true, summary.getActiveGenerationTasks().get(0).getAttentionRequired());
        assertEquals(1, summary.getRecentGenerationTaskHistories().size());
        assertEquals("3001", summary.getRecentGenerationTaskHistories().get(0).getId());
        assertEquals(GenerationTaskHistoryService.STATUS_SUCCESS, summary.getRecentGenerationTaskHistories().get(0).getStatus());
        assertEquals(10L, summary.getRecentGenerationTaskHistories().get(0).getDurationSeconds());
        assertEquals(256, summary.getRecentGenerationTaskHistories().get(0).getPartialContentLength());
        assertNotNull(summary.getJavaVersion());
        assertNotNull(summary.getOsName());
        assertNotNull(summary.getServerTime());
    }
}
