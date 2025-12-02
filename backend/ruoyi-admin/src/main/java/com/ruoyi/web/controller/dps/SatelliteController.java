package com.ruoyi.web.controller.dps;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.system.service.ISysDictTypeService;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 卫星管理控制器
 * 
 * @author ruoyi
 */
@RestController
@Anonymous
@RequestMapping("/satellite")
public class SatelliteController extends BaseController {
    private static final Logger logger = LoggerFactory.getLogger(SatelliteController.class);

    @Autowired
    private ISysDictTypeService dictTypeService;

    @Autowired
    @Qualifier("vsJdbcTemplate")
    private JdbcTemplate jdbcTemplate;

    /**
     * 直接查询数据库获取所有状态的字典数据
     */
    private List<SysDictData> selectAllDictDataByType(String dictType) {
        if (dictType == null || dictType.trim().isEmpty()) {
            logger.warn("字典类型为空，返回空列表");
            return new java.util.ArrayList<>();
        }

        String sql = "SELECT dict_code, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark "
                +
                "FROM sys_dict_data WHERE dict_type = ? ORDER BY dict_sort ASC";
        try {
            List<SysDictData> result = jdbcTemplate.query(sql, new RowMapper<SysDictData>() {
                @Override
                public SysDictData mapRow(ResultSet rs, int rowNum) throws SQLException {
                    try {
                        SysDictData data = new SysDictData();
                        data.setDictCode(rs.getLong("dict_code"));
                        data.setDictSort(rs.getLong("dict_sort"));
                        data.setDictLabel(rs.getString("dict_label"));
                        data.setDictValue(rs.getString("dict_value"));
                        data.setDictType(rs.getString("dict_type"));
                        data.setCssClass(rs.getString("css_class"));
                        data.setListClass(rs.getString("list_class"));
                        data.setIsDefault(rs.getString("is_default"));
                        data.setStatus(rs.getString("status"));
                        data.setCreateBy(rs.getString("create_by"));
                        if (rs.getTimestamp("create_time") != null) {
                            data.setCreateTime(rs.getTimestamp("create_time"));
                        }
                        data.setRemark(rs.getString("remark"));
                        return data;
                    } catch (Exception e) {
                        logger.error("映射字典数据行失败，行号: {}", rowNum, e);
                        return null;
                    }
                }
            }, dictType.trim());

            // 过滤掉null值
            if (result != null) {
                java.util.List<SysDictData> filteredResult = new java.util.ArrayList<>();
                for (SysDictData item : result) {
                    if (item != null) {
                        filteredResult.add(item);
                    }
                }
                result = filteredResult;
            }

            logger.info("直接查询数据库，字典类型: {}, 返回 {} 条记录", dictType, result != null ? result.size() : 0);
            return result != null ? result : new java.util.ArrayList<>();
        } catch (org.springframework.dao.DataAccessException e) {
            // 数据访问异常（如表不存在、SQL语法错误等）
            logger.warn("查询字典数据失败（可能字典类型不存在），字典类型: {}, 错误: {}", dictType, e.getMessage());
            return new java.util.ArrayList<>();
        } catch (Exception e) {
            logger.error("直接查询字典数据失败，字典类型: {}", dictType, e);
            return new java.util.ArrayList<>();
        }
    }

    /**
     * 获取卫星字典数据
     */
    @GetMapping("/dict/satellite")
    public AjaxResult getSatelliteDict() {
        try {
            List<SysDictData> data = dictTypeService.selectDictDataByType("dps_satellite");
            if (data == null) {
                data = new java.util.ArrayList<>();
            }
            logger.debug("获取卫星字典数据: {} 条", data.size());
            return success(data);
        } catch (Exception e) {
            logger.error("获取卫星字典失败", e);
            // 即使字典数据不存在，也返回空列表而不是错误
            return success(new java.util.ArrayList<>());
        }
    }

    /**
     * 获取载荷字典数据
     */
    @GetMapping("/dict/payload")
    public AjaxResult getPayloadDict() {
        try {
            List<SysDictData> data = dictTypeService.selectDictDataByType("dps_payload");
            if (data == null) {
                data = new java.util.ArrayList<>();
            }
            logger.debug("获取载荷字典数据: {} 条", data.size());
            return success(data);
        } catch (Exception e) {
            logger.error("获取载荷字典失败", e);
            // 即使字典数据不存在，也返回空列表而不是错误
            return success(new java.util.ArrayList<>());
        }
    }

    /**
     * 获取级别字典数据
     */
    @GetMapping("/dict/level")
    public AjaxResult getLevelDict() {
        try {
            List<SysDictData> data = dictTypeService.selectDictDataByType("dps_level");
            if (data == null) {
                data = new java.util.ArrayList<>();
            }
            logger.debug("获取级别字典数据: {} 条", data.size());
            return success(data);
        } catch (Exception e) {
            logger.error("获取级别字典失败", e);
            // 即使字典数据不存在，也返回空列表而不是错误
            return success(new java.util.ArrayList<>());
        }
    }

    /**
     * 获取接收站字典数据
     */
    @GetMapping("/dict/station")
    public AjaxResult getStationDict() {
        try {
            List<SysDictData> data = null;
            try {
                data = selectAllDictDataByType("dps_station");
            } catch (Exception e) {
                logger.warn("直接查询接收站字典失败，尝试使用服务层: {}", e.getMessage());
                try {
                    data = dictTypeService.selectDictDataByType("dps_station");
                } catch (Exception e2) {
                    logger.warn("从服务层获取接收站字典也失败: {}", e2.getMessage());
                }
            }

            if (data == null) {
                data = new java.util.ArrayList<>();
            }
            logger.debug("获取接收站字典数据: {} 条", data.size());
            return success(data);
        } catch (Exception e) {
            logger.error("获取接收站字典失败", e);
            return success(new java.util.ArrayList<>());
        }
    }

    /**
     * 获取所有字典数据（卫星、载荷、级别、接收站）
     * 返回所有状态的数据，包括启用的和停用的
     */
    @GetMapping("/dict/all")
    public AjaxResult getAllDicts() {
        try {
            Map<String, Object> result = new HashMap<>();

            // 直接查询数据库获取所有状态的字典数据
            List<SysDictData> satelliteList = null;
            List<SysDictData> payloadList = null;
            List<SysDictData> levelList = null;
            List<SysDictData> stationList = null;

            try {
                satelliteList = selectAllDictDataByType("dps_satellite");
                logger.info("从数据库获取卫星字典: {} 条", satelliteList != null ? satelliteList.size() : 0);
            } catch (Exception e) {
                logger.warn("获取卫星字典失败，尝试使用缓存: {}", e.getMessage());
                // 如果直接查询失败，尝试使用服务层方法（只返回启用的）
                try {
                    satelliteList = dictTypeService.selectDictDataByType("dps_satellite");
                } catch (Exception e2) {
                    logger.error("获取卫星字典失败", e2);
                    satelliteList = new java.util.ArrayList<>();
                }
            }

            try {
                payloadList = selectAllDictDataByType("dps_payload");
                logger.info("从数据库获取载荷字典: {} 条", payloadList != null ? payloadList.size() : 0);
            } catch (Exception e) {
                logger.warn("获取载荷字典失败，尝试使用缓存: {}", e.getMessage());
                try {
                    payloadList = dictTypeService.selectDictDataByType("dps_payload");
                } catch (Exception e2) {
                    logger.error("获取载荷字典失败", e2);
                    payloadList = new java.util.ArrayList<>();
                }
            }

            try {
                levelList = selectAllDictDataByType("dps_level");
                logger.info("从数据库获取级别字典: {} 条", levelList != null ? levelList.size() : 0);
            } catch (Exception e) {
                logger.warn("获取级别字典失败，尝试使用缓存: {}", e.getMessage());
                try {
                    levelList = dictTypeService.selectDictDataByType("dps_level");
                } catch (Exception e2) {
                    logger.error("获取级别字典失败", e2);
                    levelList = new java.util.ArrayList<>();
                }
            }

            try {
                stationList = selectAllDictDataByType("dps_station");
                logger.info("从数据库获取接收站字典: {} 条", stationList != null ? stationList.size() : 0);
            } catch (Exception e) {
                logger.warn("获取接收站字典失败（字典类型可能不存在），尝试使用服务层: {}", e.getMessage());
                try {
                    stationList = dictTypeService.selectDictDataByType("dps_station");
                    if (stationList == null) {
                        stationList = new java.util.ArrayList<>();
                    }
                    logger.info("从服务层获取接收站字典: {} 条", stationList.size());
                } catch (Exception e2) {
                    logger.warn("从服务层获取接收站字典也失败，返回空列表: {}", e2.getMessage());
                    stationList = new java.util.ArrayList<>();
                }
            }

            // 确保不为null
            if (satelliteList == null) {
                satelliteList = new java.util.ArrayList<>();
            }
            if (payloadList == null) {
                payloadList = new java.util.ArrayList<>();
            }
            if (levelList == null) {
                levelList = new java.util.ArrayList<>();
            }
            if (stationList == null) {
                stationList = new java.util.ArrayList<>();
            }

            // 确保所有列表都不为null
            satelliteList = satelliteList != null ? satelliteList : new java.util.ArrayList<>();
            payloadList = payloadList != null ? payloadList : new java.util.ArrayList<>();
            levelList = levelList != null ? levelList : new java.util.ArrayList<>();
            stationList = stationList != null ? stationList : new java.util.ArrayList<>();

            result.put("satellite", satelliteList);
            result.put("payload", payloadList);
            result.put("level", levelList);
            result.put("station", stationList);

            logger.info("获取所有字典数据 - 卫星: {} 条, 载荷: {} 条, 级别: {} 条, 接收站: {} 条",
                    satelliteList.size(), payloadList.size(), levelList.size(), stationList.size());

            return success(result);
        } catch (Exception e) {
            logger.error("获取字典数据失败", e);
            // 即使出错，也返回空字典结构，避免前端报错
            Map<String, Object> result = new HashMap<>();
            result.put("satellite", new java.util.ArrayList<>());
            result.put("payload", new java.util.ArrayList<>());
            result.put("level", new java.util.ArrayList<>());
            result.put("station", new java.util.ArrayList<>());
            return success(result);
        }
    }
}
