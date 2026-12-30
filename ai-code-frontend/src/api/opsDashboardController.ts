// @ts-ignore
/* eslint-disable */
import request from '@/request'

/** 获取运营驾驶舱概览 GET /ops/dashboard/summary */
export async function getOpsDashboardSummary(options?: { [key: string]: any }) {
  return request<API.BaseResponseOpsDashboardVO>('/ops/dashboard/summary', {
    method: 'GET',
    ...(options || {}),
  })
}

/** 分页查询生成任务历史 POST /ops/dashboard/history/page */
export async function listGenerationTaskHistoryByPage(
  body: API.GenerationTaskHistoryQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePageGenerationTaskHistoryVO>('/ops/dashboard/history/page', {
    method: 'POST',
    data: body,
    ...(options || {}),
  })
}
