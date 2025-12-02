package com.ruoyi.web.controller.dps;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.system.mapper.SysDictDataMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DPS字典数据接口
 * 用于数据检索系统的下拉选项
 * 直接使用Mapper避开若依字典缓存机制
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/dps/dict")
public class DpsDictController extends BaseController {

    @Autowired
    private SysDictDataMapper dictDataMapper;

    /**
     * 获取所有DPS相关字典数据（包含禁用状态，便于管理）
     */
    @GetMapping("/all")
    public AjaxResult getAllDicts() {
        Map<String, Object> result = new HashMap<>();
        
        // 获取卫星字典（包含所有状态）
        SysDictData satelliteQuery = new SysDictData();
        satelliteQuery.setDictType("dps_satellite");
        List<SysDictData> satelliteList = dictDataMapper.selectDictDataList(satelliteQuery);
        result.put("satellite", satelliteList != null ? satelliteList : new ArrayList<>());
        
        // 获取载荷字典（包含所有状态）
        SysDictData payloadQuery = new SysDictData();
        payloadQuery.setDictType("dps_payload");
        List<SysDictData> payloadList = dictDataMapper.selectDictDataList(payloadQuery);
        result.put("payload", payloadList != null ? payloadList : new ArrayList<>());
        
        // 获取数据级别字典（包含所有状态）
        SysDictData levelQuery = new SysDictData();
        levelQuery.setDictType("dps_level");
        List<SysDictData> levelList = dictDataMapper.selectDictDataList(levelQuery);
        result.put("level", levelList != null ? levelList : new ArrayList<>());
        
        // 获取接收站字典（包含所有状态）
        SysDictData stationQuery = new SysDictData();
        stationQuery.setDictType("dps_station");
        List<SysDictData> stationList = dictDataMapper.selectDictDataList(stationQuery);
        result.put("station", stationList != null ? stationList : new ArrayList<>());
        
        return success(result);
    }

    /**
     * 获取卫星字典
     */
    @GetMapping("/satellite")
    public AjaxResult getSatellites() {
        List<SysDictData> list = dictDataMapper.selectDictDataByType("dps_satellite");
        return success(list);
    }

    /**
     * 获取载荷字典
     */
    @GetMapping("/payload")
    public AjaxResult getPayloads() {
        List<SysDictData> list = dictDataMapper.selectDictDataByType("dps_payload");
        return success(list);
    }

    /**
     * 获取数据级别字典
     */
    @GetMapping("/level")
    public AjaxResult getLevels() {
        List<SysDictData> list = dictDataMapper.selectDictDataByType("dps_level");
        return success(list);
    }

    /**
     * 获取接收站字典
     */
    @GetMapping("/station")
    public AjaxResult getStations() {
        List<SysDictData> list = dictDataMapper.selectDictDataByType("dps_station");
        return success(list);
    }
}
