package com.ruoyi.ard.dataretrieval.service.impl;

import com.ruoyi.ard.dataretrieval.service.StatisticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据统计服务实现类
 * 
 * @author project
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {
    
    private static final Logger logger = LoggerFactory.getLogger(StatisticsServiceImpl.class);
    
    /**
     * VS 数据源（包含任务相关表，如 gf03_archive_cat / jobinfo）
     */
    @Autowired
    @Qualifier("vsJdbcTemplate")
    private JdbcTemplate vsJdbcTemplate;

    /**
     * 业务库数据源（包含 rs_tif_file 等数据统计相关表）
     */
    @Autowired
    @Qualifier("bizJdbcTemplate")
    private JdbcTemplate bizJdbcTemplate;
    
    /**
     * 动态获取 ruoyi.public 下所有 *_archive_cat 表名，用于对多星数据做统一统计。
     * 这里使用 pg_catalog.pg_tables，而不是 information_schema，避免 information_schema 权限不足的问题。
     */
    private List<String> getArchiveCatTables() {
        try {
            String sql = "SELECT tablename " +
                    "FROM pg_catalog.pg_tables " +
                    "WHERE schemaname = 'public' " +
                    "AND tablename LIKE '%_archive_cat'";
            return vsJdbcTemplate.queryForList(sql, String.class);
        } catch (Exception e) {
            logger.error("查询 *_archive_cat 表列表失败", e);
            return Collections.emptyList();
        }
    }

    /**
     * 获取包含指定列的 *_archive_cat 表名列表（例如只统计带 filesize 字段的表）。
     * 这里基于 pg_class / pg_namespace / pg_attribute，避免访问 information_schema。
     */
    private List<String> getArchiveCatTablesWithColumn(String columnName) {
        try {
            String sql = "SELECT DISTINCT c.relname AS table_name " +
                    "FROM pg_catalog.pg_class c " +
                    "JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace " +
                    "JOIN pg_catalog.pg_attribute a ON a.attrelid = c.oid " +
                    "WHERE n.nspname = 'public' " +
                    "AND c.relkind = 'r' " +
                    "AND c.relname LIKE '%_archive_cat' " +
                    "AND a.attname = ?";
            return vsJdbcTemplate.queryForList(sql, String.class, columnName);
        } catch (Exception e) {
            logger.error("查询包含列 {} 的 *_archive_cat 表列表失败", columnName, e);
            return Collections.emptyList();
        }
    }
    
    @Override
    public Map<String, Object> getTaskOverview() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 任务统计全部基于 jobinfo 表：
            // - jobid 形如 vrsYYYYMMDDhhmmss
            // - status: FI=已完成, ER=失败, 其它/NULL=进行中

            String yearStr;
            String monthStr;

            // 1. 先从 jobinfo 中找出“最近一个有任务数据的年月”
            String latestYmSql =
                    "SELECT SUBSTRING(jobid FROM 4 FOR 4) AS y, " +
                            "SUBSTRING(jobid FROM 8 FOR 2) AS m " +
                    "FROM public.jobinfo " +
                    "WHERE jobid IS NOT NULL " +
                      "AND LENGTH(jobid) >= 10 " +
                      "AND SUBSTRING(jobid FROM 1 FOR 3) ILIKE 'vrs' " +
                    "GROUP BY y, m " +
                    "ORDER BY y DESC, m DESC " +
                    "LIMIT 1";

            List<Map<String, Object>> ymRows = vsJdbcTemplate.queryForList(latestYmSql);
            if (!ymRows.isEmpty()) {
                Map<String, Object> ym = ymRows.get(0);
                yearStr = String.valueOf(ym.get("y"));
                monthStr = String.valueOf(ym.get("m"));
            } else {
                LocalDate today = LocalDate.now();
                yearStr = String.valueOf(today.getYear());
                monthStr = String.format("%02d", today.getMonthValue());
            }

            // 2. 统计该年月下的任务概览
            String statsSql =
                    "SELECT " +
                        "COUNT(*) AS total, " +
                        "COALESCE(SUM(CASE WHEN LOWER(TRIM(status)) = 'fi' THEN 1 ELSE 0 END), 0) AS completed, " +
                        "COALESCE(SUM(CASE WHEN LOWER(TRIM(status)) = 'er' THEN 1 ELSE 0 END), 0) AS failed, " +
                        "COALESCE(SUM(CASE WHEN status IS NULL OR LOWER(TRIM(status)) NOT IN ('fi','er') THEN 1 ELSE 0 END), 0) AS in_progress " +
                    "FROM public.jobinfo " +
                    "WHERE jobid IS NOT NULL " +
                      "AND LENGTH(jobid) >= 10 " +
                      "AND SUBSTRING(jobid FROM 1 FOR 3) ILIKE 'vrs' " +
                      "AND SUBSTRING(jobid FROM 4 FOR 4) = '" + yearStr + "' " +
                      "AND SUBSTRING(jobid FROM 8 FOR 2) = '" + monthStr + "'";

            Map<String, Object> stats = vsJdbcTemplate.queryForMap(statsSql);

            result.put("total", ((Number) stats.getOrDefault("total", 0)).intValue());
            result.put("completed", ((Number) stats.getOrDefault("completed", 0)).intValue());
            result.put("inProgress", ((Number) stats.getOrDefault("in_progress", 0)).intValue());
            result.put("failed", ((Number) stats.getOrDefault("failed", 0)).intValue());

            logger.info("任务统计概览查询成功（基于 jobinfo）: 年月={}-{}, 结果={}", yearStr, monthStr, result);

        } catch (Exception e) {
            logger.error("查询任务统计概览失败（基于 jobinfo）", e);
            // 返回默认值
            result.put("total", 0);
            result.put("completed", 0);
            result.put("inProgress", 0);
            result.put("failed", 0);
        }

        return result;
    }
    
    @Override
    public Map<String, Object> getDataOverview() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 基于 ruoyi.public 下所有 *_archive_cat 表统计数据量概览（VS 数据源）
            // 业务含义重定义为：
            //  - totalFiles      : 任务 / 文件总数（按 taskid 统计）
            //  - satelliteCount  : 卫星类型数（filename 前 3 个字符相同视为同一类，如 "GF3"）
            //  - sensorCount     : 传感器类型数（filename 中第 8 段，如 "..._20251105_L1A_VH_..." 中的 "L1A"）
            //  - dataSize        : 文件总大小（来自 filesize 字段，单位：GB，保留两位小数）
            List<String> tables = getArchiveCatTables();
            // 只有部分表有 filesize 字段，这里单独统计
            List<String> sizeTables = getArchiveCatTablesWithColumn("filesize");

            Map<String, Object> overview;
            if (!tables.isEmpty()) {
                StringBuilder overviewSql = new StringBuilder();
                overviewSql.append("SELECT ")
                        .append("COUNT(taskid) AS total_files, ")
                        .append("COUNT(DISTINCT satellite) AS satellite_count, ")
                        .append("COUNT(DISTINCT sensor) AS sensor_count, ")
                        .append("COALESCE(SUM(filesize), 0) AS total_size_bytes ")
                        .append("FROM (");

                boolean first = true;
                for (String table : tables) {
                    if (!first) {
                        overviewSql.append(" UNION ALL ");
                    }
                    overviewSql.append("SELECT ")
                            .append("taskid, ")
                            .append("SUBSTRING(filename FROM 1 FOR 3) AS satellite, ")
                            .append("SPLIT_PART(filename, '_', 8) AS sensor, ");
                    // 部分表没有 filesize 字段，此时按 0 处理，避免 SQL 报错
                    if (sizeTables.contains(table)) {
                        overviewSql.append("COALESCE(filesize, 0) AS filesize ");
                    } else {
                        overviewSql.append("0::bigint AS filesize ");
                    }
                    overviewSql.append("FROM public.").append(table).append(" ")
                            .append("WHERE taskid IS NOT NULL");
                    first = false;
                }
                overviewSql.append(") t");

                overview = vsJdbcTemplate.queryForMap(overviewSql.toString());
            } else {
                overview = new HashMap<>();
                overview.put("total_files", 0);
                overview.put("satellite_count", 0);
                overview.put("sensor_count", 0);
                overview.put("total_size_bytes", 0L);
            }

            int totalFiles = ((Number) overview.getOrDefault("total_files", 0)).intValue();
            int satelliteCount = ((Number) overview.getOrDefault("satellite_count", 0)).intValue();
            int sensorCount = ((Number) overview.getOrDefault("sensor_count", 0)).intValue();
            Number totalSizeBytesNum = (Number) overview.getOrDefault("total_size_bytes", 0L);
            double totalSizeBytes = totalSizeBytesNum.doubleValue();

            // 转换为 GB，保留两位小数
            double totalSizeGb = totalSizeBytes / (1024 * 1024 * 1024.0);
            totalSizeGb = Math.round(totalSizeGb * 100.0) / 100.0;

            result.put("totalFiles", totalFiles);
            result.put("satelliteCount", satelliteCount);
            result.put("sensorCount", sensorCount);
            result.put("dataSize", totalSizeGb);

            // 兼容前端旧字段（即使不再使用，也返回空集合避免前端访问报错）
            result.put("satellites", Collections.emptyList());
            result.put("levels", Collections.emptyList());
            
            logger.info("数据量统计概览查询成功: {}", result);
            
        } catch (Exception e) {
            logger.error("查询数据量统计概览失败", e);
            // 返回默认值
            result.put("totalFiles", 0);
            result.put("satelliteCount", 0);
            result.put("sensorCount", 0);
            result.put("dataSize", 0.0);
            result.put("satellites", new ArrayList<>());
            result.put("levels", new ArrayList<>());
        }
        
        return result;
    }
    
    @Override
    public Map<String, Object> getSensorTypes() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 基于 ruoyi.public 下所有 *_archive_cat 表的 filename 动态统计“传感器类型”
            // 规则：
            //   - 以 filename 第 8 段（例如 ..._20251105_L1A_VH_... 中的 L1A）作为传感器/产品级别标识
            List<String> tables = getArchiveCatTables();
            List<Map<String, Object>> sensorStats = new ArrayList<>();

            if (!tables.isEmpty()) {
                StringBuilder sql = new StringBuilder();
                sql.append("SELECT sensor, COUNT(*) AS count FROM (");
                boolean first = true;
                for (String table : tables) {
                    if (!first) {
                        sql.append(" UNION ALL ");
                    }
                    sql.append("SELECT SPLIT_PART(filename, '_', 8) AS sensor ")
                            .append("FROM public.").append(table).append(" ")
                            .append("WHERE filename IS NOT NULL ");
                    first = false;
                }
                sql.append(") t WHERE sensor IS NOT NULL AND sensor <> '' ")
                        .append("GROUP BY sensor ")
                        .append("ORDER BY COUNT(*) DESC");

                sensorStats = vsJdbcTemplate.queryForList(sql.toString());
            }
            
            // 先统计总量，用于计算百分比
            int totalCount = 0;
            for (Map<String, Object> stat : sensorStats) {
                if (stat.get("count") != null) {
                    totalCount += ((Number) stat.get("count")).intValue();
                }
            }

            // 按传感器类型分类，并统计每个大类的总量
            Map<String, List<Map<String, Object>>> categorizedItems = new HashMap<>();
            categorizedItems.put("visible", new ArrayList<>());        // 可见光 / 光学类
            categorizedItems.put("hyperspectral", new ArrayList<>());  // 高光谱
            categorizedItems.put("radar", new ArrayList<>());          // 雷达
            categorizedItems.put("other", new ArrayList<>());          // 其他 / 未分类

            Map<String, Integer> categoryTotals = new HashMap<>();
            categoryTotals.put("visible", 0);
            categoryTotals.put("hyperspectral", 0);
            categoryTotals.put("radar", 0);
            categoryTotals.put("other", 0);
            
            for (Map<String, Object> stat : sensorStats) {
                String sensorId = (String) stat.get("sensor");
                Integer count = ((Number) stat.get("count")).intValue();
                
                // 根据传感器标识分类（这里简化处理，实际应该根据字典表或配置）
                if (sensorId != null) {
                    String lowerSensor = sensorId.toLowerCase();
                    String categoryKey;
                    if (lowerSensor.contains("oli") || lowerSensor.contains("msi") || lowerSensor.contains("wfv")
                            || lowerSensor.startsWith("l1") || lowerSensor.startsWith("l2")) {
                        categoryKey = "visible";
                    } else if (lowerSensor.contains("hyperspectral") || lowerSensor.contains("gf5")) {
                        categoryKey = "hyperspectral";
                    } else if (lowerSensor.contains("sar") || lowerSensor.contains("radar")) {
                        categoryKey = "radar";
                    } else {
                        categoryKey = "other";
                    }

                    Map<String, Object> item = new HashMap<>();
                    item.put("sensor", sensorId);
                    item.put("count", count);
                    categorizedItems.get(categoryKey).add(item);
                    categoryTotals.put(categoryKey, categoryTotals.get(categoryKey) + count);
                }
            }

            // 计算每个大类的占比，并为前端准备结构：
            // {
            //   visible: { percent: 35.2, items: [{sensor:'L1A', count:100, percent:60.5}, ...] },
            //   ...
            // }
            for (Map.Entry<String, List<Map<String, Object>>> entry : categorizedItems.entrySet()) {
                String key = entry.getKey();
                List<Map<String, Object>> items = entry.getValue();
                int catTotal = categoryTotals.get(key);

                double catPercent = 0.0;
                if (totalCount > 0 && catTotal > 0) {
                    catPercent = (catTotal * 100.0) / totalCount;
                    catPercent = Math.round(catPercent * 10.0) / 10.0; // 保留1位小数
                }

                // 为每个具体传感器计算在本类中的占比（可选，用于前端展示）
                for (Map<String, Object> item : items) {
                    int c = ((Number) item.get("count")).intValue();
                    double p = 0.0;
                    if (catTotal > 0) {
                        p = (c * 100.0) / catTotal;
                        p = Math.round(p * 10.0) / 10.0;
                    }
                    item.put("percent", p);
                }

                Map<String, Object> cat = new HashMap<>();
                cat.put("percent", catPercent);
                cat.put("items", items);

                result.put(key, cat);
            }
            
            logger.info("传感器类型统计查询成功: {}", result);
            
        } catch (Exception e) {
            logger.error("查询传感器类型统计失败", e);
            result.put("visible", new ArrayList<>());
            result.put("hyperspectral", new ArrayList<>());
            result.put("radar", new ArrayList<>());
            result.put("other", new ArrayList<>());
        }
        
        return result;
    }
    
    @Override
    public Map<String, Object> getDataTrend(String dataType, String interval, Integer year, Integer startYear, Integer endYear) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<String> labels = new ArrayList<>();
            List<Double> data = new ArrayList<>();
            
            if ("monthly".equals(interval) && year != null) {
                // 按月统计：基于所有 *_archive_cat.taskid 中的年月信息，统计数据量变化趋势（单位：文件数）
                labels = Arrays.asList("1月", "2月", "3月", "4月", "5月", "6月",
                                      "7月", "8月", "9月", "10月", "11月", "12月");

                List<String> tables = getArchiveCatTables();
                Map<Integer, Integer> monthlyData = new HashMap<>();

                if (!tables.isEmpty()) {
                    StringBuilder sql = new StringBuilder();
                    sql.append("SELECT month, SUM(cnt) AS count FROM (");
                    boolean first = true;
                    for (String table : tables) {
                        if (!first) {
                            sql.append(" UNION ALL ");
                        }
                        sql.append("SELECT CAST(SUBSTRING(taskid FROM 8 FOR 2) AS INT) AS month, COUNT(*) AS cnt ")
                                .append("FROM public.").append(table).append(" ")
                                .append("WHERE taskid IS NOT NULL ")
                                .append("AND LENGTH(taskid) >= 10 ")
                                .append("AND SUBSTRING(taskid FROM 4 FOR 4) = '").append(year).append("' ")
                                .append("GROUP BY CAST(SUBSTRING(taskid FROM 8 FOR 2) AS INT)");
                        first = false;
                    }
                    sql.append(") t GROUP BY month ORDER BY month");

                    List<Map<String, Object>> rows = vsJdbcTemplate.queryForList(sql.toString());
                    for (Map<String, Object> row : rows) {
                        Integer m = ((Number) row.get("month")).intValue();
                        Integer count = ((Number) row.get("count")).intValue();
                        monthlyData.put(m, count);
                    }
                }
                
                // 填充12个月的数据，单位：文件数
                for (int i = 1; i <= 12; i++) {
                    Integer count = monthlyData.getOrDefault(i, 0);
                    data.add(count.doubleValue());
                }
                
            } else if ("yearly".equals(interval) && startYear != null && endYear != null) {
                // 按年统计：基于所有 *_archive_cat.taskid 中的年份，统计每年的文件数量变化趋势
                List<String> tables = getArchiveCatTables();
                for (int y = startYear; y <= endYear; y++) {
                    labels.add(y + "年");
                    
                    Integer count = 0;
                    if (!tables.isEmpty()) {
                        StringBuilder sql = new StringBuilder();
                        sql.append("SELECT SUM(cnt) AS count FROM (");
                        boolean first = true;
                        for (String table : tables) {
                            if (!first) {
                                sql.append(" UNION ALL ");
                            }
                            sql.append("SELECT COUNT(*) AS cnt ")
                                    .append("FROM public.").append(table).append(" ")
                                    .append("WHERE taskid IS NOT NULL ")
                                    .append("AND LENGTH(taskid) >= 10 ")
                                    .append("AND SUBSTRING(taskid FROM 4 FOR 4) = '").append(y).append("'");
                            first = false;
                        }
                        sql.append(") t");

                        try {
                            Map<String, Object> row = vsJdbcTemplate.queryForMap(sql.toString());
                            if (row.get("count") != null) {
                                count = ((Number) row.get("count")).intValue();
                            }
                        } catch (Exception e) {
                            count = 0;
                        }
                    }

                    data.add(count.doubleValue());
                }
            }
            
            result.put("labels", labels);
            result.put("data", data);
            
            logger.info("数据变化趋势查询成功: dataType={}, interval={}, result={}", dataType, interval, result);
            
        } catch (Exception e) {
            logger.error("查询数据变化趋势失败", e);
            result.put("labels", new ArrayList<>());
            result.put("data", new ArrayList<>());
        }
        
        return result;
    }
    
    @Override
    public Map<String, Object> getTaskTrend(String interval, Integer year, Integer startYear, Integer endYear) {
        Map<String, Object> result = new HashMap<>();

        try {
            List<String> labels = new ArrayList<>();
            Map<String, List<Integer>> datasets = new HashMap<>();
            datasets.put("total", new ArrayList<Integer>());
            datasets.put("completed", new ArrayList<Integer>());
            datasets.put("inProgress", new ArrayList<Integer>());
            datasets.put("failed", new ArrayList<Integer>());

            if ("monthly".equals(interval)) {
                // 如果没有传 year，则从 jobinfo 中自动取最新年份
                String yearStr;
                if (year != null) {
                    yearStr = String.valueOf(year);
                } else {
                    String latestYearSql =
                            "SELECT SUBSTRING(jobid FROM 4 FOR 4) AS y " +
                            "FROM public.jobinfo " +
                            "WHERE jobid IS NOT NULL " +
                              "AND LENGTH(jobid) >= 10 " +
                              "AND SUBSTRING(jobid FROM 1 FOR 3) ILIKE 'vrs' " +
                            "GROUP BY y " +
                            "ORDER BY y DESC " +
                            "LIMIT 1";
                    List<Map<String, Object>> yearRows = vsJdbcTemplate.queryForList(latestYearSql);
                    if (!yearRows.isEmpty()) {
                        yearStr = String.valueOf(yearRows.get(0).get("y"));
                    } else {
                        yearStr = String.valueOf(LocalDate.now().getYear());
                    }
                }

                labels = Arrays.asList("1月", "2月", "3月", "4月", "5月", "6月",
                        "7月", "8月", "9月", "10月", "11月", "12月");

                for (int month = 1; month <= 12; month++) {
                    String monthStr = String.format("%02d", month);

                    String sql =
                            "SELECT " +
                                "COUNT(*) AS total, " +
                                "COALESCE(SUM(CASE WHEN LOWER(TRIM(status)) = 'fi' THEN 1 ELSE 0 END), 0) AS completed, " +
                                "COALESCE(SUM(CASE WHEN LOWER(TRIM(status)) = 'er' THEN 1 ELSE 0 END), 0) AS failed, " +
                                "COALESCE(SUM(CASE WHEN status IS NULL OR LOWER(TRIM(status)) NOT IN ('fi','er') THEN 1 ELSE 0 END), 0) AS in_progress " +
                            "FROM public.jobinfo " +
                            "WHERE jobid IS NOT NULL " +
                              "AND LENGTH(jobid) >= 10 " +
                              "AND SUBSTRING(jobid FROM 1 FOR 3) ILIKE 'vrs' " +
                              "AND SUBSTRING(jobid FROM 4 FOR 4) = '" + yearStr + "' " +
                              "AND SUBSTRING(jobid FROM 8 FOR 2) = '" + monthStr + "'";

                    Map<String, Object> stats = vsJdbcTemplate.queryForMap(sql);

                    datasets.get("total").add(((Number) stats.getOrDefault("total", 0)).intValue());
                    datasets.get("completed").add(((Number) stats.getOrDefault("completed", 0)).intValue());
                    datasets.get("inProgress").add(((Number) stats.getOrDefault("in_progress", 0)).intValue());
                    datasets.get("failed").add(((Number) stats.getOrDefault("failed", 0)).intValue());
                }

            } else if ("yearly".equals(interval) && startYear != null && endYear != null) {
                for (int y = startYear; y <= endYear; y++) {
                    labels.add(y + "年");

                    String yearStr = String.valueOf(y);
                    String sql =
                            "SELECT " +
                                "COUNT(*) AS total, " +
                                "COALESCE(SUM(CASE WHEN LOWER(TRIM(status)) = 'fi' THEN 1 ELSE 0 END), 0) AS completed, " +
                                "COALESCE(SUM(CASE WHEN LOWER(TRIM(status)) = 'er' THEN 1 ELSE 0 END), 0) AS failed, " +
                                "COALESCE(SUM(CASE WHEN status IS NULL OR LOWER(TRIM(status)) NOT IN ('fi','er') THEN 1 ELSE 0 END), 0) AS in_progress " +
                            "FROM public.jobinfo " +
                            "WHERE jobid IS NOT NULL " +
                              "AND LENGTH(jobid) >= 10 " +
                              "AND SUBSTRING(jobid FROM 1 FOR 3) ILIKE 'vrs' " +
                              "AND SUBSTRING(jobid FROM 4 FOR 4) = '" + yearStr + "'";

                    Map<String, Object> stats = vsJdbcTemplate.queryForMap(sql);

                    datasets.get("total").add(((Number) stats.getOrDefault("total", 0)).intValue());
                    datasets.get("completed").add(((Number) stats.getOrDefault("completed", 0)).intValue());
                    datasets.get("inProgress").add(((Number) stats.getOrDefault("in_progress", 0)).intValue());
                    datasets.get("failed").add(((Number) stats.getOrDefault("failed", 0)).intValue());
                }
            }

            result.put("labels", labels);
            result.put("datasets", datasets);

            logger.info("任务变化趋势查询成功（基于 jobinfo）: interval={}, result={}", interval, result);

        } catch (Exception e) {
            logger.error("查询任务变化趋势失败（基于 jobinfo）", e);
            result.put("labels", new ArrayList<String>());
            result.put("datasets", new HashMap<String, List<Integer>>());
        }

        return result;
    }
    
    /**
     * 根据数据类型获取数据量倍数
     */
    private double getDataVolumeMultiplier(String dataType) {
        switch (dataType) {
            case "raw":
                return 2.0;  // 原始数据：每个文件2GB
            case "decompressed":
                return 1.5;  // 解压缩数据：每个文件1.5GB
            case "strip":
                return 1.0;  // 条带数据：每个文件1GB
            case "l1":
                return 0.72;  // L1数据：每个文件0.72GB
            case "l2":
                return 0.40;  // L2数据：每个文件0.40GB
            default:
                return 2.0;
        }
    }
}

