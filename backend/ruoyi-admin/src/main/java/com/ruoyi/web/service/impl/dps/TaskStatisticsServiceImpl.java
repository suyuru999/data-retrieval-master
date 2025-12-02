package com.ruoyi.web.service.impl.dps;

import com.ruoyi.web.domain.dps.TaskOverviewResponse;
import com.ruoyi.web.domain.dps.TaskTrendPoint;
import com.ruoyi.web.domain.dps.TaskTrendResponse;
import com.ruoyi.web.mapper.dps.TaskStatisticsMapper;
import com.ruoyi.web.service.dps.TaskStatisticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 任务统计服务实现。
 */
@Service
public class TaskStatisticsServiceImpl implements TaskStatisticsService {

    private static final Logger logger = LoggerFactory.getLogger(TaskStatisticsServiceImpl.class);
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private TaskStatisticsMapper taskStatisticsMapper;

    @Override
    public TaskOverviewResponse currentMonthTaskOverview() {
        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.withDayOfMonth(1);
        LocalDateTime start = firstDay.atStartOfDay();
        LocalDateTime end = firstDay.plusMonths(1).atStartOfDay();

        logger.debug("加载任务统计概览，范围：{} - {}", start, end);

        Map<String, Object> raw = taskStatisticsMapper.selectCurrentMonthTaskOverview(start, end);

        TaskOverviewResponse response = new TaskOverviewResponse();
        response.setMonthLabel(firstDay.format(MONTH_FORMATTER));
        response.setRangeStart(start.format(DATE_TIME_FORMATTER));
        response.setRangeEnd(end.format(DATE_TIME_FORMATTER));

        int failed = getIntValue(raw, "failed");
        int finished = getIntValue(raw, "finished");
        int processing = getIntValue(raw, "processing");
        int total = getIntValue(raw, "total");

        // 防御性计算，避免 processing 字段缺失时出现负数
        if (processing <= 0) {
            processing = Math.max(0, total - failed - finished);
        }

        response.setFailed(failed);
        response.setFinished(finished);
        response.setProcessing(processing);
        response.setTotal(total);

        return response;
    }

    @Override
    public TaskTrendResponse taskMonthlyTrend(Integer year) {
        LocalDate today = LocalDate.now();
        int targetYear = (year != null ? year : today.getYear());

        logger.debug("加载任务变化趋势，年份：{}", targetYear);

        List<Map<String, Object>> rows = taskStatisticsMapper.selectTaskMonthlyTrend(String.valueOf(targetYear));

        // 先构造 1~12 月为 0 的基础结构
        Map<Integer, Integer> monthTotalMap = new HashMap<>(16);
        for (int m = 1; m <= 12; m++) {
            monthTotalMap.put(m, 0);
        }

        if (rows != null) {
            for (Map<String, Object> row : rows) {
                int month = getIntValue(row, "month");
                int total = getIntValue(row, "total");
                if (month >= 1 && month <= 12) {
                    monthTotalMap.put(month, total);
                }
            }
        }

        List<TaskTrendPoint> points = new ArrayList<>(12);
        int yearlyTotal = 0;
        for (int m = 1; m <= 12; m++) {
            int v = monthTotalMap.getOrDefault(m, 0);
            yearlyTotal += v;
            points.add(new TaskTrendPoint(m, v));
        }

        TaskTrendResponse resp = new TaskTrendResponse();
        resp.setYear(targetYear);
        resp.setTotal(yearlyTotal);
        resp.setPoints(points);
        return resp;
    }

    private int getIntValue(Map<String, Object> raw, String key) {
        if (raw == null || !raw.containsKey(key)) {
            return 0;
        }
        Object value = raw.get(key);
        if (value == null) {
            return 0;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(Objects.toString(value, "0"));
        } catch (NumberFormatException ex) {
            logger.warn("无法解析任务统计字段 {} 的值: {}", key, value);
            return 0;
        }
    }
}

