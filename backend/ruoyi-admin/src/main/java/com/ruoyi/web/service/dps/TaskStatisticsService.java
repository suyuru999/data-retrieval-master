package com.ruoyi.web.service.dps;

import com.ruoyi.web.domain.dps.TaskOverviewResponse;
import com.ruoyi.web.domain.dps.TaskTrendResponse;

/**
 * 数据统计相关服务。
 */
public interface TaskStatisticsService {

    /**
     * 查询当月任务统计概览（仅含 jobinfo 表的数据）。
     *
     * @return 当月任务概览
     */
    TaskOverviewResponse currentMonthTaskOverview();

    /**
     * 按月统计指定年份的任务变化趋势（仅统计当年1~12月）。
     * 若 year 为空，则使用当前年份。
     *
     * @param year 年份，例如 2025
     * @return 任务变化趋势
     */
    TaskTrendResponse taskMonthlyTrend(Integer year);
}

