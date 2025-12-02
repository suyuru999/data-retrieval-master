package com.ruoyi.ard.dataretrieval.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.ard.dataretrieval.domain.Province;
import com.ruoyi.ard.dataretrieval.mapper.ProvinceMapper;
import com.ruoyi.ard.dataretrieval.service.IProvinceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.ArrayList;

@Service
public class ProvinceServiceImpl extends ServiceImpl<ProvinceMapper, Province> implements IProvinceService {

    private static final Logger logger = LoggerFactory.getLogger(ProvinceServiceImpl.class);
    
    /**
     * 硬编码的中国省份数据（作为fallback）
     * 当数据库表不存在时使用
     */
    private static final List<Province> DEFAULT_CHINA_PROVINCES = new ArrayList<Province>() {{
        add(createProvince("CN-110000", "CN", "北京市", "Beijing", "北京"));
        add(createProvince("CN-120000", "CN", "天津市", "Tianjin", "天津"));
        add(createProvince("CN-130000", "CN", "河北省", "Hebei", "河北"));
        add(createProvince("CN-140000", "CN", "山西省", "Shanxi", "山西"));
        add(createProvince("CN-150000", "CN", "内蒙古自治区", "Inner Mongolia", "内蒙古"));
        add(createProvince("CN-210000", "CN", "辽宁省", "Liaoning", "辽宁"));
        add(createProvince("CN-220000", "CN", "吉林省", "Jilin", "吉林"));
        add(createProvince("CN-230000", "CN", "黑龙江省", "Heilongjiang", "黑龙江"));
        add(createProvince("CN-310000", "CN", "上海市", "Shanghai", "上海"));
        add(createProvince("CN-320000", "CN", "江苏省", "Jiangsu", "江苏"));
        add(createProvince("CN-330000", "CN", "浙江省", "Zhejiang", "浙江"));
        add(createProvince("CN-340000", "CN", "安徽省", "Anhui", "安徽"));
        add(createProvince("CN-350000", "CN", "福建省", "Fujian", "福建"));
        add(createProvince("CN-360000", "CN", "江西省", "Jiangxi", "江西"));
        add(createProvince("CN-370000", "CN", "山东省", "Shandong", "山东"));
        add(createProvince("CN-410000", "CN", "河南省", "Henan", "河南"));
        add(createProvince("CN-420000", "CN", "湖北省", "Hubei", "湖北"));
        add(createProvince("CN-430000", "CN", "湖南省", "Hunan", "湖南"));
        add(createProvince("CN-440000", "CN", "广东省", "Guangdong", "广东"));
        add(createProvince("CN-450000", "CN", "广西壮族自治区", "Guangxi", "广西"));
        add(createProvince("CN-460000", "CN", "海南省", "Hainan", "海南"));
        add(createProvince("CN-500000", "CN", "重庆市", "Chongqing", "重庆"));
        add(createProvince("CN-510000", "CN", "四川省", "Sichuan", "四川"));
        add(createProvince("CN-520000", "CN", "贵州省", "Guizhou", "贵州"));
        add(createProvince("CN-530000", "CN", "云南省", "Yunnan", "云南"));
        add(createProvince("CN-540000", "CN", "西藏自治区", "Tibet", "西藏"));
        add(createProvince("CN-610000", "CN", "陕西省", "Shaanxi", "陕西"));
        add(createProvince("CN-620000", "CN", "甘肃省", "Gansu", "甘肃"));
        add(createProvince("CN-630000", "CN", "青海省", "Qinghai", "青海"));
        add(createProvince("CN-640000", "CN", "宁夏回族自治区", "Ningxia", "宁夏"));
        add(createProvince("CN-650000", "CN", "新疆维吾尔自治区", "Xinjiang", "新疆"));
        add(createProvince("CN-710000", "CN", "台湾省", "Taiwan", "台湾"));
        add(createProvince("CN-810000", "CN", "香港特别行政区", "Hong Kong", "香港"));
        add(createProvince("CN-820000", "CN", "澳门特别行政区", "Macau", "澳门"));
    }};
    
    /**
     * 创建Province对象的辅助方法
     */
    private static Province createProvince(String regionId, String parentRegionId, String regionName, String regionEnName, String regionAlias) {
        Province province = new Province();
        province.setRegionId(regionId);
        province.setParentRegionId(parentRegionId);
        province.setRegionName(regionName);
        province.setRegionEnName(regionEnName);
        province.setRegionAlias(regionAlias);
        return province;
    }

    @Override
    public Province selectByRegionId(String regionId) {
        try {
            return baseMapper.selectByRegionId(regionId);
        } catch (org.springframework.dao.DataAccessException e) {
            // 如果表不存在，记录错误并返回null
            logger.error("查询省份失败：province表不存在或查询失败，regionId: {}, 错误: {}", regionId, e.getMessage());
            logger.error("请执行SQL脚本创建province表：backend/sql/province_table.sql");
            return null;
        } catch (Exception e) {
            logger.error("查询省份失败，regionId: {}, 错误: {}", regionId, e.getMessage());
            return null;
        }
    }

    @Override
    public List<Province> selectByParentRegionId(String parentRegionId) {
        try {
            List<Province> result = baseMapper.selectByParentRegionId(parentRegionId);
            if (result != null && !result.isEmpty()) {
                return result;
            }
            // 如果查询结果为空，使用fallback数据
            logger.warn("查询省份列表为空，parentRegionId: {}, 使用默认数据", parentRegionId);
            return getDefaultProvinces(parentRegionId);
        } catch (org.springframework.dao.DataAccessException e) {
            // 如果表不存在，使用fallback数据
            logger.warn("查询省份列表失败（province表不存在），parentRegionId: {}, 使用默认数据。错误: {}", parentRegionId, e.getMessage());
            logger.info("提示：请执行SQL脚本创建province表以使用数据库数据：backend/sql/province_table.sql");
            return getDefaultProvinces(parentRegionId);
        } catch (Exception e) {
            logger.warn("查询省份列表失败，parentRegionId: {}, 使用默认数据。错误: {}", parentRegionId, e.getMessage());
            return getDefaultProvinces(parentRegionId);
        }
    }
    
    /**
     * 获取默认省份数据（fallback）
     * 当数据库表不存在或查询失败时使用
     */
    private List<Province> getDefaultProvinces(String parentRegionId) {
        if (parentRegionId == null || parentRegionId.isEmpty() || "CN".equals(parentRegionId) || "CHN".equals(parentRegionId)) {
            // 返回中国所有省份
            return new ArrayList<>(DEFAULT_CHINA_PROVINCES);
        }
        // 其他国家的省份，暂时返回空列表
        return new ArrayList<>();
    }
}


