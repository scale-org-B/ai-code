package com.easen.aicode.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.easen.aicode.common.BaseResponse;
import com.easen.aicode.common.ResultUtils;
import com.easen.aicode.constant.UserConstant;
import com.easen.aicode.model.dto.GenerationTaskHistoryQueryRequest;
import com.easen.aicode.model.vo.GenerationTaskHistoryVO;
import com.easen.aicode.model.vo.OpsDashboardVO;
import com.easen.aicode.service.GenerationTaskHistoryService;
import com.easen.aicode.service.OpsDashboardService;
import com.mybatisflex.core.paginate.Page;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运营驾驶舱控制器。
 *
 * @author <a>easen</a>
 */
@RestController
@RequestMapping("/ops/dashboard")
public class OpsDashboardController {

    @Resource
    private OpsDashboardService opsDashboardService;

    @Resource
    private GenerationTaskHistoryService generationTaskHistoryService;

    /**
     * 获取平台运营概览。
     *
     * @return 运营概览
     */
    @GetMapping("/summary")
    @SaCheckRole(UserConstant.ADMIN_ROLE)
    public BaseResponse<OpsDashboardVO> getSummary() {
        return ResultUtils.success(opsDashboardService.getSummary());
    }

    /**
     * Page generation task history.
     *
     * @param queryRequest query request
     * @return generation task history page
     */
    @PostMapping("/history/page")
    @SaCheckRole(UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<GenerationTaskHistoryVO>> listGenerationTaskHistoryByPage(
            @RequestBody GenerationTaskHistoryQueryRequest queryRequest) {
        return ResultUtils.success(generationTaskHistoryService.listGenerationTaskHistoryVOByPage(queryRequest));
    }
}
