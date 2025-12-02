package com.ruoyi.ard.dataretrieval.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.ard.dataretrieval.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 数据统计控制器
 * 提供任务统计、数据量统计、趋势分析等接口
 * 
 * @author project
 */
@RestController
@Anonymous
@RequestMapping("/ard/statistics")
public class StatisticsController extends BaseController {
    
    @Autowired
    private StatisticsService statisticsService;
    
    /**
     * 获取任务统计概览
     * 返回总任务数、已完成、进行中、失败等统计信息
     */
    @GetMapping("/task-overview")
    public AjaxResult getTaskOverview() {
        try {
            Map<String, Object> overview = statisticsService.getTaskOverview();
            return AjaxResult.success(overview);
        } catch (Exception e) {
            logger.error("获取任务统计概览失败", e);
            return AjaxResult.error("获取任务统计概览失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取数据量统计概览
     * 返回轨道数、原始数据量、解压缩数据量、条带数据量、L1数据量、L2数据量
     */
    @GetMapping("/data-overview")
    public AjaxResult getDataOverview() {
        try {
            Map<String, Object> overview = statisticsService.getDataOverview();
            return AjaxResult.success(overview);
        } catch (Exception e) {
            logger.error("获取数据量统计概览失败", e);
            return AjaxResult.error("获取数据量统计概览失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取传感器类型分类统计
     */
    @GetMapping("/sensor-types")
    public AjaxResult getSensorTypes() {
        try {
            Map<String, Object> sensorTypes = statisticsService.getSensorTypes();
            return AjaxResult.success(sensorTypes);
        } catch (Exception e) {
            logger.error("获取传感器类型统计失败", e);
            return AjaxResult.error("获取传感器类型统计失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取数据变化趋势
     * @param dataType 数据类型：raw(原始数据), decompressed(解压缩数据), strip(条带数据), l1(L1数据), l2(L2数据)
     * @param interval 时间间隔：monthly(按月), yearly(按年)
     * @param year 年份（按月时使用）
     * @param startYear 开始年份（按年时使用）
     * @param endYear 结束年份（按年时使用）
     */
    @GetMapping("/data-trend")
    public AjaxResult getDataTrend(
            @RequestParam(required = false, defaultValue = "raw") String dataType,
            @RequestParam(required = false, defaultValue = "monthly") String interval,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer startYear,
            @RequestParam(required = false) Integer endYear) {
        try {
            Map<String, Object> trend = statisticsService.getDataTrend(dataType, interval, year, startYear, endYear);
            return AjaxResult.success(trend);
        } catch (Exception e) {
            logger.error("获取数据变化趋势失败", e);
            return AjaxResult.error("获取数据变化趋势失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取任务变化趋势
     * @param interval 时间间隔：monthly(按月), yearly(按年)
     * @param year 年份（按月时使用）
     * @param startYear 开始年份（按年时使用）
     * @param endYear 结束年份（按年时使用）
     */
    @GetMapping("/task-trend")
    public AjaxResult getTaskTrend(
            @RequestParam(required = false, defaultValue = "monthly") String interval,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer startYear,
            @RequestParam(required = false) Integer endYear) {
        try {
            Map<String, Object> trend = statisticsService.getTaskTrend(interval, year, startYear, endYear);
            return AjaxResult.success(trend);
        } catch (Exception e) {
            logger.error("获取任务变化趋势失败", e);
            return AjaxResult.error("获取任务变化趋势失败: " + e.getMessage());
        }
    }
}

