package com.easen.aicode.service;

import com.easen.aicode.model.entity.GenerationTaskHistory;
import com.easen.aicode.model.dto.GenerationTaskHistoryQueryRequest;
import com.easen.aicode.model.vo.GenerationTaskHistoryVO;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;

import java.util.List;

/**
 * 生成任务历史服务。
 *
 * @author <a>easen</a>
 */
public interface GenerationTaskHistoryService extends IService<GenerationTaskHistory> {

    String STATUS_RUNNING = "running";

    String STATUS_SUCCESS = "success";

    String STATUS_FAILED = "failed";

    String STATUS_CANCELED = "canceled";

    void recordStart(Long appId, String taskType, Long userId);

    void recordSuccess(Long appId, Integer partialContentLength);

    void recordFailed(Long appId, Integer partialContentLength, String errorMessage);

    void recordCanceled(Long appId, Integer partialContentLength);

    List<GenerationTaskHistory> listRecent(int limit);

    QueryWrapper getQueryWrapper(GenerationTaskHistoryQueryRequest queryRequest);

    GenerationTaskHistoryVO getGenerationTaskHistoryVO(GenerationTaskHistory history);

    Page<GenerationTaskHistoryVO> listGenerationTaskHistoryVOByPage(GenerationTaskHistoryQueryRequest queryRequest);
}
