package com.ruoyi.system.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.system.domain.DpsSatellite;
import com.ruoyi.system.domain.DpsPayload;
import com.ruoyi.system.domain.DpsLevel;
import com.ruoyi.system.domain.DpsStation;
import com.ruoyi.system.mapper.DpsDictMapper;
import com.ruoyi.system.service.IDpsDictService;

/**
 * DPS字典服务实现类
 * 用于同步字典数据到独立表
 * 
 * @author ruoyi
 */
@Service
public class DpsDictServiceImpl implements IDpsDictService
{
    private static final Logger log = LoggerFactory.getLogger(DpsDictServiceImpl.class);

    @Autowired
    private DpsDictMapper dpsDictMapper;

    /**
     * 同步字典数据到独立表（新增）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int syncDictDataToTable(SysDictData dictData)
    {
        try
        {
            String dictType = dictData.getDictType();
            
            if ("dps_satellite".equals(dictType))
            {
                DpsSatellite satellite = convertToSatellite(dictData);
                return dpsDictMapper.insertSatellite(satellite);
            }
            else if ("dps_payload".equals(dictType))
            {
                DpsPayload payload = convertToPayload(dictData);
                return dpsDictMapper.insertPayload(payload);
            }
            else if ("dps_level".equals(dictType))
            {
                DpsLevel level = convertToLevel(dictData);
                return dpsDictMapper.insertLevel(level);
            }
            else if ("dps_station".equals(dictType))
            {
                DpsStation station = convertToStation(dictData);
                return dpsDictMapper.insertStation(station);
            }
            
            return 0;
        }
        catch (Exception e)
        {
            log.error("同步字典数据到独立表失败，字典类型: {}, dictCode: {}", dictData.getDictType(), dictData.getDictCode(), e);
            throw e;
        }
    }

    /**
     * 同步字典数据到独立表（更新）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int syncDictDataUpdate(SysDictData dictData)
    {
        try
        {
            String dictType = dictData.getDictType();
            
            if ("dps_satellite".equals(dictType))
            {
                DpsSatellite satellite = convertToSatellite(dictData);
                return dpsDictMapper.updateSatellite(satellite);
            }
            else if ("dps_payload".equals(dictType))
            {
                DpsPayload payload = convertToPayload(dictData);
                return dpsDictMapper.updatePayload(payload);
            }
            else if ("dps_level".equals(dictType))
            {
                DpsLevel level = convertToLevel(dictData);
                return dpsDictMapper.updateLevel(level);
            }
            else if ("dps_station".equals(dictType))
            {
                DpsStation station = convertToStation(dictData);
                return dpsDictMapper.updateStation(station);
            }
            
            return 0;
        }
        catch (Exception e)
        {
            log.error("同步更新字典数据到独立表失败，字典类型: {}, dictCode: {}", dictData.getDictType(), dictData.getDictCode(), e);
            throw e;
        }
    }

    /**
     * 从独立表删除字典数据
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int syncDictDataDelete(Long dictCode, String dictType)
    {
        try
        {
            if ("dps_satellite".equals(dictType))
            {
                return dpsDictMapper.deleteSatelliteByDictCode(dictCode);
            }
            else if ("dps_payload".equals(dictType))
            {
                return dpsDictMapper.deletePayloadByDictCode(dictCode);
            }
            else if ("dps_level".equals(dictType))
            {
                return dpsDictMapper.deleteLevelByDictCode(dictCode);
            }
            else if ("dps_station".equals(dictType))
            {
                return dpsDictMapper.deleteStationByDictCode(dictCode);
            }
            
            return 0;
        }
        catch (Exception e)
        {
            log.error("从独立表删除字典数据失败，字典类型: {}, dictCode: {}", dictType, dictCode, e);
            throw e;
        }
    }

    /**
     * 转换为卫星字典对象
     */
    private DpsSatellite convertToSatellite(SysDictData dictData)
    {
        DpsSatellite satellite = new DpsSatellite();
        satellite.setDictCode(dictData.getDictCode());
        satellite.setDictSort(dictData.getDictSort());
        satellite.setDictLabel(dictData.getDictLabel());
        satellite.setDictValue(dictData.getDictValue());
        satellite.setStatus(dictData.getStatus());
        satellite.setIsDefault(dictData.getIsDefault());
        satellite.setCreateBy(dictData.getCreateBy());
        satellite.setUpdateBy(dictData.getUpdateBy());
        satellite.setRemark(dictData.getRemark());
        return satellite;
    }

    /**
     * 转换为载荷字典对象
     */
    private DpsPayload convertToPayload(SysDictData dictData)
    {
        DpsPayload payload = new DpsPayload();
        payload.setDictCode(dictData.getDictCode());
        payload.setDictSort(dictData.getDictSort());
        payload.setDictLabel(dictData.getDictLabel());
        payload.setDictValue(dictData.getDictValue());
        payload.setStatus(dictData.getStatus());
        payload.setIsDefault(dictData.getIsDefault());
        payload.setCreateBy(dictData.getCreateBy());
        payload.setUpdateBy(dictData.getUpdateBy());
        payload.setRemark(dictData.getRemark());
        return payload;
    }

    /**
     * 转换为级别字典对象
     */
    private DpsLevel convertToLevel(SysDictData dictData)
    {
        DpsLevel level = new DpsLevel();
        level.setDictCode(dictData.getDictCode());
        level.setDictSort(dictData.getDictSort());
        level.setDictLabel(dictData.getDictLabel());
        level.setDictValue(dictData.getDictValue());
        level.setStatus(dictData.getStatus());
        level.setIsDefault(dictData.getIsDefault());
        level.setCreateBy(dictData.getCreateBy());
        level.setUpdateBy(dictData.getUpdateBy());
        level.setRemark(dictData.getRemark());
        return level;
    }

    /**
     * 转换为接收站字典对象
     */
    private DpsStation convertToStation(SysDictData dictData)
    {
        DpsStation station = new DpsStation();
        station.setDictCode(dictData.getDictCode());
        station.setDictSort(dictData.getDictSort());
        station.setDictLabel(dictData.getDictLabel());
        station.setDictValue(dictData.getDictValue());
        station.setStatus(dictData.getStatus());
        station.setIsDefault(dictData.getIsDefault());
        station.setCreateBy(dictData.getCreateBy());
        station.setUpdateBy(dictData.getUpdateBy());
        station.setRemark(dictData.getRemark());
        return station;
    }
}



