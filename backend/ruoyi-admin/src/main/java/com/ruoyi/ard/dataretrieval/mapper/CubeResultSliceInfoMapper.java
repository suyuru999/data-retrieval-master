package com.ruoyi.ard.dataretrieval.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.ard.dataretrieval.domain.CubeResultSliceInfo;
import com.ruoyi.ard.dataretrieval.mapper.marker.BizDataSourceMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CubeResultSliceInfoMapper extends BaseMapper<CubeResultSliceInfo>, BizDataSourceMapper {
}




