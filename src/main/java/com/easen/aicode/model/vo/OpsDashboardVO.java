package com.easen.aicode.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 运营驾驶舱视图。
 *
 * @author <a>easen</a>
 */
@Data
public class OpsDashboardVO implements Serializable {

    /**
     * 应用总数
     */
    private Long totalAppCount;

    /**
     * 已部署应用数
     */
    private Long deployedAppCount;

    /**
     * 公开应用数
     */
    private Long publicAppCount;

    /**
     * 团队应用数
     */
    private Long teamAppCount;

    /**
     * 当前活跃生成任务数
     */
    private Integer activeGenerationTaskCount;

    /**
     * 部署覆盖率
     */
    private Integer deployedRate;

    /**
     * 公开应用占比
     */
    private Integer publicRate;

    /**
     * 团队应用占比
     */
    private Integer teamRate;

    /**
     * 代码生成类型分布
     */
    private List<CodeGenTypeStat> codeGenTypeStats = new ArrayList<>();

    /**
     * 运营健康提示
     */
    private List<HealthSignal> healthSignals = new ArrayList<>();

    /**
     * 活跃生成任务列表
     */
    private List<ActiveGenerationTask> activeGenerationTasks = new ArrayList<>();

    /**
     * 最近生成任务历史
     */
    private List<GenerationTaskHistoryVO> recentGenerationTaskHistories = new ArrayList<>();

    /**
     * Java 运行版本
     */
    private String javaVersion;

    /**
     * 操作系统
     */
    private String osName;

    /**
     * 服务端时间
     */
    private LocalDateTime serverTime;

    private static final long serialVersionUID = 1L;

    @Data
    public static class CodeGenTypeStat implements Serializable {

        /**
         * 类型编码
         */
        private String code;

        /**
         * 类型名称
         */
        private String name;

        /**
         * 应用数量
         */
        private Long count;

        private static final long serialVersionUID = 1L;
    }

    @Data
    public static class HealthSignal implements Serializable {

        /**
         * 提示级别
         */
        private String level;

        /**
         * 指标名称
         */
        private String title;

        /**
         * 指标值
         */
        private String valueText;

        /**
         * 行动建议
         */
        private String description;

        private static final long serialVersionUID = 1L;
    }

    @Data
    public static class ActiveGenerationTask implements Serializable {

        /**
         * 应用ID
         */
        private String appId;

        /**
         * 任务类型
         */
        private String taskType;

        /**
         * 用户ID
         */
        private String userId;

        /**
         * 开始时间戳
         */
        private Long startTimeMillis;

        /**
         * 已运行秒数
         */
        private Long runningSeconds;

        /**
         * 已收集内容长度
         */
        private Integer partialContentLength;

        /**
         * 是否需要关注
         */
        private Boolean attentionRequired;

        private static final long serialVersionUID = 1L;
    }

}
