package com.ruoyi.ard.dataretrieval.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.ard.dataretrieval.domain.Country;
import com.ruoyi.ard.dataretrieval.mapper.annotation.MainDataSourceMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
@MainDataSourceMapper
public interface CountryMapper extends BaseMapper<Country> {

    @Select("SELECT \"regionId\", \"parentRegionId\", \"regionName\", \"regionEnName\", \"regionAlias\" FROM country WHERE \"regionId\" = #{regionId}")
    Country selectByRegionId(String regionId);
}



