package com.ruoyi.ard.dataretrieval.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.ard.dataretrieval.domain.City;
import com.ruoyi.ard.dataretrieval.mapper.annotation.MainDataSourceMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
@MainDataSourceMapper
public interface CityMapper extends BaseMapper<City> {

    @Select("SELECT \"regionId\", \"parentRegionId\", \"regionName\", \"regionEnName\", \"regionAlias\" FROM city WHERE \"regionId\" = #{regionId}")
    City selectByRegionId(String regionId);

    @Select("SELECT \"regionId\", \"parentRegionId\", \"regionName\", \"regionEnName\", \"regionAlias\" FROM city WHERE \"parentRegionId\" = #{parentRegionId}")
    java.util.List<City> selectByParentRegionId(String parentRegionId);
}


