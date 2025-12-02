package com.ruoyi.web.service.impl.dps;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.web.service.dps.ModuleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 模块管理服务实现类
 *
 * @author project
 */
@Service
public class ModuleServiceImpl implements ModuleService {

    private static final Logger logger = LoggerFactory.getLogger(ModuleServiceImpl.class);

    @Autowired
    @Qualifier("vsJdbcTemplate")
    private JdbcTemplate jdbcTemplate;

    private static final DateTimeFormatter DT_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String UPLOAD_DIR = "uploads/jars/";

    @Override
    public Map<String, Object> list(String name, String type, String status, Integer page, Integer pageSize) {
        logger.info("查询模块列表: name={}, type={}, status={}, page={}, pageSize={}",
                name, type, status, page, pageSize);

        long startTime = System.currentTimeMillis();

        // 查询数据
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT m.moduleid, m.modulename, m.description, m.schema ");
        sql.append("FROM public.modules m WHERE 1=1 ");

        List<Object> args = new ArrayList<>();

        if (StringUtils.hasText(name)) {
            sql.append("AND m.modulename ILIKE ? ");
            args.add("%" + name.trim() + "%");
        }

        sql.append("ORDER BY m.moduleid LIMIT ? OFFSET ? ");
        args.add(pageSize);
        args.add((page - 1) * pageSize);

        List<Map<String, Object>> rows = jdbcTemplate.query(sql.toString(), (ps) -> {
            for (int i = 0; i < args.size(); i++) {
                ps.setObject(i + 1, args.get(i));
            }
        }, (rs, rowNum) -> {
            Map<String, Object> row = new HashMap<>();
            row.put("moduleid", rs.getObject("moduleid"));
            row.put("modulename", rs.getObject("modulename"));
            row.put("description", rs.getObject("description"));
            row.put("schema", rs.getObject("schema"));
            return row;
        });

        // 查询总数
        StringBuilder countSql = new StringBuilder();
        countSql.append("SELECT COUNT(*) FROM public.modules WHERE 1=1 ");
        List<Object> countArgs = new ArrayList<>();
        if (StringUtils.hasText(name)) {
            countSql.append("AND modulename ILIKE ? ");
            countArgs.add("%" + name.trim() + "%");
        }

        List<Integer> totalList = jdbcTemplate.query(countSql.toString(), (ps) -> {
            for (int i = 0; i < countArgs.size(); i++) {
                ps.setObject(i + 1, countArgs.get(i));
            }
        }, (rs, rowNum) -> rs.getInt(1));
        Integer total = totalList.isEmpty() ? 0 : totalList.get(0);

        // 格式化数据
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> module = formatModuleData(row);
            result.add(module);
        }

        // 应用type和status过滤
        List<Map<String, Object>> filteredResult = new ArrayList<>();
        for (Map<String, Object> module : result) {
            if (StringUtils.hasText(type)) {
                Object moduleType = module.get("moduleType");
                if (moduleType == null || !type.equals(String.valueOf(moduleType))) {
                    continue;
                }
            }
            if (StringUtils.hasText(status)) {
                Object moduleStatus = module.get("status");
                if (moduleStatus == null || !status.equals(String.valueOf(moduleStatus))) {
                    continue;
                }
            }
            filteredResult.add(module);
        }

        long totalTime = System.currentTimeMillis() - startTime;
        logger.info("查询模块列表完成，用时: {}ms, 结果数: {}", totalTime, filteredResult.size());

        Map<String, Object> response = new HashMap<>();
        response.put("data", filteredResult);
        response.put("total", total);
        response.put("page", page);
        response.put("pageSize", pageSize);

        return response;
    }

    @Override
    public Map<String, Object> register(Map<String, Object> moduleData) {
        logger.info("注册模块: {}", moduleData);

        String moduleId = stringVal(moduleData.get("moduleId"));
        String moduleName = stringVal(moduleData.get("moduleName"));

        if (!StringUtils.hasText(moduleId) || !StringUtils.hasText(moduleName)) {
            throw new ServiceException("模块ID和模块名称不能为空");
        }

        // 检查moduleId是否已存在
        String checkSql = "SELECT COUNT(*) FROM public.modules WHERE moduleid = ?";
        List<Integer> countList = jdbcTemplate.query(checkSql, (ps) -> {
            ps.setString(1, moduleId);
        }, (rs, rowNum) -> rs.getInt(1));
        Integer count = countList.isEmpty() ? 0 : countList.get(0);
        if (count > 0) {
            throw new ServiceException("模块ID已存在: " + moduleId);
        }

        // 构建schema JSON
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("moduleId", moduleId);
        metadata.put("version", moduleData.get("version"));
        metadata.put("moduleType", moduleData.get("moduleType"));
        metadata.put("processLevel", moduleData.get("processLevel"));
        metadata.put("executionMode", moduleData.getOrDefault("executionMode", "single"));
        metadata.put("jarPath", moduleData.get("jarPath"));
        metadata.put("mainClass", moduleData.get("mainClass"));
        metadata.put("configPath", moduleData.get("configPath"));
        metadata.put("dependencies", moduleData.get("dependencies"));
        metadata.put("inputParams", moduleData.getOrDefault("inputParams", new ArrayList<>()));
        metadata.put("outputParams", moduleData.getOrDefault("outputParams", new ArrayList<>()));
        metadata.put("supportedSatellites", moduleData.getOrDefault("supportedSatellites", new ArrayList<>()));
        metadata.put("supportedSensors", moduleData.getOrDefault("supportedSensors", new ArrayList<>()));
        metadata.put("status", moduleData.getOrDefault("status", "active"));
        metadata.put("registerDate", LocalDateTime.now().format(DT_FORMATTER));

        try {
            String schemaJson = objectMapper.writeValueAsString(metadata);
            String sql = "INSERT INTO public.modules (moduleid, modulename, description, schema) " +
                    "VALUES (?, ?, ?, ?::json)";
            String description = stringVal(moduleData.get("description"));

            jdbcTemplate.update(sql, moduleId, moduleName, description, schemaJson);

            logger.info("模块注册成功: moduleId={}, moduleName={}", moduleId, moduleName);

            Map<String, Object> result = new HashMap<>();
            result.put("moduleId", moduleId);
            result.put("moduleName", moduleName);
            result.put("status", "active");
            result.put("registerDate", LocalDateTime.now().format(DT_FORMATTER));

            return result;
        } catch (Exception e) {
            logger.error("模块注册失败", e);
            throw new ServiceException("模块注册失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getDetail(String moduleId) {
        String sql = "SELECT moduleid, modulename, description, schema " +
                "FROM public.modules WHERE moduleid = ? LIMIT 1";

        List<Map<String, Object>> rows = jdbcTemplate.query(sql, (ps) -> {
            ps.setString(1, moduleId);
        }, (rs, rowNum) -> {
            Map<String, Object> row = new HashMap<>();
            row.put("moduleid", rs.getObject("moduleid"));
            row.put("modulename", rs.getObject("modulename"));
            row.put("description", rs.getObject("description"));
            row.put("schema", rs.getObject("schema"));
            return row;
        });

        if (rows.isEmpty()) {
            throw new ServiceException("模块不存在");
        }

        return formatModuleData(rows.get(0));
    }

    @Override
    public boolean update(String moduleId, Map<String, Object> moduleData) {
        logger.info("更新模块: moduleId={}", moduleId);

        String moduleName = stringVal(moduleData.get("moduleName"));
        if (!StringUtils.hasText(moduleName)) {
            throw new ServiceException("模块名称不能为空");
        }

        // 构建schema JSON
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("moduleId", moduleId);
        metadata.put("version", moduleData.get("version"));
        metadata.put("moduleType", moduleData.get("moduleType"));
        metadata.put("processLevel", moduleData.get("processLevel"));
        metadata.put("executionMode", moduleData.getOrDefault("executionMode", "single"));
        metadata.put("jarPath", moduleData.get("jarPath"));
        metadata.put("mainClass", moduleData.get("mainClass"));
        metadata.put("configPath", moduleData.get("configPath"));
        metadata.put("dependencies", moduleData.get("dependencies"));
        metadata.put("inputParams", moduleData.getOrDefault("inputParams", new ArrayList<>()));
        metadata.put("outputParams", moduleData.getOrDefault("outputParams", new ArrayList<>()));
        metadata.put("supportedSatellites", moduleData.getOrDefault("supportedSatellites", new ArrayList<>()));
        metadata.put("supportedSensors", moduleData.getOrDefault("supportedSensors", new ArrayList<>()));
        metadata.put("status", moduleData.getOrDefault("status", "active"));

        // 保留原有registerDate
        String getOldSql = "SELECT schema FROM public.modules WHERE moduleid = ?";
        try {
            List<String> schemaList = jdbcTemplate.query(getOldSql, (ps) -> {
                ps.setString(1, moduleId);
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
            String sql = "UPDATE public.modules SET " +
                    "modulename = ?, description = ?, schema = ?::json " +
                    "WHERE moduleid = ?";
            String description = stringVal(moduleData.get("description"));

            int updated = jdbcTemplate.update(sql, moduleName, description, schemaJson, moduleId);

            if (updated > 0) {
                logger.info("模块更新成功: moduleId={}", moduleId);
                return true;
            } else {
                throw new ServiceException("模块不存在");
            }
        } catch (Exception e) {
            logger.error("模块更新失败", e);
            throw new ServiceException("模块更新失败: " + e.getMessage());
        }
    }

    @Override
    public boolean delete(String moduleId) {
        logger.info("删除模块: moduleId={}", moduleId);

        String sql = "DELETE FROM public.modules WHERE moduleid = ?";
        int deleted = jdbcTemplate.update(sql, moduleId);

        if (deleted > 0) {
            logger.info("模块删除成功: moduleId={}", moduleId);
            return true;
        } else {
            throw new ServiceException("模块不存在");
        }
    }

    @Override
    public boolean updateStatus(String moduleId, String status) {
        if (!StringUtils.hasText(moduleId) || !StringUtils.hasText(status)) {
            throw new ServiceException("模块ID和状态不能为空");
        }

        // 从schema中读取，更新status字段
        String getSql = "SELECT schema FROM public.modules WHERE moduleid = ?";
        List<String> schemaList = jdbcTemplate.query(getSql, (ps) -> {
            ps.setString(1, moduleId);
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
                    logger.warn("模块 {} 的 schema 不是 JSON 格式，将创建新的 metadata", moduleId);
                    metadata = new HashMap<>();
                }
            } else {
                metadata = new HashMap<>();
            }
            metadata.put("status", status);

            String updateSql = "UPDATE public.modules SET schema = ?::json WHERE moduleid = ?";
            int updated = jdbcTemplate.update(updateSql, objectMapper.writeValueAsString(metadata), moduleId);

            if (updated > 0) {
                logger.info("模块状态更新成功: moduleId={}, status={}", moduleId, status);
                return true;
            } else {
                throw new ServiceException("模块不存在");
            }
        } catch (Exception e) {
            logger.error("更新模块状态失败", e);
            throw new ServiceException("更新模块状态失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> testModule(String moduleId) {
        if (!StringUtils.hasText(moduleId)) {
            throw new ServiceException("模块ID不能为空");
        }

        // 检查模块是否存在
        String checkSql = "SELECT COUNT(*) FROM public.modules WHERE moduleid = ?";
        List<Integer> countList = jdbcTemplate.query(checkSql, (ps) -> {
            ps.setString(1, moduleId);
        }, (rs, rowNum) -> rs.getInt(1));
        Integer count = countList.isEmpty() ? 0 : countList.get(0);

        if (count == 0) {
            throw new ServiceException("模块不存在");
        }

        // 这里应该实际执行模块测试逻辑
        // 目前先返回模拟结果
        Map<String, Object> result = new HashMap<>();
        result.put("moduleId", moduleId);
        result.put("status", "success");
        result.put("message", "模块测试通过（模拟结果）");
        result.put("testTime", LocalDateTime.now().format(DT_FORMATTER));

        logger.info("模块测试: moduleId={}", moduleId);
        return result;
    }

    @Override
    public Map<String, Object> uploadJar(MultipartFile file) {
        try {
            if (file.isEmpty()) {
                throw new ServiceException("文件不能为空");
            }

            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || !originalFilename.endsWith(".jar")) {
                throw new ServiceException("只能上传JAR文件");
            }

            // 创建上传目录
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // 生成唯一文件名
            String fileName = System.currentTimeMillis() + "_" + originalFilename;
            Path filePath = uploadPath.resolve(fileName);

            // 保存文件
            file.transferTo(filePath.toFile());

            logger.info("JAR文件上传成功: {}", filePath.toString());

            Map<String, Object> result = new HashMap<>();
            result.put("path", filePath.toString());
            result.put("jarPath", filePath.toString());
            result.put("fileName", fileName);

            return result;
        } catch (IOException e) {
            logger.error("JAR文件上传失败", e);
            throw new ServiceException("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 格式化模块数据（从数据库格式转换为前端格式）
     */
    private Map<String, Object> formatModuleData(Map<String, Object> row) {
        Map<String, Object> module = new HashMap<>();

        // 基本字段
        module.put("moduleId", row.get("moduleid"));
        module.put("moduleName", row.get("modulename"));
        module.put("description", row.get("description"));

        // 从schema JSON中解析复杂字段
        try {
            Object schemaObj = row.get("schema");
            if (schemaObj != null) {
                String schemaStr = schemaObj instanceof String ? (String) schemaObj
                        : objectMapper.writeValueAsString(schemaObj);

                // 检查是否是JSON格式（以{或[开头）
                String trimmed = schemaStr.trim();
                if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
                    // JSON格式，正常解析
                    @SuppressWarnings("unchecked")
                    Map<String, Object> metadata = (Map<String, Object>) objectMapper.readValue(schemaStr, Map.class);

                    module.put("version", metadata.getOrDefault("version", ""));
                    module.put("moduleType", metadata.getOrDefault("moduleType", ""));
                    module.put("processLevel", metadata.getOrDefault("processLevel", ""));
                    module.put("executionMode", metadata.getOrDefault("executionMode", "single"));
                    module.put("jarPath", metadata.getOrDefault("jarPath", ""));
                    module.put("mainClass", metadata.getOrDefault("mainClass", ""));
                    module.put("configPath", metadata.getOrDefault("configPath", ""));
                    module.put("dependencies", metadata.getOrDefault("dependencies", ""));
                    module.put("inputParams", metadata.getOrDefault("inputParams", new ArrayList<>()));
                    module.put("outputParams", metadata.getOrDefault("outputParams", new ArrayList<>()));
                    module.put("supportedSatellites", metadata.getOrDefault("supportedSatellites", new ArrayList<>()));
                    module.put("supportedSensors", metadata.getOrDefault("supportedSensors", new ArrayList<>()));
                    module.put("status", metadata.getOrDefault("status", "active"));
                    module.put("registerDate", metadata.getOrDefault("registerDate", ""));
                    module.put("updateDate", metadata.getOrDefault("updateDate", ""));
                } else {
                    // 非JSON格式（可能是XML/XSD），使用默认值
                    setDefaultValues(module);
                }
            } else {
                setDefaultValues(module);
            }
        } catch (Exception e) {
            // 解析失败，使用默认值
            String errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.contains("Unexpected character ('<'")) {
                logger.debug("schema字段为XML格式，使用默认值");
            } else {
                logger.warn("解析schema JSON失败，使用默认值: {}", errorMsg);
            }
            setDefaultValues(module);
        }

        return module;
    }

    private void setDefaultValues(Map<String, Object> module) {
        module.put("version", "");
        module.put("moduleType", "");
        module.put("processLevel", "");
        module.put("executionMode", "single");
        module.put("jarPath", "");
        module.put("mainClass", "");
        module.put("configPath", "");
        module.put("dependencies", "");
        module.put("inputParams", new ArrayList<>());
        module.put("outputParams", new ArrayList<>());
        module.put("supportedSatellites", new ArrayList<>());
        module.put("supportedSensors", new ArrayList<>());
        module.put("status", "active");
        module.put("registerDate", "");
        module.put("updateDate", "");
    }

    private String stringVal(Object obj) {
        return obj != null ? obj.toString().trim() : "";
    }
}
