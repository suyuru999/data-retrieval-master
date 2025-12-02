package com.ruoyi.web.service.impl.dps;

import com.ruoyi.web.domain.dps.DataTaskRequest;
import com.ruoyi.web.domain.dps.DataTaskResponse;
import com.ruoyi.web.mapper.dps.DataTaskMapper;
import com.ruoyi.web.service.dps.DataTaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 任务管理服务实现类
 */
@Service
public class DataTaskServiceImpl implements DataTaskService {

    private static final Logger logger = LoggerFactory.getLogger(DataTaskServiceImpl.class);

    @Autowired
    private DataTaskMapper dataTaskMapper;

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final Pattern STATUS_PATTERN = Pattern.compile("^R(\\d+)$");

    // 注意：映射表数据量小且很少变化，每次实时查询以保证数据一致性
    // 如果性能成为瓶颈，可以考虑使用 Spring Cache 或 Redis 配合数据库触发器

    @Override
    public DataTaskResponse traditional(DataTaskRequest request) {
        long startTime = System.currentTimeMillis();

        // 参数处理
        String jobIdStart = request.getJobIdStart();
        if (StringUtils.hasText(request.getStartDate()) && !StringUtils.hasText(jobIdStart)) {
            jobIdStart = dateToJobIdStart(request.getStartDate());
            logger.info("根据起始时间自动生成 jobIdStart: startDate={}, jobIdStart={}", request.getStartDate(), jobIdStart);
        }

        // 分页参数
        int pageSize = Math.min(Math.max(request.getPageSize() != null ? request.getPageSize() : 20, 1), 100);
        int pageNum = Math.max(request.getPageNum() != null ? request.getPageNum() : 1, 1);
        int offset = (pageNum - 1) * pageSize;

        // 查询数据
        List<Map<String, Object>> rows = dataTaskMapper.selectTraditionalTasks(
                request.getJobId(),
                request.getStatus(),
                request.getProcessType(),
                jobIdStart,
                request.getJobIdEnd(),
                pageSize,
                offset
        );

        long queryTime = System.currentTimeMillis() - startTime;
        logger.info("传统任务查询完成: 用时 {}ms, 查询到 {} 条记录", queryTime, rows.size());

        // 加载映射数据
        Map<String, String> typeNameMap = loadProcessTypeNameMap();
        Map<String, String> moduleNameMap = loadModuleNameMap();

        // 填充数据
        for (Map<String, Object> row : rows) {
            enrichTaskData(row, typeNameMap, moduleNameMap);
        }

        long totalTime = System.currentTimeMillis() - startTime;
        logger.info("传统任务处理完成: 总用时 {}ms", totalTime);

        // 执行COUNT查询，返回真实总数
        Integer total = dataTaskMapper.countTraditionalTasks(
                request.getJobId(),
                request.getStatus(),
                request.getProcessType(),
                jobIdStart,
                request.getJobIdEnd()
        );
        int totalCount = total != null ? total : 0;
        
        logger.debug("查询总数: {}", totalCount);
        return new DataTaskResponse(rows, totalCount, pageNum, pageSize);
    }

    @Override
    public DataTaskResponse hierarchical(DataTaskRequest request) {
        long startTime = System.currentTimeMillis();

        // 分页参数
        int pageNum = request.getPageNum() != null ? request.getPageNum() : 1;
        int pageSize = request.getPageSize() != null ? request.getPageSize() : 20;
        int offset = (pageNum - 1) * pageSize;

        // 使用DISTINCT ON查询分页的taskId列表
        List<Map<String, Object>> taskRows = dataTaskMapper.selectHierarchicalTasks(
                request.getTaskId(),
                request.getProcessType(),
                request.getStatus(),
                request.getJobIdStart(),
                request.getJobIdEnd(),
                pageSize,
                offset
        );

        // 转换为简单的任务列表
        List<Map<String, Object>> taskGroups = new ArrayList<>();
        for (Map<String, Object> row : taskRows) {
            Map<String, Object> taskGroup = new HashMap<>();
            taskGroup.put("taskId", row.get("taskid"));
            taskGroup.put("jobId", row.get("jobid"));
            taskGroups.add(taskGroup);
        }

        // 查询总数
        Integer totalCount = dataTaskMapper.countDistinctTasks(
                request.getTaskId(),
                request.getProcessType(),
                request.getStatus(),
                request.getJobIdStart(),
                request.getJobIdEnd()
        );

        long totalTime = System.currentTimeMillis() - startTime;
        logger.info("分级任务查询完成: 用时 {}ms, 查询到 {} 个taskId, 总数 {}", totalTime, taskGroups.size(), totalCount);

        return new DataTaskResponse(taskGroups, totalCount != null ? totalCount : 0, pageNum, pageSize);
    }

    @Override
    public Map<String, Object> hierarchicalProcesses(String taskId, String processType, String status) {
        long startTime = System.currentTimeMillis();

        // 查询所有工作流（带筛选条件）
        List<Map<String, Object>> workflows = dataTaskMapper.selectWorkflowsByTaskId(taskId, processType, status);

        if (workflows.isEmpty()) {
            Map<String, Object> empty = new HashMap<>();
            empty.put("taskId", taskId);
            empty.put("processTypeCount", 0);
            empty.put("workflowCount", 0);
            empty.put("timeRangeText", "-");
            empty.put("statusSummary", "");
            empty.put("processList", new ArrayList<>());
            return empty;
        }

        // 加载映射
        Map<String, String> processNameMap = loadProcessTypeNameMap();

        // 按processType分组
        LinkedHashMap<String, List<Map<String, Object>>> grouped = new LinkedHashMap<>();
        for (Map<String, Object> wf : workflows) {
            String pt = String.valueOf(wf.get("processtype"));
            if (!StringUtils.hasText(pt) || "null".equals(pt)) {
                pt = "UNKNOWN";
            }
            grouped.computeIfAbsent(pt, k -> new ArrayList<>()).add(wf);
        }

        // 构建processList
        List<Map<String, Object>> processList = new ArrayList<>();
        Map<String, Integer> totalStatusCounter = new LinkedHashMap<>();
        String overallStart = null;
        String overallEnd = null;

        for (Map.Entry<String, List<Map<String, Object>>> entry : grouped.entrySet()) {
            String processTypeKey = entry.getKey();
            List<Map<String, Object>> wfList = entry.getValue();
            String processTypeName = resolveProcessTypeName(processTypeKey, processNameMap);

            // 为每个workflow填充processTypeName
            for (Map<String, Object> wf : wfList) {
                wf.put("processTypeName", processTypeName);
            }

            // 统计状态
            Map<String, Integer> processCounter = buildStatusCounter(wfList);
            mergeStatusCounter(totalStatusCounter, processCounter);

            // 计算时间范围
            String processStart = extractStartTime(wfList);
            String processEnd = extractEndTime(wfList);
            overallStart = pickEarlierTime(overallStart, processStart);
            overallEnd = pickLaterTime(overallEnd, processEnd);

            // 构建processInfo
            Map<String, Object> processInfo = new HashMap<>();
            processInfo.put("processType", processTypeKey);
            processInfo.put("processTypeName", processTypeName);
            processInfo.put("workflowCount", wfList.size());
            processInfo.put("timeRangeText", buildTimeRangeText(processStart, processEnd));
            processInfo.put("statusSummary", buildStatusSummary(processCounter));
            processInfo.put("workflows", new ArrayList<>());
            processList.add(processInfo);
        }

        // 构建结果
        Map<String, Object> result = new HashMap<>();
        result.put("taskId", taskId);
        result.put("processTypeCount", processList.size());
        result.put("workflowCount", workflows.size());
        result.put("timeRangeText", buildTimeRangeText(overallStart, overallEnd));
        result.put("statusSummary", buildStatusSummary(totalStatusCounter));
        result.put("processList", processList);

        long totalTime = System.currentTimeMillis() - startTime;
        logger.info("分级任务 {} 处理类别加载完成, 用时 {}ms, 类别数 {}", taskId, totalTime, processList.size());

        return result;
    }

    @Override
    public Map<String, Object> hierarchicalProcessWorkflows(String taskId, String processType, int pageNum, int pageSize, String status) {
        // 分页参数
        int safePageSize = Math.min(Math.max(pageSize, 1), 100);
        int safePageNum = Math.max(pageNum, 1);
        int offset = (safePageNum - 1) * safePageSize;

        // 统计总数（支持筛选）
        Integer total = dataTaskMapper.countWorkflowsByTaskIdAndProcessTypeWithFilter(taskId, processType, status);
        if (total == null) {
            total = 0;
        }

        // 查询数据（支持筛选）
        List<Map<String, Object>> data = new ArrayList<>();
        Map<String, String> processNameMap = loadProcessTypeNameMap();
        Map<String, String> moduleNameMap = loadModuleNameMap();

        if (total > 0) {
            data = dataTaskMapper.selectWorkflowsByTaskIdAndProcessTypeWithFilter(taskId, processType, status, safePageSize, offset);
            for (Map<String, Object> row : data) {
                enrichTaskData(row, processNameMap, moduleNameMap);
            }
        }

        // 构建结果
        Map<String, Object> result = new HashMap<>();
        result.put("taskId", taskId);
        result.put("processType", processType);
        result.put("processTypeName", resolveProcessTypeName(processType, processNameMap));
        result.put("data", data);
        result.put("total", total);
        result.put("pageNum", safePageNum);
        result.put("pageSize", safePageSize);

        return result;
    }

    @Override
    public String taskLog(String jobId) {
        Map<String, Object> row = dataTaskMapper.selectTaskLogInfo(jobId);
        if (row == null || row.isEmpty()) {
            return "未找到该任务的日志";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("[").append(row.get("submitdate")).append("] 任务提交\n");
        sb.append("[INFO] 开始调度处理流程\n");
        if (row.get("finishdate") != null) {
            sb.append("[").append(row.get("finishdate")).append("] 任务结束，状态: ").append(row.get("status")).append("\n");
        } else {
            sb.append("[RUNNING] 任务执行中，当前状态: ").append(row.get("status")).append("\n");
        }
        return sb.toString();
    }

    /**
     * 清除缓存（已移除缓存机制，此方法保留用于兼容性）
     */
    @Override
    public void clearCache() {
        logger.info("缓存已移除，映射表数据实时查询");
    }

    // ==================== 私有工具方法 ====================

    /**
     * 丰富任务数据（填充processTypeName、currentModule、subSteps等）
     */
    private void enrichTaskData(Map<String, Object> row, Map<String, String> typeNameMap, Map<String, String> moduleNameMap) {
        // 填充processTypeName
        String pt = String.valueOf(row.get("processtype"));
        if ("null".equals(pt)) {
            pt = null;
        }
        String processTypeName = typeNameMap.getOrDefault(pt, "ProcessType-" + pt);
        row.put("processTypeName", processTypeName);

        // 解析子环节
        parseSubSteps(row);

        // 解析status，提取当前运行的模块
        parseStatusToModule(row, moduleNameMap);

        // 格式化时间字段（保留原字段，同时添加驼峰别名用于前端）
        String submitdate = formatDateTime(row.get("submitdate"));
        String finishdate = formatDateTime(row.get("finishdate"));
        
        row.put("startTime", submitdate);
        row.put("endTime", finishdate);
        row.put("submitDate", submitdate);  // 前端驼峰命名
        row.put("finishDate", finishdate);  // 前端驼峰命名
        row.put("jobId", row.get("jobid")); // 前端驼峰命名
    }

    /**
     * 解析status字段，提取当前运行的模块信息
     */
    private void parseStatusToModule(Map<String, Object> row, Map<String, String> moduleNameMap) {
        String moduleId = null;
        String status = String.valueOf(row.get("status"));

        if (status != null && !"null".equals(status)) {
            Matcher matcher = STATUS_PATTERN.matcher(status.trim());
            if (matcher.matches()) {
                moduleId = matcher.group(1);
                logger.debug("从status字段提取moduleId: {}", moduleId);
            }
        }

        if (moduleId != null && StringUtils.hasText(moduleId)) {
            row.put("moduleId", moduleId);
            String moduleName = moduleNameMap.get(moduleId);
            if (moduleName != null) {
                row.put("currentModule", moduleName);
                logger.debug("找到moduleId={}对应的description: {}", moduleId, moduleName);
            } else {
                row.put("currentModule", "模块-" + moduleId);
                logger.debug("未找到moduleId={}对应的description，使用默认值", moduleId);
            }
        } else {
            row.put("moduleId", null);
            row.put("currentModule", null);
        }
    }

    /**
     * 解析子环节信息
     */
    private void parseSubSteps(Map<String, Object> row) {
        try {
            List<Map<String, Object>> subSteps = new ArrayList<>();
            String processType = String.valueOf(row.get("processtype"));

            // 方法1：从subtasks字段解析
            String subtasks = String.valueOf(row.get("subtasks"));
            if (StringUtils.hasText(subtasks) && !"null".equals(subtasks)) {
                String[] moduleIds = subtasks.split(",");
                for (String moduleId : moduleIds) {
                    moduleId = moduleId.trim();
                    if (StringUtils.hasText(moduleId)) {
                        Map<String, Object> step = new HashMap<>();
                        step.put("name", "模块-" + moduleId);
                        step.put("moduleId", moduleId);
                        step.put("status", "W");
                        subSteps.add(step);
                    }
                }
            }

            // 方法2：从taskdescription的sequences字段解析
            if (subSteps.isEmpty() && !"null".equals(processType)) {
                String sequences = dataTaskMapper.selectSequencesByProcessType(processType);
                if (StringUtils.hasText(sequences)) {
                    String[] parts = sequences.split("[,\\s;]+");
                    for (String part : parts) {
                        part = part.trim();
                        if (StringUtils.hasText(part) && part.matches("\\d+")) {
                            Map<String, Object> step = new HashMap<>();
                            step.put("name", "模块-" + part);
                            step.put("moduleId", part);
                            step.put("status", "W");
                            subSteps.add(step);
                        }
                    }
                }
            }

            // 根据当前status更新子环节状态
            String status = String.valueOf(row.get("status"));
            if (status != null && !"null".equals(status)) {
                Matcher matcher = STATUS_PATTERN.matcher(status);
                if (matcher.matches()) {
                    String runningModuleId = matcher.group(1);
                    for (Map<String, Object> step : subSteps) {
                        String moduleId = String.valueOf(step.get("moduleId"));
                        if (runningModuleId.equals(moduleId)) {
                            step.put("status", "R");
                        }
                    }
                } else if ("FI".equals(status)) {
                    for (Map<String, Object> step : subSteps) {
                        step.put("status", "FI");
                    }
                } else if ("FA".equals(status)) {
                    for (Map<String, Object> step : subSteps) {
                        if (!"FI".equals(step.get("status"))) {
                            step.put("status", "FA");
                        }
                    }
                }
            }

            row.put("subSteps", subSteps);
        } catch (Exception e) {
            logger.warn("解析子环节信息失败", e);
            row.put("subSteps", new ArrayList<>());
        }
    }

    /**
     * 加载processType名称映射（实时查询）
     */
    private Map<String, String> loadProcessTypeNameMap() {
        Map<String, String> map = new HashMap<>();
        try {
            List<Map<String, Object>> list = dataTaskMapper.selectProcessTypeNameMap();
            for (Map<String, Object> r : list) {
                Object ptObj = r.get("pt");
                String name = (String) r.get("name");
                if (ptObj != null && StringUtils.hasText(name)) {
                    map.put(String.valueOf(ptObj), name);
                }
            }
            logger.debug("加载了 {} 个processType名称映射", map.size());
        } catch (Exception e) {
            logger.error("加载processType名称映射失败", e);
        }
        return map;
    }

    /**
     * 加载module名称映射（实时查询）
     */
    private Map<String, String> loadModuleNameMap() {
        Map<String, String> map = new HashMap<>();
        try {
            List<Map<String, Object>> list = dataTaskMapper.selectModuleNameMap();
            for (Map<String, Object> r : list) {
                Object moduleId = r.get("moduleid");
                String moduleName = (String) r.get("description");
                if (moduleId != null && StringUtils.hasText(moduleName)) {
                    map.put(String.valueOf(moduleId), moduleName);
                }
            }
            logger.debug("加载了 {} 个模块名称映射", map.size());
        } catch (Exception e) {
            logger.error("加载模块名称映射失败", e);
        }
        return map;
    }

    /**
     * 格式化日期时间，将ISO 8601格式转换为易读格式
     * 输入: 2025-04-27T08:31:00.000+08:00
     * 输出: 2025-04-27 08:31:00
     */
    private String formatDateTime(Object dateTimeObj) {
        if (dateTimeObj == null || "null".equals(String.valueOf(dateTimeObj)) || !StringUtils.hasText(String.valueOf(dateTimeObj))) {
            return null;
        }
        
        try {
            String dateTimeStr = String.valueOf(dateTimeObj);
            // 移除时区信息和毫秒，将T替换为空格
            // 2025-04-27T08:31:00.000+08:00 -> 2025-04-27 08:31:00
            if (dateTimeStr.contains("T")) {
                String[] parts = dateTimeStr.split("T");
                if (parts.length == 2) {
                    String date = parts[0];
                    String time = parts[1];
                    // 移除毫秒和时区
                    if (time.contains(".")) {
                        time = time.substring(0, time.indexOf("."));
                    } else if (time.contains("+")) {
                        time = time.substring(0, time.indexOf("+"));
                    } else if (time.contains("-") && time.lastIndexOf("-") > 2) {
                        time = time.substring(0, time.lastIndexOf("-"));
                    }
                    return date + " " + time;
                }
            }
            // 如果已经是正常格式，直接返回
            return dateTimeStr;
        } catch (Exception e) {
            logger.warn("时间格式化失败: {}", dateTimeObj, e);
            return String.valueOf(dateTimeObj);
        }
    }

    /**
     * 将日期字符串转换为 vrs 开头的 jobid 格式
     */
    private String dateToJobIdStart(String dateStr) {
        if (!StringUtils.hasText(dateStr)) {
            return null;
        }
        try {
            LocalDate date = LocalDate.parse(dateStr, DF);
            String compact = date.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            return "vrs" + compact + "000000";
        } catch (Exception e) {
            logger.warn("日期格式转换失败: {}", dateStr, e);
            return null;
        }
    }

    private Map<String, Integer> buildStatusCounter(List<Map<String, Object>> rows) {
        Map<String, Integer> counter = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            String status = String.valueOf(row.get("status"));
            if (!StringUtils.hasText(status) || "null".equals(status)) {
                status = "UNKNOWN";
            }
            counter.merge(status, 1, Integer::sum);
        }
        return counter;
    }

    private void mergeStatusCounter(Map<String, Integer> total, Map<String, Integer> addition) {
        for (Map.Entry<String, Integer> entry : addition.entrySet()) {
            total.merge(entry.getKey(), entry.getValue(), Integer::sum);
        }
    }

    private String extractStartTime(List<Map<String, Object>> rows) {
        String start = null;
        for (Map<String, Object> row : rows) {
            start = pickEarlierTime(start, String.valueOf(row.get("submitdate")));
        }
        return start;
    }

    private String extractEndTime(List<Map<String, Object>> rows) {
        String end = null;
        for (Map<String, Object> row : rows) {
            end = pickLaterTime(end, String.valueOf(row.get("finishdate")));
        }
        return end;
    }

    private String pickEarlierTime(String current, String candidate) {
        if (!StringUtils.hasText(candidate) || "null".equals(candidate)) {
            return current;
        }
        if (!StringUtils.hasText(current) || "null".equals(current)) {
            return candidate;
        }
        return candidate.compareTo(current) < 0 ? candidate : current;
    }

    private String pickLaterTime(String current, String candidate) {
        if (!StringUtils.hasText(candidate) || "null".equals(candidate)) {
            return current;
        }
        if (!StringUtils.hasText(current) || "null".equals(current)) {
            return candidate;
        }
        return candidate.compareTo(current) > 0 ? candidate : current;
    }

    private String buildTimeRangeText(String start, String end) {
        if (StringUtils.hasText(start) && StringUtils.hasText(end) && !"null".equals(start) && !"null".equals(end)) {
            return start + " ~ " + end;
        }
        if (StringUtils.hasText(start) && !"null".equals(start)) {
            return start + " ~ -";
        }
        if (StringUtils.hasText(end) && !"null".equals(end)) {
            return "- ~ " + end;
        }
        return "-";
    }

    private String buildStatusSummary(Map<String, Integer> counter) {
        if (counter == null || counter.isEmpty()) {
            return "";
        }
        return counter.entrySet()
                .stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .map(e -> translateStatusLabel(e.getKey()) + " × " + e.getValue())
                .collect(Collectors.joining(" | "));
    }

    private String translateStatusLabel(String status) {
        if (!StringUtils.hasText(status) || "UNKNOWN".equals(status) || "null".equals(status)) {
            return "未知";
        }
        switch (status) {
            case "FI":
                return "已完成";
            case "FA":
            case "FAILED":
            case "ER":
                return "失败";
            case "W":
                return "等待中";
            default:
                if (status.startsWith("R")) {
                    return "运行中";
                }
                return status;
        }
    }

    private String resolveProcessTypeName(String processType, Map<String, String> nameMap) {
        if (StringUtils.hasText(processType) && !"null".equals(processType) && nameMap != null) {
            String name = nameMap.get(processType);
            if (StringUtils.hasText(name)) {
                return name;
            }
        }
        if (StringUtils.hasText(processType) && !"null".equals(processType)) {
            return "处理类型-" + processType;
        }
        return "未分类处理类型";
    }

}
