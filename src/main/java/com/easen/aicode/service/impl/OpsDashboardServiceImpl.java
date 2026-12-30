package com.easen.aicode.service.impl;

import com.easen.aicode.ai.GenerationTaskManager;
import com.easen.aicode.model.enums.AppTypeEnum;
import com.easen.aicode.model.enums.CodeGenTypeEnum;
import com.easen.aicode.model.vo.GenerationTaskHistoryVO;
import com.easen.aicode.model.vo.OpsDashboardVO;
import com.easen.aicode.service.AppService;
import com.easen.aicode.service.GenerationTaskHistoryService;
import com.easen.aicode.service.OpsDashboardService;
import com.mybatisflex.core.query.QueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 运营驾驶舱服务实现。
 *
 * @author <a>easen</a>
 */
@Service
public class OpsDashboardServiceImpl implements OpsDashboardService {

    @Resource
    private AppService appService;

    @Resource
    private GenerationTaskManager generationTaskManager;

    @Resource
    private GenerationTaskHistoryService generationTaskHistoryService;

    @Override
    public OpsDashboardVO getSummary() {
        OpsDashboardVO dashboardVO = new OpsDashboardVO();
        Long totalAppCount = appService.count();
        Long deployedAppCount = countDeployedApps();
        Long publicAppCount = countPublicApps();
        Long teamAppCount = countTeamApps();
        Integer activeGenerationTaskCount = generationTaskManager.getActiveTaskCount();
        dashboardVO.setTotalAppCount(totalAppCount);
        dashboardVO.setDeployedAppCount(deployedAppCount);
        dashboardVO.setPublicAppCount(publicAppCount);
        dashboardVO.setTeamAppCount(teamAppCount);
        dashboardVO.setActiveGenerationTaskCount(activeGenerationTaskCount);
        dashboardVO.setDeployedRate(calculateRate(deployedAppCount, totalAppCount));
        dashboardVO.setPublicRate(calculateRate(publicAppCount, totalAppCount));
        dashboardVO.setTeamRate(calculateRate(teamAppCount, totalAppCount));
        dashboardVO.setCodeGenTypeStats(buildCodeGenTypeStats());
        dashboardVO.setActiveGenerationTasks(buildActiveGenerationTasks());
        dashboardVO.setRecentGenerationTaskHistories(buildRecentGenerationTaskHistories());
        dashboardVO.setHealthSignals(buildHealthSignals(dashboardVO));
        dashboardVO.setJavaVersion(System.getProperty("java.version"));
        dashboardVO.setOsName(System.getProperty("os.name"));
        dashboardVO.setServerTime(LocalDateTime.now());
        return dashboardVO;
    }

    private Long countDeployedApps() {
        return appService.count(QueryWrapper.create()
                .isNotNull("deployKey"));
    }

    private Long countPublicApps() {
        return appService.count(QueryWrapper.create()
                .eq("isPublic", AppTypeEnum.PUBLIC.getValue()));
    }

    private Long countTeamApps() {
        return appService.count(QueryWrapper.create()
                .eq("isTeam", 1));
    }

    private List<OpsDashboardVO.CodeGenTypeStat> buildCodeGenTypeStats() {
        List<OpsDashboardVO.CodeGenTypeStat> statList = new ArrayList<>();
        for (CodeGenTypeEnum codeGenTypeEnum : CodeGenTypeEnum.values()) {
            OpsDashboardVO.CodeGenTypeStat stat = new OpsDashboardVO.CodeGenTypeStat();
            stat.setCode(codeGenTypeEnum.getValue());
            stat.setName(codeGenTypeEnum.getText());
            stat.setCount(appService.count(QueryWrapper.create()
                    .eq("codeGenType", codeGenTypeEnum.getValue())));
            statList.add(stat);
        }
        return statList;
    }

    private Integer calculateRate(Long count, Long total) {
        if (count == null || total == null || total <= 0) {
            return 0;
        }
        return (int) Math.round(count * 100.0 / total);
    }

    private List<OpsDashboardVO.HealthSignal> buildHealthSignals(OpsDashboardVO dashboardVO) {
        List<OpsDashboardVO.HealthSignal> signalList = new ArrayList<>();
        Long totalAppCount = dashboardVO.getTotalAppCount();
        int activeTaskCount = dashboardVO.getActiveGenerationTaskCount() == null ? 0 : dashboardVO.getActiveGenerationTaskCount();

        if (totalAppCount == null || totalAppCount == 0) {
            signalList.add(buildHealthSignal("info", "应用冷启动", "0 个应用", "先引导用户创建首批应用，再观察生成和部署转化。"));
        } else if (dashboardVO.getDeployedRate() < 30) {
            signalList.add(buildHealthSignal("warning", "部署覆盖偏低", dashboardVO.getDeployedRate() + "%", "优先检查未部署应用，推动可访问作品沉淀。"));
        } else {
            signalList.add(buildHealthSignal("success", "部署覆盖稳定", dashboardVO.getDeployedRate() + "%", "部署链路已有基础规模，可以继续关注访问质量。"));
        }

        if (activeTaskCount > 0) {
            signalList.add(buildHealthSignal("processing", "生成任务进行中", activeTaskCount + " 个", "保持任务监控，必要时关注长时间未完成的生成。"));
        } else {
            signalList.add(buildHealthSignal("success", "生成队列空闲", "0 个任务", "当前没有内存中的活跃生成任务。"));
        }

        if (dashboardVO.getPublicRate() == 0 && totalAppCount != null && totalAppCount > 0) {
            signalList.add(buildHealthSignal("info", "公开内容待补充", "0%", "可以从优质应用中挑选公开案例，提升推荐页内容密度。"));
        } else {
            signalList.add(buildHealthSignal("success", "公开内容可见", dashboardVO.getPublicRate() + "%", "公开应用已经形成展示入口，后续可结合点赞数据优化推荐。"));
        }

        return signalList;
    }

    private List<OpsDashboardVO.ActiveGenerationTask> buildActiveGenerationTasks() {
        return generationTaskManager.listActiveTaskSnapshots().stream()
                .map(snapshot -> {
                    OpsDashboardVO.ActiveGenerationTask task = new OpsDashboardVO.ActiveGenerationTask();
                    task.setAppId(String.valueOf(snapshot.getAppId()));
                    task.setTaskType(snapshot.getTaskType());
                    task.setUserId(String.valueOf(snapshot.getUserId()));
                    task.setStartTimeMillis(snapshot.getStartTimeMillis());
                    task.setRunningSeconds(snapshot.getRunningSeconds());
                    task.setPartialContentLength(snapshot.getPartialContentLength());
                    task.setAttentionRequired(snapshot.getAttentionRequired());
                    return task;
                })
                .toList();
    }

    private List<GenerationTaskHistoryVO> buildRecentGenerationTaskHistories() {
        return generationTaskHistoryService.listRecent(8).stream()
                .map(generationTaskHistoryService::getGenerationTaskHistoryVO)
                .toList();
    }

    private OpsDashboardVO.HealthSignal buildHealthSignal(String level, String title, String valueText, String description) {
        OpsDashboardVO.HealthSignal signal = new OpsDashboardVO.HealthSignal();
        signal.setLevel(level);
        signal.setTitle(title);
        signal.setValueText(valueText);
        signal.setDescription(description);
        return signal;
    }
}
