package com.ruoyi.ard.dataretrieval.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.ard.dataretrieval.domain.Cube;
import com.ruoyi.ard.dataretrieval.mapper.marker.BizDataSourceMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 数据集数据Mapper接口
 * 
 * @author project
 */
@Mapper
public interface CubeMapper extends BaseMapper<Cube>, BizDataSourceMapper {
    
    /**
     * 根据ID查询数据集数据，包含GeoJSON格式的bbox字段
     * 
     * @param cubeId 数据集ID
     * @return 数据集数据
     */
    @Select("SELECT cube_id, grid_id, secretlevel, description, province, city, county, city_district, " +
            "epsg, ST_AsGeoJSON(bbox) as bbox, grid_type, organization, department, operator, email, role, " +
            "total_files, original_files, derived_files, seasons_covered, time_span, resolution_level, " +
            "created, updated, created_by FROM cube_grid_info WHERE cube_id = #{cubeId}")
    Cube selectByIdWithGeoJSON(String cubeId);
}