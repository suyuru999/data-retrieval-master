package com.ruoyi.ard.dataretrieval.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.ard.dataretrieval.domain.CountryAdministrative;
import com.ruoyi.ard.dataretrieval.mapper.annotation.MainDataSourceMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 国家行政区划Mapper接口
 * 
 * @author ard
 */
@Mapper
@MainDataSourceMapper
public interface CountryAdministrativeMapper extends BaseMapper<CountryAdministrative> {

    /**
     * 根据代码查询行政区划
     */
    @Select("SELECT id, name, code, ST_AsGeoJSON(geom) as geom FROM country_administrative WHERE code = #{code}")
    CountryAdministrative selectByCode(String code);
    /**
     * 根据名称查询行政区划
     */
    @Select("SELECT id, name, code, ST_AsGeoJSON(geom) as geom FROM country_administrative WHERE name = #{name}")
    CountryAdministrative selectByName(String name);

    /**
     * 根据代码模糊查询行政区划列表
     */
    @Select("SELECT id, name, code, ST_AsGeoJSON(geom) as geom FROM country_administrative WHERE code LIKE CONCAT('%', #{code}, '%')")
    List<CountryAdministrative> selectByCodeLike(String code);

    /**
     * 根据名称模糊查询行政区划列表
     */
    @Select("SELECT id, name, code, ST_AsGeoJSON(geom) as geom FROM country_administrative WHERE name LIKE CONCAT('%', #{name}, '%')")
    List<CountryAdministrative> selectByNameLike(String name);
}
