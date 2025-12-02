// 地图和行政区相关的通用工具函数
import { Message } from 'element-ui'
import 'ol/ol.css'
import Map from 'ol/Map'
import View from 'ol/View'
import TileLayer from 'ol/layer/Tile'
import TileWMS from 'ol/source/TileWMS'
import XYZ from 'ol/source/XYZ'
import { fromLonLat, toLonLat } from 'ol/proj'
import { getCenter, getSize } from 'ol/extent'
import VectorSource from 'ol/source/Vector'
import VectorLayer from 'ol/layer/Vector'
import Style from 'ol/style/Style'
import Fill from 'ol/style/Fill'
import Stroke from 'ol/style/Stroke'
import GeoJSON from 'ol/format/GeoJSON'
import Feature from 'ol/Feature'
import Polygon from 'ol/geom/Polygon'
import Draw from 'ol/interaction/Draw'
import { Select } from 'ol/interaction'
import { 
  getProvincesByCountry, 
  getCitiesByProvince, 
  getDistrictsByCity,
  getGeometryByType
} from '@/api/cube/data'

// 地图初始化函数
export const initMap = (mapContainerId = 'map') => {
  try {
    // 天地图密钥
    console.log(window.gobalUrl.VUE_APP_URL);
    const TIANDITU_KEY = 'd0410f75d9003668eb2302fda0450f6b';
    
    const center = fromLonLat([114.064839, 22.548857])

    const map = new Map({
      target: mapContainerId,
      layers: [
        // 天地图影像底图
        new TileLayer({
          name: 'tiandituImageLayer',
          visible: true,
          source: new XYZ({
            url: `http://t0.tianditu.gov.cn/img_w/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=img&STYLE=default&TILEMATRIXSET=w&FORMAT=tiles&TILEMATRIX={z}&TILEROW={y}&TILECOL={x}&tk=${TIANDITU_KEY}`,
            crossOrigin: 'anonymous'
          })
        }),
        
        // 天地图影像注记层
        new TileLayer({
          name: 'tiandituImageLabelLayer',
          visible: true,
          source: new XYZ({
            url: `http://t0.tianditu.gov.cn/cia_w/wmts?SERVICE=WMTS&REQUEST=GetTile&VERSION=1.0.0&LAYER=cia&STYLE=default&TILEMATRIXSET=w&FORMAT=tiles&TILEMATRIX={z}&TILEROW={y}&TILECOL={x}&tk=${TIANDITU_KEY}`,
            crossOrigin: 'anonymous'
          })
        }),
        // 可选的业务栅格图层（依赖外部 GeoServer）。如果未配置 WMS_URL，则不加载，避免反复报错。
        ...(window.gobalUrl && window.gobalUrl.WMS_URL
          ? [
        new TileLayer({
            name: 'Export_Output_4',
            visible: true,
            source: new TileWMS({
              url: window.gobalUrl.WMS_URL,
              params: {
                    FORMAT: 'image/png',
                    VERSION: '1.1.0',
                    tiled: true,
                    GRIDSET: window.gobalUrl.GRIDSET,
                    STYLES: '',
                    LAYERS: window.gobalUrl.LAYERS,
                    TRANSPARENT: 'true',
                    TILED: 'true'
              },
              crossOrigin: 'anonymous'
            })
              })
            ]
          : []),
        new VectorLayer({
          name: 'administrativeLayer',
          source: new VectorSource(),
          style: new Style({
            fill: new Fill({
              color: 'transparent'
            }),
            stroke: new Stroke({
              color: '#ff0000',
              width: 2
            })
          })
        })
      ],
      view: new View({
        projection: 'EPSG:3857',
        center: center,
        minZoom: 1,
        zoom: 5,
      }),
      controls: []
    })

   
    return map
  } catch (error) {
    console.error('地图初始化失败:', error)
    Message.error('地图初始化失败，请检查配置')
    return null
  }
}

// 行政区数据加载函数
export const loadProvinces = async (countryCode) => {
  try {
    const response = await getProvincesByCountry(countryCode)
    return response.data || []
  } catch (error) {
    console.error('加载省份数据失败:', error)
    Message.error('加载省份数据失败')
    return []
  }
}

export const loadCities = async (provinceCode) => {
  try {
    const response = await getCitiesByProvince(provinceCode)
    return response.data || []
  } catch (error) {
    console.error('加载城市数据失败:', error)
    Message.error('加载城市数据失败')
    return []
  }
}

export const loadDistricts = async (cityCode) => {
  try {
    const response = await getDistrictsByCity(cityCode)
    return response.data || []
  } catch (error) {
    console.error('加载区县数据失败:', error)
    Message.error('加载区县数据失败')
    return []
  }
}

// 页面级别的行政区数据加载函数（兼容 Vue 2 和 Vue 3）
export const loadProvincesForPage = async (countryCode, provinceOptions, loading) => {
  try {
    loading.province = true
    const response = await getProvincesByCountry(countryCode)
    console.log('加载省份API响应:', response)
    
    // 处理后端返回的数据结构：response.data.code === 200, response.data.data 是实际数据
    let provincesData = []
    if (response && response.data) {
      if (response.data.code === 200) {
        provincesData = response.data.data || []
      } else {
        // 如果code不是200，可能直接返回了数组数据
        provincesData = Array.isArray(response.data) ? response.data : []
      }
    } else if (Array.isArray(response)) {
      provincesData = response
    }
    
    console.log('解析后的省份数据:', provincesData)
    const mappedData = provincesData.map(item => ({ 
      value: item.regionId, 
      label: item.regionName, 
      code: item.regionId 
    }))
    
    // 兼容 Vue 2 和 Vue 3：如果传入的是 ref，使用 .value，否则直接赋值
    if (provinceOptions && typeof provinceOptions === 'object' && 'value' in provinceOptions) {
      provinceOptions.value = mappedData
      console.log('省份选项:', provinceOptions.value)
    } else {
      // Vue 2 模式：直接赋值到数组
      provinceOptions.splice(0, provinceOptions.length, ...mappedData)
      console.log('省份选项:', provinceOptions)
    }
  } catch (error) {
    console.error('加载省份失败:', error)
    Message.error('加载省份数据失败: ' + (error.message || '未知错误'))
  } finally {
    loading.province = false
  }
}

export const loadCitiesForPage = async (provinceCode, cityOptions, loading) => {
  try {
    loading.city = true
    const response = await getCitiesByProvince(provinceCode)
    console.log('加载城市API响应:', response)
    
    // 处理后端返回的数据结构
    let citiesData = []
    if (response && response.data) {
      if (response.data.code === 200) {
        citiesData = response.data.data || []
      } else {
        citiesData = Array.isArray(response.data) ? response.data : []
      }
    } else if (Array.isArray(response)) {
      citiesData = response
    }
    
    console.log('解析后的城市数据:', citiesData)
    const mappedData = citiesData.map(item => ({ 
      value: item.regionId, 
      label: item.regionName, 
      code: item.regionId 
    }))
    
    // 兼容 Vue 2 和 Vue 3
    if (cityOptions && typeof cityOptions === 'object' && 'value' in cityOptions) {
      cityOptions.value = mappedData
    } else {
      // Vue 2 模式：直接赋值到数组
      cityOptions.splice(0, cityOptions.length, ...mappedData)
    }
  } catch (error) {
    console.error('加载城市失败:', error)
    Message.error('加载城市数据失败: ' + (error.message || '未知错误'))
  } finally {
    loading.city = false
  }
}

export const loadDistrictsForPage = async (cityCode, districtOptions, loading) => {
  try {
    loading.district = true
    const response = await getDistrictsByCity(cityCode)
    console.log('加载区县API响应:', response)
    
    // 处理后端返回的数据结构
    let districtsData = []
    if (response && response.data) {
      if (response.data.code === 200) {
        districtsData = response.data.data || []
      } else {
        districtsData = Array.isArray(response.data) ? response.data : []
      }
    } else if (Array.isArray(response)) {
      districtsData = response
    }
    
    console.log('解析后的区县数据:', districtsData)
    const mappedData = districtsData.map(item => ({ 
      value: item.regionId, 
      label: item.regionName, 
      code: item.regionId 
    }))
    
    // 兼容 Vue 2 和 Vue 3
    if (districtOptions && typeof districtOptions === 'object' && 'value' in districtOptions) {
      districtOptions.value = mappedData
    } else {
      // Vue 2 模式：直接赋值到数组
      districtOptions.splice(0, districtOptions.length, ...mappedData)
    }
  } catch (error) {
    console.error('加载区县失败:', error)
    Message.error('加载区县数据失败: ' + (error.message || '未知错误'))
  } finally {
    loading.district = false
  }
}

// 通用行政区变化处理函数（与TifSearch.vue一致）
export const handleRegionChange = async (level, code, regionForm, options, loading) => {
  const levelConfig = {
    country: {
      type: 1,
      loadData: (code) => loadProvincesForPage(code, options.provinceOptions, loading),
      clearFields: ['province', 'city', 'district'],
      clearOptions: ['cityOptions', 'districtOptions']
    },
    province: {
      type: 2,
      loadData: (code) => loadCitiesForPage(code, options.cityOptions, loading),
      clearFields: ['city', 'district'],
      clearOptions: ['districtOptions']
    },
    city: {
      type: 3,
      loadData: (code) => loadDistrictsForPage(code, options.districtOptions, loading),
      clearFields: ['district'],
      clearOptions: []
    },
    district: {
      type: 4,
      loadData: null,
      clearFields: [],
      clearOptions: []
    }
  }

  const config = levelConfig[level]
  if (!config) return

  // 清空下级选择
  config.clearFields.forEach(field => {
    regionForm[field] = ''
  })
  config.clearOptions.forEach(optionKey => {
    options[optionKey] = []
  })

  // 加载下级数据
  if (code && config.loadData) {
    console.log(`请求该行政区的GeoJSON（type=${config.type}）`)
    await config.loadData(code)
  }
}

// 添加GeoJSON到地图
export const addGeoJSONToMap = (map, geoJsonData, layerName = 'regionLayer', style = null) => {
  if (!map || !geoJsonData) {
    console.warn('addGeoJSONToMap: map 或 geoJsonData 为空')
    return
  }

  // 验证 GeoJSON 数据格式
  if (typeof geoJsonData !== 'object') {
    console.error('addGeoJSONToMap: geoJsonData 不是有效的对象', geoJsonData)
    Message.error('GeoJSON 数据格式错误')
    return
  }

  let actualGeoJsonData = geoJsonData

  // 检查是否是后端返回的数据结构（包含 geom 字段）
  if (geoJsonData.geom && typeof geoJsonData.geom === 'string') {
    try {
      actualGeoJsonData = JSON.parse(geoJsonData.geom)
      console.log('解析 geom 字段成功:', actualGeoJsonData)
    } catch (parseError) {
      console.error('addGeoJSONToMap: 解析 geom 字段失败', parseError)
      Message.error('GeoJSON 数据解析失败')
      return
    }
    }

  // 检查是否是有效的 GeoJSON 结构
  if (!actualGeoJsonData.type) {
    console.error('addGeoJSONToMap: 不是有效的 GeoJSON 格式', actualGeoJsonData)
    Message.error('GeoJSON 数据缺少 type 字段')
    return
  }

  // 对于 MultiPolygon 类型，检查 coordinates 是否存在
  if (actualGeoJsonData.type === 'MultiPolygon') {
    if (!actualGeoJsonData.coordinates || !Array.isArray(actualGeoJsonData.coordinates)) {
      console.error('addGeoJSONToMap: MultiPolygon 缺少 coordinates 字段', actualGeoJsonData)
      Message.error('GeoJSON MultiPolygon 数据格式错误')
      return
    }
  }

  // 对于 FeatureCollection 类型，检查 features 数组
  if (actualGeoJsonData.type === 'FeatureCollection') {
    if (!actualGeoJsonData.features || !Array.isArray(actualGeoJsonData.features) || actualGeoJsonData.features.length === 0) {
      console.warn('addGeoJSONToMap: FeatureCollection features 数组为空', actualGeoJsonData)
      Message.warning('该区域暂无边界数据')
      return
    }
  }

  // 移除已存在的图层
  const existingLayers = map.getLayers().getArray()
  existingLayers.forEach(layer => {
    if (layer.get('name') === layerName) {
      map.removeLayer(layer)
    }
  })

  // 创建默认样式
  const defaultStyle = style || new Style({
    fill: new Fill({
      color: 'transparent'
    }),
    stroke: new Stroke({
      color: '#007bff',
      width: 2
    })
  })

  try {
    // 创建向量源
    const vectorSource = new VectorSource({
      features: new GeoJSON().readFeatures(actualGeoJsonData, {
        dataProjection: 'EPSG:4326',
        featureProjection: 'EPSG:3857'
      })
    })
    console.log('defaultStyle', defaultStyle)
    // 创建向量图层
    const vectorLayer = new VectorLayer({
      source: vectorSource,
      name: layerName,
      style: defaultStyle
    })

    // 添加到地图
    map.addLayer(vectorLayer)

    // 缩放到图层范围
    const extent = vectorSource.getExtent()
    map.getView().fit(extent, {
      padding: [50, 50, 50, 50],
      duration: 1000
    })

    return vectorLayer
  } catch (error) {
    console.error('addGeoJSONToMap: 处理 GeoJSON 数据时发生错误', error)
    Message.error('加载地图边界数据失败: ' + error.message)
    return null
  }
}

// 根据行政区类型获取几何数据并添加到地图
export const loadAndDisplayRegion = async (map, regionType, regionCode, regionName) => {
  try {
    console.log(`正在加载区域几何数据: type=${regionType}, code=${regionCode}, name=${regionName}`)
    
    // 先清除之前的行政区边界图层
    clearRegionLayers(map)
    
    const response = await getGeometryByType({ 
      type: regionType, 
      name: regionName,
      code: regionCode
    })
    
    console.log('API 响应:', response)
    
    if (!response) {
      console.error('API 响应为空')
      Message.error('获取区域数据失败：服务器无响应')
      return
    }
    
    // 处理后端返回的数据结构
    let geoJsonData = null
    if (response && response.data) {
      if (response.data.code === 200) {
        geoJsonData = response.data.data
      } else {
        // 如果code不是200，可能直接返回了数据
        geoJsonData = response.data
      }
    } else {
      geoJsonData = response
    }
    
    if (!geoJsonData) {
      console.error('API 响应中没有几何数据:', response)
      Message.warning(`该区域(${regionName})暂无边界数据`)
      return
    }
    
    const layerName = `region_${regionCode}`
    
    // 创建自定义样式
    const regionStyle = new Style({
      fill: new Fill({
        color: 'rgba(255, 193, 7, 0.2)'
      }),
      stroke: new Stroke({
        color: '#ffc107',
        width: 2
      })
    })

    const result = addGeoJSONToMap(map, geoJsonData, layerName, regionStyle)
    if (result) {
      Message.success(`已加载${regionName}边界`)
    }
  } catch (error) {
    console.error('加载区域几何数据失败:', error)
    Message.error(`加载区域边界失败: ${error.message || '未知错误'}`)
  }
}

// 构建查询参数的通用函数（GeoJSON格式）
export const buildSearchParams = (timeRange, filters = {}, boundary = null, page = {}) => {
  const currentPage = page.current ?? page.page ?? page.pageNum ?? 1
  const size = page.size ?? page.pageSize ?? page.limit ?? 25
  // 构建 GeoJSON Feature 格式的查询参数
  const feature = {
    type: 'Feature',
    properties: {
      // 时间范围
      beginTime: timeRange.dateRange?.[0] || '',
      endTime: timeRange.dateRange?.[1] || '',
      
      // 其他过滤条件
      ...filters,
      
      // 分页信息
      pageNum: currentPage,
      pageSize: size
    },
    // 边界信息 - 标准的 GeoJSON Geometry 格式（Polygon 或 null）
    geometry: boundary || null
  }
  feature.currentPage = currentPage
  feature.pageSize = size
  
  return feature
}

// 验证查询参数的通用函数
export const validateSearchParams = (timeRange, boundary = null) => {
  const errors = []
  
  // 检查时间范围
  if (timeRange.dateRange && timeRange.dateRange.length === 2) {
    const [start, end] = timeRange.dateRange
    if (start && end && new Date(start) > new Date(end)) {
      errors.push('开始时间不能晚于结束时间')
    }
  }
  
  return { isValid: errors.length === 0, errors }
}

// 行政区选择变化时显示GeoJSON的通用函数
export const handleRegionChangeWithMap = async (level, code, regionForm, options, loading, map) => {
  // 先执行原有的行政区变化处理（这会加载下级数据）
  await handleRegionChange(level, code, regionForm, options, loading)
  
  // 如果有地图且选择了行政区，则显示对应的GeoJSON
  if (map && code) {
    const regionTypeMap = {
      country: 1,
      province: 2,
      city: 3,
      district: 4
    }
    
    const regionType = regionTypeMap[level]
    if (regionType) {
      // 获取行政区名称
      // 注意：对于省份，名称应该从已经加载的省份列表中获取
      // 对于城市，名称需要从刚加载的城市列表中获取
      // 等待一下，确保选项列表已经更新（特别是对于城市和区县）
      if (level === 'city' || level === 'district') {
        await new Promise(resolve => setTimeout(resolve, 50))
      }
      
      const regionName = getRegionName(level, code, options)
      console.log(`获取到的行政区名称: level=${level}, code=${code}, name=${regionName}`)
      
      if (regionName) {
        await loadAndDisplayRegion(map, regionType, code, regionName)
      } else {
        console.warn(`未能获取到行政区名称: level=${level}, code=${code}，将使用code作为名称`)
        // 即使没有名称，也尝试加载边界（使用code作为名称）
        await loadAndDisplayRegion(map, regionType, code, code)
      }
    }
  }
}

// 简化的行政区变化处理函数（与TifSearch.vue一致）
export const handleRegionChangeSimple = async (level, code) => {
  const levelConfig = {
    country: {
      type: 1,
      loadData: (code) => loadProvincesForPage(code, provinceOptions, loading),
      clearFields: ['province', 'city', 'district'],
      clearOptions: ['cityOptions', 'districtOptions']
    },
    province: {
      type: 2,
      loadData: (code) => loadCitiesForPage(code, cityOptions, loading),
      clearFields: ['city', 'district'],
      clearOptions: ['districtOptions']
    },
    city: {
      type: 3,
      loadData: (code) => loadDistrictsForPage(code, districtOptions, loading),
      clearFields: ['district'],
      clearOptions: []
    },
    district: {
      type: 4,
      loadData: null,
      clearFields: [],
      clearOptions: []
    }
  }

  const config = levelConfig[level]
  if (!config) return

  // 清空下级选择
  config.clearFields.forEach(field => {
    regionForm[field] = ''
  })
  config.clearOptions.forEach(optionKey => {
    eval(`${optionKey}.value = []`)
  })

  // 加载下级数据
  if (code && config.loadData) {
    console.log(`请求该行政区的GeoJSON（type=${config.type}）`)
    await config.loadData(code)
  }
}

// 获取行政区名称的辅助函数
const getRegionName = (level, code, options) => {
  if (!code) return ''
  
  switch (level) {
    case 'country':
      return '中华人民共和国'
    case 'province':
      // 确保 provinceOptions 是数组
      const provinceOptions = Array.isArray(options.provinceOptions) 
        ? options.provinceOptions 
        : (options.provinceOptions?.value || [])
      const province = provinceOptions.find(item => item.value === code)
      return province?.label || province?.regionName || ''
    case 'city':
      // 确保 cityOptions 是数组
      const cityOptions = Array.isArray(options.cityOptions) 
        ? options.cityOptions 
        : (options.cityOptions?.value || [])
      const city = cityOptions.find(item => item.value === code)
      return city?.label || city?.regionName || ''
    case 'district':
      // 确保 districtOptions 是数组
      const districtOptions = Array.isArray(options.districtOptions) 
        ? options.districtOptions 
        : (options.districtOptions?.value || [])
      const district = districtOptions.find(item => item.value === code)
      return district?.label || district?.regionName || ''
    default:
      return ''
  }
}

// 清除地图上所有行政区图层的函数
export const clearRegionLayers = (map) => {
  if (!map) return
  
  const layers = map.getLayers().getArray()
  layers.forEach(layer => {
    const layerName = layer.get('name')
    if (layerName && layerName.startsWith('region_')) {
      map.removeLayer(layer)
    }
  })
}

// 重置行政区选择和地图显示的函数
export const resetRegionSelection = (regionForm, options, map) => {
  // 重置表单
  regionForm.country = ''
  regionForm.province = ''
  regionForm.city = ''
  regionForm.district = ''
  
  // 清空选项
  options.provinceOptions = []
  options.cityOptions = []
  options.districtOptions = []
  
  // 清除地图上的行政区图层
  clearRegionLayers(map)
    
  Message.success('已重置行政区选择')
}

// ==================== 边界图层管理函数 ====================

/**
 * 清除地图上所有边界要素（包括行政区边界和自定义绘制的）
 * @param {Map} map - OpenLayers地图实例
 * @param {Object} regionForm - 行政区表单对象
 */
export const clearAllBoundaries = (map, regionForm = null) => {
  if (!map) return
  
  // 清除所有边界相关的图层（但保留administrativeLayer图层）
  const layers = map.getLayers()
  
  // 使用倒序遍历，避免在循环中修改集合导致的问题
  for (let i = layers.getLength() - 1; i >= 0; i--) {
    const layer = layers.item(i)
    if (layer && typeof layer.get === 'function') {
      const layerName = layer.get('name')
      if (layerName === 'shpBoundary' || 
          layerName === 'drawnBoundary' || 
          (layerName && layerName.startsWith('region_'))) {
        map.removeLayer(layer)
      }
    }
  }
  
  // 清除administrativeLayer中的GeoJSON数据（但保留图层）
  const administrativeLayer = map.getLayers().getArray().find(layer => layer.get('name') === 'administrativeLayer')
  if (administrativeLayer) {
    const source = administrativeLayer.getSource()
    source.clear()
  }
  
  // 如果提供了regionForm，清空行政区选择器的值
  if (regionForm) {
    regionForm.country = ''
    regionForm.province = ''
    regionForm.city = ''
    regionForm.district = ''
    regionForm.currentLevel = null
    regionForm.currentCode = null
    regionForm.currentName = null
    regionForm.currentType = null
  }
  
  console.log('已清除地图上所有边界要素和行政区选择')
}

/**
 * 清除所有检索结果的边界
 * @param {Map} map - OpenLayers地图实例
 * @param {Map} resultBoundaries - 结果边界管理Map
 */
export const clearAllResultBoundaries = (map, resultBoundaries = null) => {
  if (!map) return
  
  // 先清除结果边界管理Map
  if (resultBoundaries && typeof resultBoundaries.clear === 'function') {
    resultBoundaries.clear()
  } else if (resultBoundaries) {
    // 如果clear方法不存在，清空所有属性
    if (typeof resultBoundaries.delete === 'function') {
      // 如果是Map对象，清空所有条目
      resultBoundaries.forEach((value, key) => {
        resultBoundaries.delete(key)
      })
    } else {
      // 如果是普通对象，清空所有属性
      Object.keys(resultBoundaries).forEach(key => {
        delete resultBoundaries[key]
      })
    }
  }
  
  // 清除地图上的所有结果边界图层
  const layers = map.getLayers()
  let removedCount = 0
  
  // 使用倒序遍历，避免在循环中修改集合导致的问题
  for (let i = layers.getLength() - 1; i >= 0; i--) {
    const layer = layers.item(i)
    if (layer && typeof layer.get === 'function') {
      const layerName = layer.get('name')
      if (layerName && layerName.startsWith('resultBoundary_')) {
        console.log('准备移除结果边界图层:', layerName)
        
        // 立即清理源数据，减少内存占用
        try {
          const source = layer.getSource()
          if (source && source.clear) {
            source.clear()
          }
        } catch (error) {
          console.warn('清理源数据时出错:', error)
        }
        
        map.removeLayer(layer)
        removedCount++
      }
    }
  }
  
  console.log('已清除所有检索结果边界，共移除', removedCount, '个图层')
}

/**
 * 清除所有交互（Select和Draw）
 * @param {Map} map - OpenLayers地图实例
 */
export const clearAllInteractions = (map) => {
  if (!map) return
  
  const interactions = map.getInteractions()
  interactions.forEach(interaction => {
    if (interaction instanceof Select || interaction instanceof Draw) {
      map.removeInteraction(interaction)
    }
  })
}

/**
 * 设置地图选择模式（方框或多边形）
 * @param {Map} map - OpenLayers地图实例
 * @param {string} mode - 选择模式：'box' 或 'polygon'
 * @param {Function} onDrawEnd - 绘制完成回调函数
 * @param {Object} boundaryRef - 边界引用对象
 */
export const setSelectionMode = (map, mode, onDrawEnd, boundaryRef) => {
  if (!map) return
  
  // 清除之前的交互
  clearAllInteractions(map)
  
  if (mode === 'box') {
    // 方框选择模式 - 实现真正的矩形绘制
    console.log('启动方框绘制模式')

    // 创建向量源来存储绘制的矩形
    const source = new VectorSource()
    const layer = new VectorLayer({
      source: source,
      name: 'drawnBoundary',
      style: new Style({
        fill: new Fill({ color: 'rgba(255, 0, 0, 0.2)' }),
        stroke: new Stroke({ color: '#ff0000', width: 2 })
      })
    })

    // 添加图层到地图
    map.addLayer(layer)

    let startPoint = null
    let currentFeature = null
    let isDrawing = false

    // 鼠标移动事件 - 更新矩形
    const handlePointerMove = (event) => {
      if (!isDrawing || !startPoint || !currentFeature) return

      const currentPoint = event.coordinate

      // 计算矩形的范围（平行于坐标轴）
      const extent = [
        Math.min(startPoint[0], currentPoint[0]),
        Math.min(startPoint[1], currentPoint[1]),
        Math.max(startPoint[0], currentPoint[0]),
        Math.max(startPoint[1], currentPoint[1])
      ]

      // 更新几何图形
      const geometry = new Polygon([[
        [extent[0], extent[1]],
        [extent[2], extent[1]],
        [extent[2], extent[3]],
        [extent[0], extent[3]],
        [extent[0], extent[1]]
      ]])
      currentFeature.setGeometry(geometry)
    }

    // 鼠标单击事件 - 完成绘制
    const handlePointerDown = (event) => {
      if (event.dragging) return

      if (!isDrawing) {
        // 第一次点击 - 开始绘制
        isDrawing = true
        startPoint = event.coordinate

        // 创建临时矩形要素
        const extent = [startPoint[0], startPoint[1], startPoint[0], startPoint[1]]
        const geometry = new Polygon([[
          [extent[0], extent[1]],
          [extent[2], extent[1]],
          [extent[2], extent[3]],
          [extent[0], extent[3]],
          [extent[0], extent[1]]
        ]])
        currentFeature = new Feature(geometry)
        source.addFeature(currentFeature)
      } else {
        // 第二次点击 - 完成绘制
        isDrawing = false

        // 获取最终矩形
        const geometry = currentFeature.getGeometry()
        const extent = geometry.getExtent()

        console.log('矩形选择范围:', extent)

        // 将坐标转换为经纬度
        const coordinates = geometry.getCoordinates()
        const lonLatCoordinates = coordinates.map(ring => 
          ring.map(coord => toLonLat(coord))
        )
        
        // 创建经纬度几何体
        const lonLatGeometry = new Polygon(lonLatCoordinates)
        
        // 保存绘制的边界到Boundary变量中
        if (boundaryRef) {
          boundaryRef.value = {
            type: 'drawn_box',
            geometry: {
              geom: JSON.stringify({
                type: 'Polygon',
                coordinates: lonLatCoordinates
              })
            },
            coordinates: JSON.stringify(lonLatCoordinates),
            source: 'box_draw',
            extent: extent,
            feature: currentFeature
          }
        }
        
        Message.success('已绘制矩形区域')

        // 重置状态
        startPoint = null
        currentFeature = null

        // 移除事件监听器
        map.un('pointerdown', handlePointerDown)
        map.un('pointermove', handlePointerMove)

        // 调用绘制完成回调
        if (onDrawEnd) {
          onDrawEnd(boundaryRef?.value)
        }
      }
    }

    // 添加事件监听器
    map.on('pointerdown', handlePointerDown)
    map.on('pointermove', handlePointerMove)

  } else if (mode === 'polygon') {
    // 多边形选择模式
    console.log('启动多边形绘制模式')
    
    const vectorSource = new VectorSource()
    const draw = new Draw({
      source: vectorSource,
      type: 'Polygon',
      style: new Style({
        fill: new Fill({ color: 'rgba(0, 255, 0, 0.2)' }),
        stroke: new Stroke({ color: '#00ff00', width: 2 })
      })
    })

    // 监听绘制完成事件
    draw.on('drawend', (event) => {
      const feature = event.feature
      const geometry = feature.getGeometry()
      const coordinates = geometry.getCoordinates()
      console.log('多边形选择范围:', coordinates)

      // 将坐标转换为经纬度
      const lonLatCoordinates = coordinates.map(ring => 
        ring.map(coord => toLonLat(coord))
      )
      
      // 创建经纬度几何体
      const lonLatGeometry = new Polygon(lonLatCoordinates)
      
      // 保存绘制的边界到Boundary变量中
      if (boundaryRef) {
        boundaryRef.value = {
          type: 'drawn_polygon',
          geometry: {
            geom: JSON.stringify({
              type: 'Polygon',
              coordinates: lonLatCoordinates
            })
          },
          coordinates: JSON.stringify(lonLatCoordinates),
          source: 'polygon_draw',
          feature: feature
        }
      }
      
      Message.success('已绘制多边形区域')
      
      // 调用绘制完成回调
      if (onDrawEnd) {
        onDrawEnd(boundaryRef?.value)
      }
    })
    
    const vectorLayer = new VectorLayer({
      source: vectorSource,
      name: 'drawnBoundary',
      style: new Style({
        fill: new Fill({ color: 'rgba(0, 255, 0, 0.2)' }),
        stroke: new Stroke({ color: '#00ff00', width: 2 })
      })
    })
    
    // 将矢量图层添加到地图
    map.addLayer(vectorLayer)
    map.addInteraction(draw)
  }
}

/**
 * 添加检索结果边界到地图
 * @param {Map} map - OpenLayers地图实例
 * @param {string} resultId - 结果ID
 * @param {Object} geoJson - GeoJSON数据
 * @param {Object} rowData - 行数据
 * @param {Map} resultBoundaries - 结果边界管理Map
 */
export const addResultBoundaryToMap = (map, resultId, geoJson, rowData, resultBoundaries) => {
  if (!map || !geoJson) return
  
  try {
    // 创建向量源，使用与行政区边界相同的坐标投影
    const vectorSource = new VectorSource({
      features: new GeoJSON().readFeatures(geoJson, {
        dataProjection: 'EPSG:4326',
        featureProjection: 'EPSG:3857'
      })
    })
    
    // 为每个feature添加立方体数据
    vectorSource.getFeatures().forEach(feature => {
      feature.set('cubeData', rowData)
      feature.set('resultId', resultId)
    })
    
    // 创建向量图层
    const vectorLayer = new VectorLayer({
      source: vectorSource,
      name: `resultBoundary_${resultId}`,
      style: new Style({
        fill: new Fill({
          color: 'rgba(0, 0, 255, 0.2)'
        }),
        stroke: new Stroke({
          color: 'blue',
          width: 2
        })
      })
    })
    
    // 添加悬停效果
    vectorLayer.on('pointermove', (event) => {
      const feature = map.forEachFeatureAtPixel(event.pixel, (feature) => {
        return feature
      })
      
      if (feature) {
        map.getTargetElement().style.cursor = 'pointer'
        // 高亮显示
        vectorLayer.setStyle(new Style({
          fill: new Fill({
            color: 'rgba(0, 0, 255, 0.4)'
          }),
          stroke: new Stroke({
            color: 'darkblue',
            width: 3
          })
        }))
      } else {
        map.getTargetElement().style.cursor = ''
        // 恢复默认样式
        vectorLayer.setStyle(new Style({
          fill: new Fill({
            color: 'rgba(0, 0, 255, 0.2)'
          }),
          stroke: new Stroke({
            color: 'blue',
            width: 2
          })
        }))
      }
    })
    
    // 添加到地图
    map.addLayer(vectorLayer)
    
    // 存储到结果边界管理Map中
    if (resultBoundaries) {
      resultBoundaries.set(resultId, {
        layer: vectorLayer,
        data: rowData,
        source: vectorSource
      })
    }
    
    console.log(`已添加结果边界: ${resultId}`)
    
  } catch (error) {
    console.error('添加结果边界到地图失败:', error)
    throw error
  }
} 

/**
 * 自动显示所有检索结果的边界
 * @param {Map} map - OpenLayers地图实例
 * @param {Array} results - 检索结果数组
 * @param {Map} resultBoundaries - 结果边界管理Map
 * @param {Function} onCubeSelect - 立方体选择回调函数
 */
export const displayAllResultBoundaries = (map, results, resultBoundaries, onCubeSelect = null) => {
  console.log('=== displayAllResultBoundaries 开始 ===')
  console.log('地图实例:', !!map)
  console.log('结果数量:', results?.length || 0)
  console.log('resultBoundaries类型:', typeof resultBoundaries)
  console.log('resultBoundaries是否为Map:', resultBoundaries instanceof Map)
  console.log('resultBoundaries值:', resultBoundaries)
  
  if (!map || !results || results.length === 0) {
    console.log('条件不满足，退出函数')
    return
  }
  
  // 确保 resultBoundaries 是 Map 对象
  if (!resultBoundaries) {
    console.warn('resultBoundaries 参数为空，创建新的 Map')
    resultBoundaries = new Map()
  }
  
  // 如果 resultBoundaries 不是 Map，尝试转换
  if (!(resultBoundaries instanceof Map)) {
    console.warn('resultBoundaries 不是 Map 对象，实际类型:', typeof resultBoundaries, '，尝试转换')
    
    // 如果是 Vue ref 对象（有 value 属性），提取 value
    if (resultBoundaries && typeof resultBoundaries === 'object' && 'value' in resultBoundaries) {
      resultBoundaries = resultBoundaries.value
      console.log('从 ref 对象中提取 value，新类型:', typeof resultBoundaries, '是否为Map:', resultBoundaries instanceof Map)
    }
    
    // 如果仍然不是 Map，尝试从普通对象创建 Map
    if (!(resultBoundaries instanceof Map)) {
      if (resultBoundaries && typeof resultBoundaries === 'object') {
        console.log('将普通对象转换为 Map')
        const newMap = new Map()
        // 如果是普通对象，将其键值对添加到 Map 中
        if (typeof resultBoundaries.forEach === 'function') {
          // 如果对象有 forEach 方法（可能是类 Map 对象），尝试遍历
          try {
            resultBoundaries.forEach((value, key) => {
              newMap.set(key, value)
            })
          } catch (e) {
            console.warn('遍历对象失败，使用 Object.keys:', e)
            Object.keys(resultBoundaries).forEach(key => {
              newMap.set(key, resultBoundaries[key])
            })
          }
        } else {
          // 普通对象，使用 Object.keys
          Object.keys(resultBoundaries).forEach(key => {
            newMap.set(key, resultBoundaries[key])
          })
        }
        resultBoundaries = newMap
        console.log('转换完成，新 Map 大小:', resultBoundaries.size)
      } else {
        console.error('无法将 resultBoundaries 转换为 Map，创建新的空 Map')
        resultBoundaries = new Map()
      }
    }
  }
  
  // 清除之前的结果边界
  clearAllResultBoundaries(map, resultBoundaries)
  
  let hasValidBoundaries = false
  let processedCount = 0
  
  results.forEach((result, index) => {
    // 使用 cubeId 或 gridId 作为 resultId（因为 id 可能是 undefined）
    const resultId = result.id || result.cubeId || result.gridId
    console.log(`处理结果 ${index + 1}:`, {
      id: result.id,
      cubeId: result.cubeId,
      gridId: result.gridId,
      resultId: resultId,
      hasBoundary: !!result.boundary,
      boundaryType: typeof result.boundary
    })
    
    if (result.boundary) {
      try {
        const geoJson = processBoundaryData(result.boundary)
        console.log(`结果 ${resultId} 处理后的GeoJSON:`, geoJson)
        
        if (geoJson) {
          addResultBoundaryToMap(map, resultId, geoJson, result, resultBoundaries)
          hasValidBoundaries = true
          processedCount++
          console.log(`成功添加边界: ${resultId}`)
        } else {
          console.warn(`结果 ${resultId} 的边界数据无效`)
        }
      } catch (error) {
        console.error(`处理结果 ${resultId} 边界失败:`, error)
      }
    } else {
      console.warn(`结果 ${resultId} 没有边界数据`)
    }
  })
  
  console.log(`处理完成: 成功处理 ${processedCount} 个边界`)
  console.log('resultBoundaries最终大小:', resultBoundaries?.size || 0)
  
  // 设置立方体边界点击事件
  setupCubeBoundaryClickHandler(map, onCubeSelect)
  
  if (hasValidBoundaries) {
    Message.success(`已自动显示 ${processedCount} 个检索结果的边界`)
    
    // 自动缩放到所有结果的边界区域
    fitMapToResultBoundaries(map, resultBoundaries)
  } else {
    console.warn('没有有效的边界数据被处理')
  }
  
  console.log('=== displayAllResultBoundaries 结束 ===')
}

/**
 * 设置立方体边界点击事件处理器
 * @param {Map} map - OpenLayers地图实例
 * @param {Function} onCubeSelect - 立方体选择回调函数
 */
export const setupCubeBoundaryClickHandler = (map, onCubeSelect = null) => {
  if (!map) return
  
  // 移除之前的点击处理器
  const existingInteractions = map.getInteractions().getArray()
  existingInteractions.forEach(interaction => {
    if (interaction.get('name') === 'cubeBoundaryClick') {
      map.removeInteraction(interaction)
    }
  })
  
  // 创建选择交互
  const selectInteraction = new Select({
    name: 'cubeBoundaryClick',
    layers: (layer) => {
      return layer.get('name') && layer.get('name').startsWith('resultBoundary_')
    },
    style: new Style({
      fill: new Fill({
        color: 'rgba(255, 0, 0, 0.3)'
      }),
      stroke: new Stroke({
        color: 'red',
        width: 3
      })
    })
  })
  
  // 添加点击事件监听器
  selectInteraction.on('select', (event) => {
    const selectedFeatures = event.selected
    if (selectedFeatures.length > 0) {
      const feature = selectedFeatures[0]
      const cubeData = feature.get('cubeData')
      const resultId = feature.get('resultId')
      
      if (cubeData) {
        // 打印立方体信息
        console.log('=== 点击的立方体信息 ===')
        console.log('立方体ID:', resultId)
        console.log('立方体名称:', cubeData.cubeName)
        console.log('时间范围:', cubeData.timeRange)
        console.log('边界信息:', cubeData.boundary)
        console.log('完整数据:', cubeData)
        console.log('========================')
        
        // 显示立方体信息的消息提示
        Message({
          message: `立方体: ${cubeData.cubeName || resultId}`,
          type: 'info',
          duration: 3000,
          showClose: true
        })
        
        // 调用回调函数，通知Vue组件更新选中状态
        if (onCubeSelect && typeof onCubeSelect === 'function') {
          onCubeSelect(resultId, cubeData)
        }
      }
    }
  })
  
  // 添加到地图
  map.addInteraction(selectInteraction)
  
  console.log('立方体边界点击事件处理器已设置')
}

/**
 * 处理边界数据
 * @param {Object|String} boundaryData - 边界数据
 * @returns {Object|null} 处理后的GeoJSON数据
 */
export const processBoundaryData = (boundaryData) => {
  try {
    // 后端已经返回GeoJSON格式的boundary字段，直接使用
    if (typeof boundaryData === 'string') {
      // 如果是字符串，尝试解析为JSON对象
      return JSON.parse(boundaryData)
    } else if (typeof boundaryData === 'object') {
      // 如果已经是对象，直接返回
      return boundaryData
    } else {
      console.error('无效的边界数据格式:', boundaryData)
      return null
    }
  } catch (error) {
    console.error('处理边界数据失败:', error)
    return null
  }
}

/**
 * 清除边界（仅清除自定义绘制的边界）
 * @param {Map} map - OpenLayers地图实例
 * @param {Object} boundaryRef - 边界引用对象
 */
export const clearBoundary = (map, boundaryRef) => {
  if (!map) return
  
  // 清除边界图层
  const layers = map.getLayers()
  layers.forEach(layer => {
    if (layer.get('name') === 'shpBoundary' || layer.get('name') === 'drawnBoundary') {
      map.removeLayer(layer)
    }
  })
  
  // 清除边界变量
  if (boundaryRef) {
    boundaryRef.value = null
  }
  
  Message.success('已清除边界')
}

/**
 * 清除选择（清除所有交互、边界和略缩图）
 * @param {Map} map - OpenLayers地图实例
 * @param {Object} boundaryRef - 边界引用对象
 * @param {Object} thumbnailLayers - 略缩图图层管理对象
 * @param {Object} regionForm - 行政区表单对象
 */
export const clearSelection = (map, boundaryRef = null, thumbnailLayers = null, regionForm = null) => {
  if (!map) return
  
  // 清除所有交互
  clearAllInteractions(map)

  // 清除所有边界要素（包括行政区边界和自定义绘制的）
  clearAllBoundaries(map, regionForm)
  
  // 清除所有略缩图
  if (thumbnailLayers) {
    clearAllThumbnails(map, thumbnailLayers)
  }

  // 清除边界变量
  if (boundaryRef) {
    boundaryRef.value = null
  }

  Message.success('已清除所有选择、边界和略缩图（保留检索结果边界）')
}

/**
 * 清除所有略缩图
 * @param {Map} map - OpenLayers地图实例
 * @param {Object} thumbnailLayers - 略缩图图层管理对象
 */
export const clearAllThumbnails = (map, thumbnailLayers) => {
  if (!map) return
  
  // 清除地图上的所有略缩图图层
  const layers = map.getLayers()
  layers.forEach(layer => {
    if (layer && typeof layer.get === 'function') {
      const layerName = layer.get('name')
      if (layerName && layerName.startsWith('thumbnail_')) {
        map.removeLayer(layer)
      }
    }
  })

  // 清除略缩图管理对象
  if (thumbnailLayers) {
    Object.keys(thumbnailLayers).forEach(key => {
      delete thumbnailLayers[key]
    })
  }

  console.log('已清除所有略缩图')
}

// TifRetrieval.vue 的自定义绘制功能封装（兼容 Vue 2 和 Vue 3）
export const createDrawingHandlers = (map, selectionMode, Boundary, regionForm, resultBoundaries, thumbnailLayers, results = null) => {
  // 获取实际的值（兼容 Vue 2 和 Vue 3）
  const getMap = () => {
    if (map && typeof map === 'object' && 'value' in map) {
      return map.value
    }
    return map
  }
  
  const getResultBoundaries = () => {
    if (resultBoundaries && typeof resultBoundaries === 'object' && 'value' in resultBoundaries) {
      return resultBoundaries.value
    }
    return resultBoundaries
  }
  
  const getThumbnailLayers = () => {
    if (thumbnailLayers && typeof thumbnailLayers === 'object' && 'value' in thumbnailLayers) {
      return thumbnailLayers.value
    }
    return thumbnailLayers
  }
  
  const getResults = () => {
    if (results && typeof results === 'object' && 'value' in results) {
      return results.value
    }
    return results
  }
  
  // 设置值（兼容 Vue 2 和 Vue 3）
  const setSelectionModeValue = (value) => {
    if (selectionMode && typeof selectionMode === 'object' && 'value' in selectionMode) {
      selectionMode.value = value
    } else {
      // Vue 2 模式：直接赋值
      if (typeof selectionMode === 'object') {
        Object.assign(selectionMode, { value: value })
      }
    }
  }
  
  const setBoundaryValue = (value) => {
    if (Boundary && typeof Boundary === 'object' && 'value' in Boundary) {
      Boundary.value = value
    } else {
      // Vue 2 模式：直接赋值
      if (typeof Boundary === 'object') {
        Object.assign(Boundary, { value: value })
      }
    }
  }
  
  // 设置地图选择模式处理器
  const setSelectionModeHandler = (mode) => {
    setSelectionModeValue(mode)
    console.log('setSelectionMode', mode)
    
    const actualMap = getMap()
    const actualResultBoundaries = getResultBoundaries()
    
    // 清除之前的查询结果边界
    clearAllBoundaries(actualMap, regionForm)
    clearAllResultBoundaries(actualMap, actualResultBoundaries)
    
    // 清空结果列表
    const actualResults = getResults()
    if (actualResults && Array.isArray(actualResults)) {
      actualResults.splice(0, actualResults.length)
      console.log('已清空结果列表')
    }
    
    // 创建 boundaryRef 对象
    const boundaryRef = Boundary && typeof Boundary === 'object' && 'value' in Boundary 
      ? Boundary 
      : { value: null }
    
    // 使用封装的函数设置选择模式
    setSelectionMode(actualMap, mode, (boundary) => {
      // 绘制完成回调
      setBoundaryValue(boundary)
      console.log('绘制完成，边界已保存:', boundary)
      // 绘制完成后，取消按钮选中状态
      setTimeout(() => {
        setSelectionModeValue('')
      }, 100)
    }, boundaryRef)
  }

  // 清除选择处理器
  const clearSelectionHandler = () => {
    // 创建 boundaryRef 对象
    const boundaryRef = Boundary && typeof Boundary === 'object' && 'value' in Boundary 
      ? Boundary 
      : { value: null }
    
    // 使用封装的函数清除选择
    clearSelection(getMap(), boundaryRef, getThumbnailLayers(), regionForm)
    
    // 重置选择模式为空
    setSelectionModeValue('')
  }

  return {
    setSelectionModeHandler,
    clearSelectionHandler
  }
}

/**
 * 自动缩放到所有检索结果的边界区域
 * @param {Map} map - OpenLayers地图实例
 * @param {Map} resultBoundaries - 结果边界管理Map
 */
export const fitMapToResultBoundaries = (map, resultBoundaries) => {
  console.log('=== fitMapToResultBoundaries 开始 ===')
  console.log('地图实例:', !!map)
  console.log('resultBoundaries类型:', typeof resultBoundaries)
  console.log('resultBoundaries是否为Map:', resultBoundaries instanceof Map)
  console.log('resultBoundaries大小:', resultBoundaries?.size || 0)
  
  // 验证参数
  if (!map) {
    console.log('地图实例不存在，退出函数')
    return
  }
  
  if (!resultBoundaries) {
    console.log('结果边界数据不存在，退出函数')
    return
  }
  
  // 确保 resultBoundaries 是 Map 对象
  if (!(resultBoundaries instanceof Map)) {
    console.log('结果边界数据不是 Map 对象，退出函数')
    return
  }
  
  if (resultBoundaries.size === 0) {
    console.log('结果边界数据为空，退出函数')
    return
  }
  
  try {
    // 收集所有边界图层的范围
    let combinedExtent = null
    let layerCount = 0
    
    resultBoundaries.forEach((boundaryInfo, resultId) => {
      console.log(`处理边界 ${resultId}:`, boundaryInfo)
      
      if (boundaryInfo && boundaryInfo.layer) {
        const layer = boundaryInfo.layer
        const source = layer.getSource()
        
        if (source && source.getExtent) {
          const extent = source.getExtent()
          console.log(`边界 ${resultId} 的范围:`, extent)
          
          if (extent && extent.length === 4) {
            if (combinedExtent === null) {
              combinedExtent = [...extent]
            } else {
              // 扩展组合范围以包含当前范围
              combinedExtent[0] = Math.min(combinedExtent[0], extent[0])
              combinedExtent[1] = Math.min(combinedExtent[1], extent[1])
              combinedExtent[2] = Math.max(combinedExtent[2], extent[2])
              combinedExtent[3] = Math.max(combinedExtent[3], extent[3])
            }
            layerCount++
          }
        }
      }
    })
    
    console.log('组合范围:', combinedExtent)
    console.log('处理的图层数量:', layerCount)
    
    if (combinedExtent && layerCount > 0) {
      // 添加一些边距，让边界不完全贴边
      const padding = 0.1 // 10%的边距
      const width = combinedExtent[2] - combinedExtent[0]
      const height = combinedExtent[3] - combinedExtent[1]
      
      const paddedExtent = [
        combinedExtent[0] - width * padding,
        combinedExtent[1] - height * padding,
        combinedExtent[2] + width * padding,
        combinedExtent[3] + height * padding
      ]
      
      console.log('添加边距后的范围:', paddedExtent)
      
      // 获取地图视图并缩放到范围
      const view = map.getView()
      if (view) {
        view.fit(paddedExtent, {
          duration: 1000, // 1秒动画
          padding: [20, 20, 20, 20], // 额外的像素边距
          maxZoom: 15 // 最大缩放级别，避免过度放大
        })
        
        console.log('地图视图已缩放到结果边界区域')
      }
    } else {
      console.warn('没有找到有效的边界范围进行缩放')
    }
    
  } catch (error) {
    console.error('缩放到边界区域时出错:', error)
  }
  
  console.log('=== fitMapToResultBoundaries 结束 ===')
}
