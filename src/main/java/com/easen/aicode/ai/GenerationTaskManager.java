package com.easen.aicode.ai;

import com.easen.aicode.service.ChatHistoryService;
import com.easen.aicode.service.GenerationTaskHistoryService;
import jakarta.annotation.Resource;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.Disposable;
import reactor.core.publisher.FluxSink;


import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 代码生成任务管理器
 * 用于管理正在进行的代码生成任务，支持取消操作
 */
@Slf4j
@Component
public class GenerationTaskManager {

    @Resource
    private ChatHistoryService chatHistoryService;

    @Resource
    private GenerationTaskHistoryService generationTaskHistoryService;

    /**
     * 存储正在进行的生成任务
     * key: appId, value: 任务信息
     */
    private final Map<Long, GenerationTask> activeTasks = new ConcurrentHashMap<>();

    /**
     * 注册新的生成任务
     *
     * @param appId 应用ID
     * @param taskType 任务类型
     * @param disposable 可取消的资源
     * @param sink 流式响应的sink
     * @param userId 用户ID
     * @param partialContent 部分生成内容的收集器
     */
    public void registerTask(Long appId, String taskType, Disposable disposable, FluxSink<String> sink, Long userId, StringBuilder partialContent) {
        GenerationTask task = new GenerationTask(appId, taskType, disposable, sink, userId, partialContent);
        activeTasks.put(appId, task);
        generationTaskHistoryService.recordStart(appId, taskType, userId);
        log.info("注册生成任务: appId={}, taskType={}, userId={}", appId, taskType, userId);
    }

    /**
     * 取消指定应用的生成任务
     *
     * @param appId 应用ID
     * @param userId 用户ID
     * @return 是否成功取消
     */
    public boolean cancelTask(Long appId, Long userId) {
        GenerationTask task = activeTasks.get(appId);
        if (task != null) {
            // 验证用户权限：只有正在生成的用户才能取消
            if (!task.userId.equals(userId)) {
                log.warn("用户无权限取消生成任务: appId={}, requestUserId={}, taskUserId={}", appId, userId, task.userId);
                return false;
            }
            // 从任务列表中移除
            activeTasks.remove(appId);
            try {
                // 取消流式响应
                if (task.sink != null) {
                    task.sink.complete();
                }
                // 取消可取消的资源
                if (task.disposable != null && !task.disposable.isDisposed()) {
                    task.disposable.dispose();
                }
                // 更新聊天记录状态为手动中断（状态值1）
                chatHistoryService.updateChatHistoryStatus(appId, userId, 1);
                generationTaskHistoryService.recordCanceled(appId, getPartialContentLength(task));
                
                log.info("成功取消生成任务: appId={}, taskType={}, userId={}", appId, task.taskType, userId);
                return true;
            } catch (Exception e) {
                log.error("取消生成任务时发生错误: appId={}, userId={}", appId, userId, e);
                return false;
            }
        }
        log.warn("未找到要取消的生成任务: appId={}, userId={}", appId, userId);
        return false;
    }

    /**
     * 完成任务并清理资源
     *
     * @param appId 应用ID
     */
    public void completeTask(Long appId) {
        completeTask(appId, true, null);
    }

    public void completeTask(Long appId, boolean success, String errorMessage) {
        GenerationTask task = activeTasks.remove(appId);
        if (task != null) {
            if (success) {
                generationTaskHistoryService.recordSuccess(appId, getPartialContentLength(task));
            } else {
                generationTaskHistoryService.recordFailed(appId, getPartialContentLength(task), errorMessage);
            }
            log.info("完成生成任务: appId={}, taskType={}, userId={}", appId, task.taskType, task.userId);
        }
    }

    /**
     * 检查是否有正在进行的任务
     *
     * @param appId 应用ID
     * @return 是否有正在进行的任务
     */
    public boolean hasActiveTask(Long appId) {
        return activeTasks.containsKey(appId);
    }

    /**
     * 获取正在进行的任务数量
     *
     * @return 任务数量
     */
    public int getActiveTaskCount() {
        return activeTasks.size();
    }

    /**
     * 获取正在进行的任务快照，仅用于运营监控展示。
     *
     * @return 任务快照列表
     */
    public List<GenerationTaskSnapshot> listActiveTaskSnapshots() {
        long now = System.currentTimeMillis();
        return activeTasks.values().stream()
                .map(task -> buildTaskSnapshot(task, now))
                .sorted(Comparator.comparing(GenerationTaskSnapshot::getStartTimeMillis))
                .toList();
    }

    /**
     * 获取任务的用户ID
     *
     * @param appId 应用ID
     * @return 用户ID，如果没有任务则返回null
     */
    public Long getTaskUserId(Long appId) {
        GenerationTask task = activeTasks.get(appId);
        return task != null ? task.userId : null;
    }

    private GenerationTaskSnapshot buildTaskSnapshot(GenerationTask task, long now) {
        GenerationTaskSnapshot snapshot = new GenerationTaskSnapshot();
        snapshot.setAppId(task.appId);
        snapshot.setTaskType(task.taskType);
        snapshot.setUserId(task.userId);
        snapshot.setStartTimeMillis(task.startTime);
        snapshot.setRunningSeconds(Math.max((now - task.startTime) / 1000, 0));
        snapshot.setPartialContentLength(getPartialContentLength(task));
        snapshot.setAttentionRequired(snapshot.getRunningSeconds() >= 300);
        return snapshot;
    }

    private Integer getPartialContentLength(GenerationTask task) {
        return task.partialContent == null ? 0 : task.partialContent.length();
    }

    @Data
    public static class GenerationTaskSnapshot {

        /**
         * 应用ID
         */
        private Long appId;

        /**
         * 任务类型
         */
        private String taskType;

        /**
         * 用户ID
         */
        private Long userId;

        /**
         * 开始时间戳
         */
        private Long startTimeMillis;

        /**
         * 已运行秒数
         */
        private Long runningSeconds;

        /**
         * 已收集的部分内容长度
         */
        private Integer partialContentLength;

        /**
         * 是否需要关注
         */
        private Boolean attentionRequired;
    }

    /**
     * 生成任务信息
     */
    private static class GenerationTask {
        private final Long appId;
        private final String taskType;
        private final Disposable disposable;
        private final FluxSink<String> sink;
        private final Long userId;
        private final StringBuilder partialContent;
        private final long startTime;

        public GenerationTask(Long appId, String taskType, Disposable disposable, FluxSink<String> sink, Long userId, StringBuilder partialContent) {
            this.appId = appId;
            this.taskType = taskType;
            this.disposable = disposable;
            this.sink = sink;
            this.userId = userId;
            this.partialContent = partialContent;
            this.startTime = System.currentTimeMillis();
        }
    }
}
