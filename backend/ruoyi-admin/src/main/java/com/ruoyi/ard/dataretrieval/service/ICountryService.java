package com.ruoyi.ard.dataretrieval.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.ard.dataretrieval.domain.Country;

public interface ICountryService extends IService<Country> {
    Country selectByRegionId(String regionId);
}



























