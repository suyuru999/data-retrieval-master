package com.ruoyi.ard.dataretrieval.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.ard.dataretrieval.domain.District;
import com.ruoyi.ard.dataretrieval.mapper.DistrictMapper;
import com.ruoyi.ard.dataretrieval.service.IDistrictService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DistrictServiceImpl extends ServiceImpl<DistrictMapper, District> implements IDistrictService {

    @Override
    public District selectByRegionId(String regionId) {
        return baseMapper.selectByRegionId(regionId);
    }

    @Override
    public List<District> selectByParentRegionId(String parentRegionId) {
        return baseMapper.selectByParentRegionId(parentRegionId);
    }
}


