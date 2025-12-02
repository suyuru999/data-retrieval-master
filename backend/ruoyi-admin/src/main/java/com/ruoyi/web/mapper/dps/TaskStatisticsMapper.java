package com.ruoyi.web.mapper.dps;

import com.ruoyi.ard.dataretrieval.mapper.marker.VsDataSourceMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 任务统计相关查询（走 vs 数据源，读取 jobinfo 表）。
 */
@Mapper
public interface TaskStatisticsMapper extends VsDataSourceMapper {

    /**
     * 查询指定时间范围（含起、不含止）内的任务概览。
     *
     * @param startTime 开始时间（含）
     * @param endTime   结束时间（不含）
     * @return 包含 failed / finished / processing / total 的结果
     */
    Map<String, Object> selectCurrentMonthTaskOverview(@Param("startTime") LocalDateTime startTime,
                                                       @Param("endTime") LocalDateTime endTime);

    /**
     * 根据 jobid 字符串（vrsYYYYMMDD...）解析年份和月份，统计指定年份 1~12 月的任务数量。
     *
     * @param year 年份字符串，例如 "2025"
     * @return 每月的统计列表，字段 month / total
     */
    List<Map<String, Object>> selectTaskMonthlyTrend(@Param("year") String year);
}

