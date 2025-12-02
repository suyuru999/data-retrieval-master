package com.ruoyi.web.service.impl.dps;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.web.service.dps.WorkflowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 工作流管理服务实现类
 *
 * @author project
 */
@Service
public class WorkflowServiceImpl implements WorkflowService {

    private static final Logger logger = LoggerFactory.getLogger(WorkflowServiceImpl.class);

    @Autowired
    @Qualifier("vsJdbcTemplate")
    private JdbcTemplate jdbcTemplate;

    private static final DateTimeFormatter DT_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Map<String, Object> list(String name, String type, String status, Integer page, Integer pageSize) {
        logger.info("查询工作流列表: name={}, type={}, status={}, page={}, pageSize={}",
                name, type, status, page, pageSize);

        // 构建查询条件
        StringBuilder whereClause = new StringBuilder("WHERE 1=1 ");
        List<Object> args = new ArrayList<>();

        if (StringUtils.hasText(name)) {
            whereClause.append("AND t.workflowname ILIKE ? ");
            args.add("%" + name.trim() + "%");
        }

        if (StringUtils.hasText(type)) {
            // 仅对 JSON 格式的数据进行过滤
            whereClause.append("AND t.workflowtype = ? "); // workflowtype 是独立字段，直接查询
            args.add(type);
        }

        if (StringUtils.hasText(status)) {
            // status 在 schema 中，需要 JSON 过滤
            whereClause.append("AND t.schema LIKE '{%' AND json_extract_path_text(t.schema::json, 'status'::text) = ? ");
            args.add(status);
        }

        // 查询总数
        String countSql = "SELECT COUNT(*) FROM public.taskdescription t " + whereClause.toString();
        List<Integer> totalList = jdbcTemplate.query(countSql, (ps) -> {
            for (int i = 0; i < args.size(); i++) {
                ps.setObject(i + 1, args.get(i));
            }
        }, (rs, rowNum) -> rs.getInt(1));
        Integer total = totalList.isEmpty() ? 0 : totalList.get(0);

        // 查询数据
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT t.processtype, t.workflowname, t.description, t.workflowtype, ");
        sql.append("t.sequences, t.schema ");
        sql.append("FROM public.taskdescription t ");
        sql.append(whereClause);
        sql.append("ORDER BY t.processtype LIMIT ? OFFSET ? ");

        args.add(pageSize);
        args.add((page - 1) * pageSize);

        List<Map<String, Object>> rows = jdbcTemplate.query(sql.toString(), (ps) -> {
            for (int i = 0; i < args.size(); i++) {
                ps.setObject(i + 1, args.get(i));
            }
        }, (rs, rowNum) -> {
            Map<String, Object> row = new HashMap<>();
            row.put("processtype", rs.getObject("processtype"));
            row.put("workflowname", rs.getObject("workflowname"));
            row.put("description", rs.getObject("description"));
            row.put("workflowtype", rs.getObject("workflowtype"));
            row.put("sequences", rs.getObject("sequences"));
            row.put("schema", rs.getObject("schema"));
            return row;
        });

        // 格式化数据
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> workflow = formatWorkflowData(row);
            result.add(workflow);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("data", result);
        response.put("total", total);
        response.put("page", page);
        response.put("pageSize", pageSize);

        return response;
    }

    @Override
    public Map<String, Object> register(Map<String, Object> workflowData) {
        logger.info("注册工作流: {}", workflowData);

        String workflowId = stringVal(workflowData.get("workflowId"));
        String workflowName = stringVal(workflowData.get("workflowName"));
        String processtypeTemp = stringVal(workflowData.get("processtype"));

        // 如果没有提供processtype，使用workflowId
        if (!StringUtils.hasText(processtypeTemp) && StringUtils.hasText(workflowId)) {
            processtypeTemp = workflowId.replaceAll("[^0-9]", "");
            if (!StringUtils.hasText(processtypeTemp)) {
                processtypeTemp = String.valueOf(Math.abs(workflowId.hashCode() % 10000));
            }
        }

        if (!StringUtils.hasText(processtypeTemp) || !StringUtils.hasText(workflowName)) {
            throw new ServiceException("工作流ID(processtype)和工作流名称不能为空");
        }

        final String processtype = processtypeTemp;
        // 验证processtype是否为有效数字
        try {
            Integer.parseInt(processtype);
        } catch (NumberFormatException e) {
            throw new ServiceException("工作流ID(processtype)必须是有效的数字: " + processtype);
        }

        // 检查processtype是否已存在
        String checkSql = "SELECT COUNT(*) FROM public.taskdescription WHERE processtype = CAST(? AS numeric)";
        List<Integer> countList = jdbcTemplate.query(checkSql, (ps) -> {
            ps.setString(1, processtype);
        }, (rs, rowNum) -> rs.getInt(1));
        Integer count = countList.isEmpty() ? 0 : countList.get(0);
        if (count > 0) {
            throw new ServiceException("工作流ID(processtype)已存在: " + processtype);
        }

        // 构建步骤序列
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> steps = (List<Map<String, Object>>) workflowData.get("steps");
        String sequences = buildSequences(steps);

        // 构建schema JSON
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("workflowId", workflowId);
        metadata.put("version", workflowData.get("version"));
        metadata.put("workflowType", workflowData.get("workflowType"));
        metadata.put("processLevel", workflowData.get("processLevel"));
        metadata.put("priority", workflowData.get("priority"));
        metadata.put("supportedSatellites", workflowData.get("supportedSatellites"));
        metadata.put("steps", steps);
        metadata.put("status", workflowData.getOrDefault("status", "active"));
        metadata.put("registerDate", LocalDateTime.now().format(DT_FORMATTER));

        try {
            String schemaJson = objectMapper.writeValueAsString(metadata);
            String sql = "INSERT INTO public.taskdescription " +
                    "(processtype, workflowname, description, detail, workflowtype, " +
                    "sequences, wfparameter, schema) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?::json)";

            String description = stringVal(workflowData.get("description"));
            String detail = description;
            String workflowtype = stringVal(workflowData.get("workflowType"));
            String wfparameter = null;

            jdbcTemplate.update(sql,
                    new java.math.BigDecimal(processtype),
                    workflowName,
                    description,
                    detail,
                    workflowtype,
                    sequences,
                    wfparameter,
                    schemaJson);

            logger.info("工作流注册成功: processtype={}, workflowName={}", processtype, workflowName);

            Map<String, Object> result = new HashMap<>();
            result.put("processtype", processtype);
            result.put("workflowName", workflowName);
            result.put("status", "active");
            result.put("registerDate", LocalDateTime.now().format(DT_FORMATTER));

            return result;
        } catch (Exception e) {
            logger.error("工作流注册失败", e);
            throw new ServiceException("工作流注册失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getDetail(String processtype) {
        String sql = "SELECT processtype, workflowname, description, workflowtype, sequences, schema " +
                "FROM public.taskdescription WHERE processtype = CAST(? AS numeric) LIMIT 1";

        List<Map<String, Object>> rows = jdbcTemplate.query(sql, (ps) -> {
            ps.setString(1, processtype);
        }, (rs, rowNum) -> {
            Map<String, Object> row = new HashMap<>();
            row.put("processtype", rs.getObject("processtype"));
            row.put("workflowname", rs.getObject("workflowname"));
            row.put("description", rs.getObject("description"));
            row.put("workflowtype", rs.getObject("workflowtype"));
            row.put("sequences", rs.getObject("sequences"));
            row.put("schema", rs.getObject("schema"));
            return row;
        });

        if (rows.isEmpty()) {
            throw new ServiceException("工作流不存在");
        }

        return formatWorkflowData(rows.get(0));
    }

    @Override
    public boolean update(String processtype, Map<String, Object> workflowData) {
        logger.info("更新工作流: processtype={}", processtype);

        String workflowName = stringVal(workflowData.get("workflowName"));
        if (!StringUtils.hasText(workflowName)) {
            throw new ServiceException("工作流名称不能为空");
        }

        // 构建步骤序列
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> steps = (List<Map<String, Object>>) workflowData.get("steps");
        String sequences = buildSequences(steps);

        // 构建schema JSON
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("workflowId", workflowData.get("workflowId"));
        metadata.put("version", workflowData.get("version"));
        metadata.put("workflowType", workflowData.get("workflowType"));
        metadata.put("processLevel", workflowData.get("processLevel"));
        metadata.put("priority", workflowData.get("priority"));
        metadata.put("supportedSatellites", workflowData.get("supportedSatellites"));
        metadata.put("steps", steps);
        metadata.put("status", workflowData.getOrDefault("status", "active"));

        // 保留原有registerDate
        String getOldSql = "SELECT schema FROM public.taskdescription WHERE processtype = CAST(? AS numeric)";
        try {
            List<String> schemaList = jdbcTemplate.query(getOldSql, (ps) -> {
                ps.setString(1, processtype);
            }, (rs, rowNum) -> rs.getString("schema"));
            String oldSchema = schemaList.isEmpty() ? null : schemaList.get(0);
            if (StringUtils.hasText(oldSchema)) {
                @SuppressWarnings("unchecked")
                Map<String, Object> oldMetadata = (Map<String, Object>) objectMapper.readValue(oldSchema, Map.class);
                if (oldMetadata.containsKey("registerDate")) {
                    metadata.put("registerDate", oldMetadata.get("registerDate"));
                }
            }
        } catch (Exception e) {
            logger.warn("读取原有registerDate失败", e);
        }

        metadata.put("updateDate", LocalDateTime.now().format(DT_FORMATTER));

        try {
            String schemaJson = objectMapper.writeValueAsString(metadata);
            String sql = "UPDATE public.taskdescription SET " +
                    "workflowname = ?, description = ?, detail = ?, workflowtype = ?, " +
                    "sequences = ?, schema = ?::json " +
                    "WHERE processtype = CAST(? AS numeric)";

            String description = stringVal(workflowData.get("description"));
            String detail = description;
            String workflowtype = stringVal(workflowData.get("workflowType"));

            int updated = jdbcTemplate.update(sql,
                    workflowName, description, detail, workflowtype,
                    sequences, schemaJson, processtype
            );

            if (updated > 0) {
                logger.info("工作流更新成功: processtype={}", processtype);
                return true;
            } else {
                throw new ServiceException("工作流不存在");
            }
        } catch (Exception e) {
            logger.error("工作流更新失败", e);
            throw new ServiceException("工作流更新失败: " + e.getMessage());
        }
    }

    @Override
    public boolean delete(String processtype) {
        logger.info("删除工作流: processtype={}", processtype);

        String sql = "DELETE FROM public.taskdescription WHERE processtype = CAST(? AS numeric)";
        int deleted = jdbcTemplate.update(sql, processtype);

        if (deleted > 0) {
            logger.info("工作流删除成功: processtype={}", processtype);
            return true;
        } else {
            throw new ServiceException("工作流不存在");
        }
    }

    @Override
    public boolean updateStatus(String processtype, String status) {
        if (!StringUtils.hasText(processtype) || !StringUtils.hasText(status)) {
            throw new ServiceException("工作流ID和状态不能为空");
        }

        String getSql = "SELECT schema FROM public.taskdescription WHERE processtype = CAST(? AS numeric)";
        List<String> schemaList = jdbcTemplate.query(getSql, (ps) -> {
            ps.setString(1, processtype);
        }, (rs, rowNum) -> rs.getString("schema"));
        String schemaJson = schemaList.isEmpty() ? null : schemaList.get(0);

        Map<String, Object> metadata;
        try {
            if (StringUtils.hasText(schemaJson)) {
                // 检查是否是JSON格式（以{或[开头），避免解析XML报错
                String trimmed = schemaJson.trim();
                if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> existingMetadata = (Map<String, Object>) objectMapper.readValue(schemaJson, Map.class);
                    metadata = existingMetadata;
                } else {
                    // 非JSON格式（可能是XML），创建新的metadata
                    logger.warn("工作流 {} 的 schema 不是 JSON 格式，将创建新的 metadata", processtype);
                    metadata = new HashMap<>();
                }
            } else {
                metadata = new HashMap<>();
            }
            metadata.put("status", status);

            String updateSql = "UPDATE public.taskdescription SET schema = ?::json WHERE processtype = CAST(? AS numeric)";
            jdbcTemplate.update(updateSql, objectMapper.writeValueAsString(metadata), processtype);

            logger.info("工作流状态更新成功: processtype={}, status={}", processtype, status);
            return true;
        } catch (Exception e) {
            logger.error("更新工作流状态失败", e);
            throw new ServiceException("更新工作流状态失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getAvailableModules() {
        String sql = "SELECT moduleid, modulename, description, schema FROM public.modules ORDER BY moduleid";

        List<Map<String, Object>> rows = jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> row = new HashMap<>();
            row.put("moduleid", rs.getObject("moduleid"));
            row.put("modulename", rs.getObject("modulename"));
            row.put("description", rs.getObject("description"));
            row.put("schema", rs.getObject("schema"));
            return row;
        });

        List<Map<String, Object>> modules = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> module = new HashMap<>();
            module.put("id", row.get("moduleid"));
            module.put("moduleId", row.get("moduleid"));
            module.put("moduleName", row.get("modulename"));
            module.put("description", row.get("description"));

            // 从schema中获取moduleType
            try {
                Object schemaObj = row.get("schema");
                if (schemaObj != null) {
                    String schemaStr = schemaObj instanceof String ?
                            (String) schemaObj : objectMapper.writeValueAsString(schemaObj);

                    // 检查是否是JSON格式（以{或[开头）
                    String trimmed = schemaStr.trim();
                    if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> metadata = (Map<String, Object>) objectMapper.readValue(schemaStr, Map.class);
                        module.put("moduleType", metadata.getOrDefault("moduleType", ""));
                    } else {
                        logger.debug("schema字段为XML格式，moduleId={}", row.get("moduleid"));
                        module.put("moduleType", "");
                    }
                } else {
                    module.put("moduleType", "");
                }
            } catch (Exception e) {
                logger.debug("解析module schema失败: {}", e.getMessage());
                module.put("moduleType", "");
            }

            modules.add(module);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("modules", modules);
        return result;
    }

    @Override
    public Map<String, Object> execute(Map<String, Object> executeData) {
        String processtype = stringVal(executeData.get("processtype"));
        logger.info("执行工作流: processtype={}", processtype);

        // 验证processtype是否为有效数字
        try {
            Integer.parseInt(processtype);
        } catch (NumberFormatException e) {
            throw new ServiceException("工作流ID(processtype)必须是有效的数字: " + processtype);
        }

        // TODO: 实现真正的工作流执行逻辑
        // 1. 从taskdescription获取工作流配置
        // 2. 创建jobinfo任务记录
        // 3. 按步骤执行各个模块
        // 4. 更新任务状态

        // 目前返回模拟结果
        Map<String, Object> result = new HashMap<>();
        result.put("processtype", processtype);
        result.put("status", "success");
        result.put("message", "工作流执行已启动（模拟结果）");
        result.put("jobId", "JOB" + System.currentTimeMillis());
        result.put("startTime", LocalDateTime.now().format(DT_FORMATTER));

        return result;
    }

    @Override
    public Map<String, Object> validate(Map<String, Object> workflowData) {
        // TODO: 实现工作流验证逻辑
        Map<String, Object> result = new HashMap<>();
        result.put("valid", true);
        result.put("message", "工作流配置验证通过（模拟结果）");
        return result;
    }

    /**
     * 格式化工作流数据（从数据库格式转换为前端格式）
     */
    private Map<String, Object> formatWorkflowData(Map<String, Object> row) {
        Map<String, Object> workflow = new HashMap<>();

        workflow.put("processtype", row.get("processtype"));
        workflow.put("workflowName", row.get("workflowname"));
        workflow.put("description", row.get("description"));
        workflow.put("workflowType", row.get("workflowtype"));
        workflow.put("sequences", row.get("sequences"));

        // 从schema JSON中解析复杂字段
        try {
            Object schemaObj = row.get("schema");
            if (schemaObj != null) {
                String schemaJson = schemaObj instanceof String ?
                        (String) schemaObj : objectMapper.writeValueAsString(schemaObj);

                @SuppressWarnings("unchecked")
                Map<String, Object> metadata = (Map<String, Object>) objectMapper.readValue(schemaJson, Map.class);

                workflow.put("version", metadata.getOrDefault("version", ""));
                workflow.put("processLevel", metadata.getOrDefault("processLevel", ""));
                workflow.put("priority", metadata.getOrDefault("priority", ""));
                workflow.put("supportedSatellites", metadata.getOrDefault("supportedSatellites", new ArrayList<>()));
                workflow.put("steps", metadata.getOrDefault("steps", new ArrayList<>()));
                workflow.put("status", metadata.getOrDefault("status", "active"));
                workflow.put("registerDate", metadata.getOrDefault("registerDate", ""));
                workflow.put("updateDate", metadata.getOrDefault("updateDate", ""));
            }
        } catch (Exception e) {
            logger.warn("解析workflow schema失败", e);
        }

        return workflow;
    }

    /**
     * 构建步骤序列字符串
     */
    private String buildSequences(List<Map<String, Object>> steps) {
        if (steps == null || steps.isEmpty()) {
            return "";
        }

        List<String> moduleIds = new ArrayList<>();
        for (Map<String, Object> step : steps) {
            Object moduleId = step.get("moduleId");
            if (moduleId != null) {
                moduleIds.add(String.valueOf(moduleId));
            }
        }

        return String.join(",", moduleIds);
    }

    private String stringVal(Object obj) {
        return obj != null ? obj.toString().trim() : "";
    }
}
