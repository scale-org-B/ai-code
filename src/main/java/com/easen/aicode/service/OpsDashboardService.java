package com.easen.aicode.service;

import com.easen.aicode.model.vo.OpsDashboardVO;

/**
 * 运营驾驶舱服务。
 *
 * @author <a>easen</a>
 */
public interface OpsDashboardService {

    /**
     * 获取平台运营概览。
     *
     * @return 运营概览
     */
    OpsDashboardVO getSummary();
}
