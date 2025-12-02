package com.ruoyi.ard.dataretrieval.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import org.apache.ibatis.type.JdbcType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.OffsetDateTime;

/**
 * 数据集实体类
 * 
 * @author project
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("cube_grid_info")
public class Cube {
    
    /**
     * 数据集ID
     */
    @TableId(value = "cube_id", type = IdType.INPUT)
    private String cubeId;
    
    /**
     * 格网ID
     */
    @TableField("grid_id")
    private String gridId;
    
    /**
     * 数据密级
     */
    @TableField("secretlevel")
    private String secretLevel;
    
    /**
     * 数据集描述
     */
    @TableField("description")
    private String description;
    
    /**
     * 省份
     */
    @TableField("province")
    private String province;
    
    /**
     * 城市
     */
    @TableField("city")
    private String city;
    
    /**
     * 县区
     */
    @TableField("county")
    private String county;
    
    /**
     * 城市区域
     */
    @TableField("city_district")
    private String cityDistrict;
    
    /**
     * EPSG编码
     */
    @TableField("epsg")
    private Integer epsg;
    
    /**
     * 边界几何信息 (PostGIS geometry类型)
     */
    @TableField("bbox")
    private String bbox;
    
    /**
     * 格网类型
     */
    @TableField("grid_type")
    private String gridType;
    
    /**
     * 创建机构
     */
    @TableField("organization")
    private String organization;
    
    /**
     * 所属部门
     */
    @TableField("department")
    private String department;
    
    /**
     * 操作人员
     */
    @TableField("operator")
    private String operator;
    
    /**
     * 联系人邮箱
     */
    @TableField("email")
    private String email;
    
    /**
     * 角色
     */
    @TableField("role")
    private String role;
    
    /**
     * 总文件数量
     */
    @TableField("total_files")
    private Integer totalFiles;
    
    /**
     * 原始数据文件数量
     */
    @TableField("original_files")
    private Integer originalFiles;
    
    /**
     * 衍生数据文件数量
     */
    @TableField("derived_files")
    private Integer derivedFiles;
    
    /**
     * 覆盖的季节
     */
    @TableField("seasons_covered")
    private String[] seasonsCovered;
    
    /**
     * 时间跨度
     */
    @TableField("time_span")
    private String timeSpan;
    
    /**
     * 分辨率等级
     */
    @TableField("resolution_level")
    private String resolutionLevel;
    
    /**
     * 创建时间
     */
    @TableField(value = "created", jdbcType = JdbcType.TIMESTAMP_WITH_TIMEZONE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private OffsetDateTime created;
    
    /**
     * 更新时间
     */
    @TableField(value = "updated", jdbcType = JdbcType.TIMESTAMP_WITH_TIMEZONE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private OffsetDateTime updated;
    
    /**
     * 创建者
     */
    @TableField("created_by")
    private String createdBy;
}
