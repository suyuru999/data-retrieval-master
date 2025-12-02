package com.ruoyi.web.service.impl.dps;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.web.domain.dps.DataSearchRequest;
import com.ruoyi.web.domain.dps.DataSearchResponse;
import com.ruoyi.web.mapper.dps.DataSearchMapper;
import com.ruoyi.web.service.dps.DataSearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DataSearchServiceImpl implements DataSearchService {

    private static final Logger logger = LoggerFactory.getLogger(DataSearchServiceImpl.class);

    @Autowired
    private DataSearchMapper dataSearchMapper;

    @Autowired
    @Qualifier("bizJdbcTemplate")
    private JdbcTemplate jdbcTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();
    /** 归档表缓存 key: sat|level 或 ALL */
    private final Map<String, CacheEntry<List<String>>> tableCache = new ConcurrentHashMap<>();
    /** 列存在性缓存 key: table|column */
    private final Map<String, CacheEntry<Boolean>> columnCache = new ConcurrentHashMap<>();
    private static final long CACHE_TTL_MILLIS = Duration.ofMinutes(5).toMillis();

    @Override
    public DataSearchResponse search(DataSearchRequest request) {
        Map<String, Object> searchParams = request.getRawParams();
        int currentPage = parseInt(searchParams.get("currentPage"), 1);
        int pageSize = parseInt(searchParams.get("pageSize"), 10);
        currentPage = Math.max(currentPage, 1);
        pageSize = Math.min(Math.max(pageSize, 1), 100);
        int offset = (currentPage - 1) * pageSize;

        logger.info("数据检索请求: currentPage={}, pageSize={}, offset={}", currentPage, pageSize, offset);
        logger.debug("检索参数: {}", searchParams);

        // 兼容 GeoJSON Feature 属性结构
        String satellite = null;
        String payload = null;
        String level = null;
        String startDate = null;
        String endDate = null;
        String jobId = null;
        String geoJsonBoundary = null;

        Object typeObj = searchParams.get("type");
        if ("Feature".equals(typeObj)) {
            Object propertiesObj = searchParams.get("properties");
            if (propertiesObj instanceof Map) {
                Map<String, Object> properties = (Map<String, Object>) propertiesObj;
                satellite = stringVal(properties.get("satellite"));
                payload = stringVal(properties.get("payload"));
                level = stringVal(properties.get("level"));
                startDate = stringVal(properties.get("beginTime"));
                endDate = stringVal(properties.get("endTime"));
                jobId = stringVal(properties.get("jobId"));
            }
            geoJsonBoundary = extractGeoJsonFromGeometry(searchParams.get("queryBoundary"));
            if (!StringUtils.hasText(geoJsonBoundary)) {
                geoJsonBoundary = extractGeoJsonFromGeometry(searchParams.get("geometry"));
            }
        } else {
            satellite = stringVal(searchParams.get("satellite"));
            payload = stringVal(searchParams.get("payload"));
            level = stringVal(searchParams.get("level"));
            startDate = stringVal(searchParams.get("startDate"));
            endDate = stringVal(searchParams.get("endDate"));
            jobId = stringVal(searchParams.get("jobId"));
            geoJsonBoundary = extractGeoJsonFromGeometry(searchParams.get("queryBoundary"));
            if (!StringUtils.hasText(geoJsonBoundary)) {
                geoJsonBoundary = extractGeoJsonFromGeometry(searchParams.get("drawArea"));
            }
        }

        boolean useJobIdOnly = StringUtils.hasText(jobId);
        List<String> tableNames;
        if (useJobIdOnly) {
            tableNames = safeList(dataSearchMapper.selectAllArchiveTables());
        } else if (!StringUtils.hasText(satellite) && !StringUtils.hasText(level)) {
            // 都不提供，查询所有表
            tableNames = safeList(dataSearchMapper.selectAllArchiveTables());
        } else if (StringUtils.hasText(satellite) && StringUtils.hasText(level)) {
            // 都提供，按两者筛选
            tableNames = safeList(dataSearchMapper.selectArchiveTables(satellite, level));
            if (CollectionUtils.isEmpty(tableNames)) {
                tableNames = safeList(dataSearchMapper.selectAllArchiveTables());
            }
        } else if (StringUtils.hasText(satellite)) {
            // 只提供satellite，按satellite筛选
            tableNames = safeList(dataSearchMapper.selectArchiveTables(satellite, null));
        } else {
            // 只提供level，按level筛选
            tableNames = safeList(dataSearchMapper.selectArchiveTables(null, level));
        }

        // 计算边界框用于无 boundary 列时的过滤
        double[] bbox = calculateBoundingBox(geoJsonBoundary);
        boolean useBbox = bbox != null && bbox.length == 4;
        Double minLon = useBbox ? bbox[0] : null;
        Double minLat = useBbox ? bbox[1] : null;
        Double maxLon = useBbox ? bbox[2] : null;
        Double maxLat = useBbox ? bbox[3] : null;

        List<Map<String, Object>> pageResults = new ArrayList<>();
        int total = 0;
        int remainingSkip = offset;
        int remainingNeed = pageSize;

        for (String tableName : tableNames) {
            if (dataSearchMapper.existsTable(tableName) == 0) {
                continue;
            }
            boolean hasBoundaryColumn = columnExistsCached(tableName, "boundary");
            boolean hasImageBeginTimeColumn = columnExistsCached(tableName, "imagebegintime");
            boolean hasCoordinateColumns = columnExistsCached(tableName, "scenecenterlat");

            // 检测imagebegintime字段类型，只对timestamp类型应用时间过滤
            boolean isTimestampColumn = false;
            if (hasImageBeginTimeColumn) {
                String columnType = getColumnType(tableName, "imagebegintime");
                isTimestampColumn = "timestamp without time zone".equalsIgnoreCase(columnType)
                        || "timestamp with time zone".equalsIgnoreCase(columnType)
                        || "timestamp".equalsIgnoreCase(columnType);
                if (!isTimestampColumn) {
                    logger.debug("表 {} 的 imagebegintime 字段类型为 {}, 跳过时间范围过滤", tableName, columnType);
                }
            }

            logger.debug("查询表: {}, hasBoundary={}, hasImageBeginTime={}, isTimestamp={}, hasCoordinate={}",
                    tableName, hasBoundaryColumn, hasImageBeginTimeColumn, isTimestampColumn, hasCoordinateColumns);

            // 始终执行COUNT查询以获取准确的总数（用于分页）
            Integer matchCount = dataSearchMapper.countByFilters(tableName, jobId, startDate, endDate,
                    geoJsonBoundary, hasBoundaryColumn, isTimestampColumn, hasCoordinateColumns, minLat, maxLat, minLon, maxLon, useBbox);
            logger.debug("表 {} 匹配记录数: {}", tableName, matchCount);

            if (matchCount == null || matchCount == 0) {
                continue;
            }

            total += matchCount;

            // 如果已收集足够的记录，仅继续计算总数，不进行数据查询
            if (remainingNeed <= 0) {
                continue;
            }

            // 跨表跳过逻辑
            if (remainingSkip >= matchCount) {
                remainingSkip -= matchCount;
                continue;
            }

            int tableOffset = remainingSkip;
            int tableLimit = remainingNeed;
            logger.debug("查询表 {}: limit={}, offset={}", tableName, tableLimit, tableOffset);
            List<Map<String, Object>> tableData = dataSearchMapper.selectPagedData(tableName, jobId, startDate, endDate,
                    geoJsonBoundary, hasBoundaryColumn, isTimestampColumn, hasCoordinateColumns, minLat, maxLat, minLon, maxLon, useBbox, tableLimit, tableOffset);

            for (Map<String, Object> row : tableData) {
                pageResults.add(formatResultRow(tableName, row, payload));
            }

            remainingSkip = 0;
            remainingNeed = Math.max(0, pageSize - pageResults.size());
        }

        DataSearchResponse response = new DataSearchResponse();
        response.setRecords(pageResults);
        response.setStatistics(calculateStatistics(pageResults, total));
        response.setTotal(total);
        response.setCurrentPage(currentPage);
        response.setPageSize(pageSize);

        logger.info("检索完成: 返回{}条记录, 总数={}, 当前页={}/{}", pageResults.size(), total, currentPage, (int) Math.ceil((double) total / pageSize));
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveLog(Map<String, Object> logData) {
        try {
            String paramsJson = objectMapper.writeValueAsString(logData.get("searchParams"));
            Integer resultCount = logData.get("resultCount") != null
                    ? ((Number) logData.get("resultCount")).intValue()
                    : 0;
            String timestamp = stringVal(logData.get("timestamp"));
            dataSearchMapper.insertSearchLog(paramsJson, resultCount, timestamp);
        } catch (Exception e) {
            logger.warn("保存日志失败（忽略）: {}", e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getDatabaseInfo() {
        Map<String, Object> result = new HashMap<>();
        List<String> tableNames = safeList(dataSearchMapper.selectAllArchiveTables());
        List<Map<String, Object>> tableInfos = new ArrayList<>();
        int existing = 0;
        int totalRecords = 0;
        for (String tableName : tableNames) {
            Map<String, Object> info = new HashMap<>();
            info.put("tableName", tableName);
            boolean exists = dataSearchMapper.existsTable(tableName) > 0;
            info.put("exists", exists);
            if (exists) {
                existing++;
                Integer count = dataSearchMapper.countTable(tableName);
                count = count == null ? 0 : count;
                totalRecords += count;
                info.put("recordCount", count);
            }
            tableInfos.add(info);
        }
        result.put("totalTables", tableNames.size());
        result.put("existingTables", existing);
        result.put("totalRecords", totalRecords);
        result.put("tables", tableInfos);
        return result;
    }

    @Override
    public Map<String, Object> getDetail(String jobId) {
        List<Map<String, Object>> rows = dataSearchMapper.selectJobInfoDetail(jobId);
        if (CollectionUtils.isEmpty(rows)) {
            return Collections.emptyMap();
        }
        Map<String, Object> row = rows.get(0);
        Map<String, Object> detail = new HashMap<>();
        detail.put("jobid", row.get("jobid"));
        detail.put("taskid", row.get("taskid"));
        detail.put("satellite", extractSatellite(row.get("jobdescription")));
        detail.put("payload", extractPayload(row.get("jobdescription")));
        detail.put("level", extractLevel(row.get("jobdescription")));
        detail.put("processtype", row.get("processtype"));
        detail.put("status", row.get("status"));
        detail.put("submitdate", formatDateTime(row.get("submitdate")));
        detail.put("finishdate", formatDateTime(row.get("finishdate")));
        detail.put("filesize", calculateFileSize(row.get("jobdescription")));
        detail.put("orbits", calculateOrbits(row.get("jobdescription")));
        return detail;
    }

    // ================= 工具方法 =================
    private int parseInt(Object val, int defaultVal) {
        try {
            return Integer.parseInt(String.valueOf(val));
        } catch (Exception e) {
            return defaultVal;
        }
    }

    private boolean parseBool(Object val) {
        if (val == null) return false;
        String v = val.toString().trim().toLowerCase();
        return "true".equals(v) || "1".equals(v) || "yes".equals(v);
    }

    private String stringVal(Object val) {
        if (val == null) {
            return null;
        }
        String result = val.toString().trim();
        return result.isEmpty() ? null : result;
    }

    private List<String> safeList(List<String> list) {
        return list == null ? Collections.emptyList() : list;
    }

    private List<String> getCachedTables(String satellite, String level) {
        String key = (satellite == null ? "" : satellite) + "|" + (level == null ? "" : level);
        CacheEntry<List<String>> entry = tableCache.get(key);
        if (entry != null && !entry.isExpired()) {
            return entry.value;
        }
        List<String> tables;
        if (!StringUtils.hasText(satellite) && !StringUtils.hasText(level)) {
            // 都不提供，查询所有表
            tables = safeList(dataSearchMapper.selectAllArchiveTables());
        } else {
            // 有任一条件，按条件筛选
            tables = safeList(dataSearchMapper.selectArchiveTables(satellite, level));
            if (CollectionUtils.isEmpty(tables)) {
                tables = safeList(dataSearchMapper.selectAllArchiveTables());
            }
        }
        tableCache.put(key, new CacheEntry<>(tables, System.currentTimeMillis()));
        return tables;
    }

    private String getColumnType(String tableName, String columnName) {
        try {
            String sql = "SELECT data_type FROM information_schema.columns " +
                    "WHERE table_schema = 'public' AND table_name = ? AND column_name = ?";
            List<String> result = jdbcTemplate.query(sql,
                    (ps) -> {
                        ps.setString(1, tableName);
                        ps.setString(2, columnName);
                    },
                    (rs, rowNum) -> rs.getString("data_type")
            );
            return result.isEmpty() ? null : result.get(0);
        } catch (Exception e) {
            logger.warn("获取表 {} 列 {} 的类型失败: {}", tableName, columnName, e.getMessage());
            return null;
        }
    }

    private boolean columnExistsCached(String tableName, String column) {
        String key = tableName + "|" + column;
        CacheEntry<Boolean> entry = columnCache.get(key);
        if (entry != null && !entry.isExpired()) {
            return entry.value;
        }
        boolean exists = dataSearchMapper.existsColumn(tableName, column) > 0;
        columnCache.put(key, new CacheEntry<>(exists, System.currentTimeMillis()));
        return exists;
    }

    private double[] calculateBoundingBox(String geoJsonBoundary) {
        if (!StringUtils.hasText(geoJsonBoundary)) {
            return null;
        }
        try {
            double minLon = Double.MAX_VALUE, minLat = Double.MAX_VALUE;
            double maxLon = -Double.MAX_VALUE, maxLat = -Double.MAX_VALUE;
            java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("-?\\d+(\\.\\d+)?").matcher(geoJsonBoundary);
            List<Double> nums = new ArrayList<>();
            while (matcher.find()) {
                nums.add(Double.parseDouble(matcher.group()));
            }
            for (int i = 0; i + 1 < nums.size(); i += 2) {
                double x = nums.get(i);
                double y = nums.get(i + 1);
                minLon = Math.min(minLon, x);
                minLat = Math.min(minLat, y);
                maxLon = Math.max(maxLon, x);
                maxLat = Math.max(maxLat, y);
            }
            if (minLon == Double.MAX_VALUE) return null;
            return new double[]{minLon, minLat, maxLon, maxLat};
        } catch (Exception e) {
            logger.warn("计算边界框失败: {}", e.getMessage());
            return null;
        }
    }

    private String extractGeoJsonFromGeometry(Object geometryObj) {
        if (geometryObj == null) {
            return null;
        }
        try {
            if (geometryObj instanceof String) {
                return (String) geometryObj;
            }
            if (geometryObj instanceof Map) {
                return objectMapper.writeValueAsString(geometryObj);
            }
        } catch (Exception e) {
            logger.warn("提取 GeoJSON 失败: {}", e.getMessage());
        }
        return null;
    }

    private Map<String, Object> formatResultRow(String tableName, Map<String, Object> row, String payload) {
        Map<String, Object> item = new HashMap<>(row);

        // 卫星/级别/载荷
        String satelliteVal = stringVal(item.get("satellite"));
        if (!StringUtils.hasText(satelliteVal)) {
            satelliteVal = extractSatelliteFromFilename(stringVal(item.get("filename")));
        }
        if (!StringUtils.hasText(satelliteVal)) {
            satelliteVal = extractSatelliteFromTableName(tableName);
        }
        item.put("satellite", satelliteVal);

        String attr = stringVal(item.get("attribute"));
        if (!StringUtils.hasText(attr)) {
            attr = stringVal(item.get("level"));
        }
        if (!StringUtils.hasText(attr)) {
            attr = extractLevelFromTableName(tableName);
        }
        item.put("attribute", attr);
        if (StringUtils.hasText(payload)) {
            item.put("payload", payload);
        }

        // 文件名
        if (!item.containsKey("filename") || item.get("filename") == null) {
            item.put("filename", stringVal(item.get("jobid")));
        }

        // 时间范围
        String timeRange = formatDateTime(item.get("imagebegintime"));
        if (!StringUtils.hasText(timeRange)) {
            timeRange = formatDateTime(item.get("submitdate"));
        }
        item.put("timeRange", timeRange);

        // 文件大小
        Object fileSizeObj = item.get("fileSize");
        if (fileSizeObj == null) {
            fileSizeObj = item.get("filesize");
        }
        double fileSize = 0.0;
        if (fileSizeObj instanceof Number) {
            fileSize = ((Number) fileSizeObj).doubleValue();
        } else if (fileSizeObj != null) {
            try {
                fileSize = Double.parseDouble(fileSizeObj.toString());
            } catch (Exception ignored) { }
        } else {
            fileSize = calculateFileSize(item.get("jobdescription"));
        }
        item.put("fileSize", fileSize);

        // 轨道数
        Object orbitsObj = item.get("orbits");
        int orbits = 0;
        if (orbitsObj instanceof Number) {
            orbits = ((Number) orbitsObj).intValue();
        } else if (orbitsObj != null) {
            try { orbits = Integer.parseInt(orbitsObj.toString()); } catch (Exception ignored) {}
        } else {
            orbits = calculateOrbits(item.get("jobdescription"));
        }
        item.put("orbits", orbits);

        // boundary/geometry
        String boundary = stringVal(item.get("boundary_geo"));
        if (!StringUtils.hasText(boundary)) {
            boundary = stringVal(item.get("boundary"));
        }
        if (!StringUtils.hasText(boundary)) {
            boundary = buildBoundaryFromCorners(item);
        }
        item.put("boundary", boundary);

        return item;
    }

    private Map<String, Object> calculateStatistics(List<Map<String, Object>> data, int total) {
        Map<String, Integer> satelliteStats = new HashMap<>();
        Map<String, Integer> attributeStats = new HashMap<>();
        double totalFileSizeGB = 0.0;
        int totalOrbits = 0;
        String earliest = null;
        String latest = null;

        for (Map<String, Object> item : data) {
            String sat = stringVal(item.get("satellite"));
            satelliteStats.put(sat == null ? "Unknown" : sat, satelliteStats.getOrDefault(sat == null ? "Unknown" : sat, 0) + 1);

            String attr = stringVal(item.get("attribute"));
            attributeStats.put(attr == null ? "Unknown" : attr, attributeStats.getOrDefault(attr == null ? "Unknown" : attr, 0) + 1);

            Object fsObj = item.get("fileSize");
            double fsGb = 0.0;
            if (fsObj instanceof Number) {
                fsGb = ((Number) fsObj).doubleValue();
            } else if (fsObj != null) {
                try { fsGb = Double.parseDouble(fsObj.toString()); } catch (Exception ignored) {}
            }
            totalFileSizeGB += fsGb / 1024.0; // 默认 MB -> GB

            Object orbitsObj = item.get("orbits");
            if (orbitsObj instanceof Number) {
                totalOrbits += ((Number) orbitsObj).intValue();
            }

            String ts = stringVal(item.get("imagebegintime"));
            if (!StringUtils.hasText(ts)) {
                ts = stringVal(item.get("submitdate"));
            }
            if (StringUtils.hasText(ts)) {
                if (earliest == null || ts.compareTo(earliest) < 0) earliest = ts;
                if (latest == null || ts.compareTo(latest) > 0) latest = ts;
            }
        }

        String timeRange = "无数据";
        if (earliest != null && latest != null) {
            timeRange = earliest.substring(0, Math.min(10, earliest.length())) + " ~ "
                    + latest.substring(0, Math.min(10, latest.length()));
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCount", total);
        stats.put("totalFileSizeGB", Math.round(totalFileSizeGB * 100.0) / 100.0);
        stats.put("totalOrbits", totalOrbits);
        stats.put("timeRange", timeRange);
        stats.put("satelliteStats", satelliteStats);
        stats.put("attributeStats", attributeStats);
        return stats;
    }

    /** 简易缓存条目 */
    private static class CacheEntry<T> {
        private final T value;
        private final long timestamp;

        CacheEntry(T value, long timestamp) {
            this.value = value;
            this.timestamp = timestamp;
        }

        boolean isExpired() {
            return (System.currentTimeMillis() - timestamp) > CACHE_TTL_MILLIS;
        }
    }

    private String extractSatellite(Object jobDescription) {
        if (jobDescription == null) return "Unknown";
        String desc = jobDescription.toString().toUpperCase();
        if (desc.contains("GF01")) return "GF01";
        if (desc.contains("GF02")) return "GF02";
        if (desc.contains("GF03")) return "GF03";
        if (desc.contains("GF04")) return "GF04";
        if (desc.contains("GF05")) return "GF05";
        if (desc.contains("LANDSAT")) return "Landsat";
        if (desc.contains("SENTINEL")) return "Sentinel";
        if (desc.contains("VRS")) return "VRS";
        return "Unknown";
    }

    private String extractPayload(Object jobDescription) {
        if (jobDescription == null) return "Unknown";
        String desc = jobDescription.toString().toUpperCase();
        if (desc.contains("MSI")) return "MSI";
        if (desc.contains("OLI")) return "OLI";
        if (desc.contains("TIRS")) return "TIRS";
        if (desc.contains("SAR")) return "SAR";
        return "Unknown";
    }

    private String extractLevel(Object jobDescription) {
        if (jobDescription == null) return "Unknown";
        String desc = jobDescription.toString().toUpperCase();
        if (desc.contains("L0")) return "L0";
        if (desc.contains("L1A")) return "L1a";
        if (desc.contains("L1B")) return "L1b";
        if (desc.contains("L2A")) return "L2a";
        if (desc.contains("L2B")) return "L2b";
        if (desc.contains("L3")) return "L3";
        return "Unknown";
    }

    private String extractSatelliteFromTableName(String tableName) {
        if (!StringUtils.hasText(tableName)) {
            return "Unknown";
        }
        String table = tableName.toLowerCase();
        if (table.contains("gf01")) return "GF01";
        if (table.contains("gf02")) return "GF02";
        if (table.contains("gf03")) return "GF03";
        if (table.contains("gf04")) return "GF04";
        if (table.contains("gf05")) return "GF05";
        if (table.contains("gf06")) return "GF06";
        if (table.contains("gf07")) return "GF07";
        if (table.contains("landsat")) return "Landsat";
        if (table.contains("sentinel")) return "Sentinel";
        return "Unknown";
    }

    private String extractLevelFromTableName(String tableName) {
        if (!StringUtils.hasText(tableName)) {
            return "Unknown";
        }
        String table = tableName.toLowerCase();
        if (table.contains("_l2a") || table.contains("-l2a") || table.endsWith("l2a")) return "L2a";
        if (table.contains("_l2b") || table.contains("-l2b") || table.endsWith("l2b")) return "L2b";
        if (table.contains("_l1a") || table.contains("-l1a") || table.endsWith("l1a")) return "L1a";
        if (table.contains("_l1b") || table.contains("-l1b") || table.endsWith("l1b")) return "L1b";
        if (table.contains("_l3") || table.contains("-l3") || table.endsWith("l3")) return "L3";
        if (table.contains("_l4a") || table.contains("-l4a") || table.endsWith("l4a")) return "L4a";
        return "Unknown";
    }

    private String extractSatelliteFromFilename(String filename) {
        if (!StringUtils.hasText(filename)) {
            return null;
        }
        String name = filename.toUpperCase();
        if (name.contains("GF01")) return "GF01";
        if (name.contains("GF02")) return "GF02";
        if (name.contains("GF03")) return "GF03";
        if (name.contains("GF04")) return "GF04";
        if (name.contains("GF05")) return "GF05";
        if (name.contains("GF06")) return "GF06";
        if (name.contains("GF07")) return "GF07";
        if (name.contains("LANDSAT")) return "Landsat";
        if (name.contains("SENTINEL")) return "Sentinel";
        if (name.contains("VRS")) return "VRS";
        return null;
    }

    private String buildBoundaryFromCorners(Map<String, Object> row) {
        try {
            Object ulLat = row.get("upperleftlat");
            Object ulLon = row.get("upperleftlong");
            Object lrLat = row.get("lowerrightlat");
            Object lrLon = row.get("lowerrightlong");
            if (ulLat == null || ulLon == null || lrLat == null || lrLon == null) {
                return null;
            }
            double ulLatD = ((Number) ulLat).doubleValue();
            double ulLonD = ((Number) ulLon).doubleValue();
            double lrLatD = ((Number) lrLat).doubleValue();
            double lrLonD = ((Number) lrLon).doubleValue();
            double urLat = ulLatD;
            double urLon = lrLonD;
            double llLat = lrLatD;
            double llLon = ulLonD;
            Map<String, Object> geom = new HashMap<>();
            geom.put("type", "Polygon");
            List<List<Double>> ring = Arrays.asList(
                    Arrays.asList(ulLonD, ulLatD),
                    Arrays.asList(urLon, urLat),
                    Arrays.asList(lrLonD, lrLatD),
                    Arrays.asList(llLon, llLat),
                    Arrays.asList(ulLonD, ulLatD)
            );
            geom.put("coordinates", Collections.singletonList(ring));
            return objectMapper.writeValueAsString(geom);
        } catch (Exception e) {
            return null;
        }
    }

    private String formatDateTime(Object dateTime) {
        if (dateTime == null) return null;
        try {
            if (dateTime instanceof java.sql.Timestamp) {
                return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(dateTime);
            }
            if (dateTime instanceof java.util.Date) {
                return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(dateTime);
            }
            return dateTime.toString();
        } catch (Exception e) {
            return String.valueOf(dateTime);
        }
    }

    private double calculateFileSize(Object jobDescription) {
        if (jobDescription == null) return 0.0;
        String desc = jobDescription.toString().toLowerCase();
        if (desc.contains("large") || desc.contains("big")) return 1024.5;
        if (desc.contains("medium")) return 512.3;
        if (desc.contains("small")) return 128.7;
        return Math.abs(jobDescription.hashCode() % 1000) + 100.0;
    }

    private int calculateOrbits(Object jobDescription) {
        if (jobDescription == null) return 1;
        String desc = jobDescription.toString().toLowerCase();
        if (desc.contains("multi") || desc.contains("batch")) return 5;
        if (desc.contains("single")) return 1;
        return Math.abs(jobDescription.hashCode() % 10) + 1;
    }
}
