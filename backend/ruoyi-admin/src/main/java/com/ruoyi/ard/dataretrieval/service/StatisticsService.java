package com.ruoyi.ard.dataretrieval.service;

import java.util.Map;

/**
 * 数据统计服务接口
 * 
 * @author project
 */
public interface StatisticsService {
    
    /**
     * 获取任务统计概览
     * @return 任务统计信息
     */
    Map<String, Object> getTaskOverview();
    
    /**
     * 获取数据量统计概览
     * @return 数据量统计信息
     */
    Map<String, Object> getDataOverview();
    
    /**
     * 获取传感器类型分类统计
     * @return 传感器类型统计信息
     */
    Map<String, Object> getSensorTypes();
    
    /**
     * 获取数据变化趋势
     * @param dataType 数据类型
     * @param interval 时间间隔
     * @param year 年份
     * @param startYear 开始年份
     * @param endYear 结束年份
     * @return 趋势数据
     */
    Map<String, Object> getDataTrend(String dataType, String interval, Integer year, Integer startYear, Integer endYear);
    
    /**
     * 获取任务变化趋势
     * @param interval 时间间隔
     * @param year 年份
     * @param startYear 开始年份
     * @param endYear 结束年份
     * @return 趋势数据
     */
    Map<String, Object> getTaskTrend(String interval, Integer year, Integer startYear, Integer endYear);
}

