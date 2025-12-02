package com.ruoyi.web.controller.dps;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.web.domain.dps.TaskOverviewResponse;
import com.ruoyi.web.domain.dps.TaskTrendResponse;
import com.ruoyi.web.service.dps.TaskStatisticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 数据统计相关接口。
 */
@RestController
@Anonymous
@RequestMapping("/statistics")
public class DataStatisticsController extends BaseController {

    private static final Logger logger = LoggerFactory.getLogger(DataStatisticsController.class);

    @Autowired
    private TaskStatisticsService taskStatisticsService;

    /**
     * 任务统计概览（仅统计当月任务）
     */
    @GetMapping("/tasks/overview")
    public AjaxResult taskOverview() {
        try {
            TaskOverviewResponse response = taskStatisticsService.currentMonthTaskOverview();
            return AjaxResult.success(response);
        } catch (Exception e) {
            logger.error("加载任务统计概览失败", e);
            return AjaxResult.error("加载任务统计概览失败: " + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
    }

    /**
     * 任务变化趋势（按月份统计指定年份的任务数量，使用 jobid 中的年月信息解析）
     *
     * @param year 年份，例如 2025；为空则使用当前年份
     */
    @GetMapping("/tasks/trend")
    public AjaxResult taskTrend(@RequestParam(required = false) Integer year) {
        try {
            TaskTrendResponse response = taskStatisticsService.taskMonthlyTrend(year);
            return AjaxResult.success(response);
        } catch (Exception e) {
            logger.error("加载任务变化趋势失败", e);
            return AjaxResult.error("加载任务变化趋势失败: " + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
    }
}

