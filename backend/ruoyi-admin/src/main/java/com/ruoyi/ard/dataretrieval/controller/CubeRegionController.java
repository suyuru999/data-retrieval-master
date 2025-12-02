package com.ruoyi.ard.dataretrieval.controller;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.ard.dataretrieval.service.ICountryService;
import com.ruoyi.ard.dataretrieval.service.IProvinceService;
import com.ruoyi.ard.dataretrieval.service.ICityService;
import com.ruoyi.ard.dataretrieval.service.IDistrictService;
import com.ruoyi.ard.dataretrieval.domain.vo.AdminGeometryRequest;
import com.ruoyi.ard.dataretrieval.service.ICountryAdministrativeService;
import com.ruoyi.ard.dataretrieval.service.IProvinceAdministrativeService;
import com.ruoyi.ard.dataretrieval.service.IMunicipalAdministrativeService;
import com.ruoyi.ard.dataretrieval.service.IDistrictAdministrativeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 行政区划Controller
 * 提供国家、省份、城市、区县等行政区划数据查询接口
 * 
 * @author ruoyi
 */
@Api(tags = "行政区划管理")
@Anonymous
@RestController
@RequestMapping("/api/region")
public class CubeRegionController extends BaseController {

    @Autowired
    private ICountryService countryService;

    @Autowired
    private IProvinceService provinceService;

    @Autowired
    private ICityService cityService;

    @Autowired
    private IDistrictService districtService;

    @Autowired
    private ICountryAdministrativeService countryAdministrativeService;

    @Autowired
    private IProvinceAdministrativeService provinceAdministrativeService;

    @Autowired
    private IMunicipalAdministrativeService municipalAdministrativeService;

    @Autowired
    private IDistrictAdministrativeService districtAdministrativeService;

    /**
     * 根据国家代码获取省份列表
     * 行政区数据为公开数据,所有登录用户均可访问
     */
    @ApiOperation("根据国家代码获取省份列表")
    @GetMapping("/provinces")
    public AjaxResult getProvincesByCountry(@ApiParam("国家代码") @RequestParam(value = "countryCode", required = false) String countryCode) {
        try {
            // 如果没有提供 countryCode，返回所有省份（可能需要根据业务调整）
            if (countryCode == null || countryCode.isEmpty()) {
                // 默认使用中国代码（CN），或者返回所有国家下的省份
                countryCode = "CN";
            }
            List<?> provinces = provinceService.selectByParentRegionId(countryCode);
            // 如果返回空列表，记录警告
            if (provinces == null || provinces.isEmpty()) {
                logger.warn("省份列表为空，parentRegionId: {}, 可能province表不存在或未初始化数据，请执行SQL脚本：backend/sql/province_table.sql", countryCode);
            }
            return success(provinces != null ? provinces : new java.util.ArrayList<>());
        } catch (Exception e) {
            logger.error("获取省份列表失败，parentRegionId: {}, 错误: {}", countryCode, e.getMessage());
            // 异常时返回空列表，避免暴露错误信息给前端
            return success(new java.util.ArrayList<>());
        }
    }

    /**
     * 根据省份代码获取城市列表
     * 行政区数据为公开数据,所有登录用户均可访问
     */
    @ApiOperation("根据省份代码获取城市列表")
    @GetMapping("/cities")
    public AjaxResult getCitiesByProvince(@ApiParam("省份代码") @RequestParam(value = "provinceCode", required = false) String provinceCode) {
        try {
            if (provinceCode == null || provinceCode.isEmpty()) {
                return error("省份代码不能为空");
            }
            List<?> cities = cityService.selectByParentRegionId(provinceCode);
            return success(cities);
        } catch (Exception e) {
            logger.error("获取城市列表失败", e);
            return error("获取城市列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据城市代码获取区县列表
     * 行政区数据为公开数据,所有登录用户均可访问
     */
    @ApiOperation("根据城市代码获取区县列表")
    @GetMapping("/districts")
    public AjaxResult getDistrictsByCity(@ApiParam("城市代码") @RequestParam(value = "cityCode", required = false) String cityCode) {
        try {
            if (cityCode == null || cityCode.isEmpty()) {
                return error("城市代码不能为空");
            }
            List<?> districts = districtService.selectByParentRegionId(cityCode);
            return success(districts);
        } catch (Exception e) {
            logger.error("获取区县列表失败", e);
            return error("获取区县列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据类型获取几何数据(GeoJSON)
     * 行政区数据为公开数据,所有登录用户均可访问
     */
    @ApiOperation("根据类型获取几何数据(GeoJSON)")
    @PostMapping("/geometry")
    public AjaxResult getGeometryByType(@RequestBody AdminGeometryRequest request) {
        try {
            if (request == null || request.getType() == null || request.getCode() == null) {
                return error("type 与 code 为必填");
            }
            switch (request.getType()) {
                case 1:
                    return success(countryAdministrativeService.selectByCode(request.getCode()));
                case 2:
                    return success(provinceAdministrativeService.selectByCode(request.getCode()));
                case 3:
                    return success(municipalAdministrativeService.selectByCode(request.getCode()));
                case 4:
                    return success(districtAdministrativeService.selectByCode(request.getCode()));
                default:
                    return error("不支持的行政区类型: " + request.getType());
            }
        } catch (Exception e) {
            logger.error("获取几何数据失败", e);
            return error("获取几何数据失败: " + e.getMessage());
        }
    }
}

