import request from '@/utils/request'

/**
 * 根据国家代码获取省份列表
 * 使用 /ard/dataretrieval/region/province (SecurityConfig 中已配置 permitAll)
 * 注意：代理配置已修改，/ard/dataretrieval/** 路径不会经过路径重写
 * @param {string} countryCode - 国家代码 (对应后端的 regionId)
 * @returns {Promise} 返回省份列表
 */
export function getProvincesByCountry(countryCode) {
  return request({
    url: '/ard/dataretrieval/region/province',
    method: 'get',
    params: { regionId: countryCode }
  })
}

/**
 * 根据省份代码获取城市列表
 * 使用 /ard/dataretrieval/region/city (SecurityConfig 中已配置 permitAll)
 * 注意：代理配置已修改，/ard/dataretrieval/** 路径不会经过路径重写
 * @param {string} provinceCode - 省份代码 (对应后端的 regionId)
 * @returns {Promise} 返回城市列表
 */
export function getCitiesByProvince(provinceCode) {
  return request({
    url: '/ard/dataretrieval/region/city',
    method: 'get',
    params: { regionId: provinceCode }
  })
}

/**
 * 根据城市代码获取区县列表
 * 使用 /ard/dataretrieval/region/district (SecurityConfig 中已配置 permitAll)
 * 注意：代理配置已修改，/ard/dataretrieval/** 路径不会经过路径重写
 * @param {string} cityCode - 城市代码 (对应后端的 regionId)
 * @returns {Promise} 返回区县列表
 */
export function getDistrictsByCity(cityCode) {
  return request({
    url: '/ard/dataretrieval/region/district',
    method: 'get',
    params: { regionId: cityCode }
  })
}

/**
 * 根据类型获取几何数据
 * 使用 /ard/dataretrieval/geometry/byType (SecurityConfig 中已配置 permitAll)
 * 注意：代理配置已修改，/ard/dataretrieval/** 路径不会经过路径重写
 * @param {Object} params - 参数对象
 * @param {number} params.type - 类型：1-国家，2-省，3-市，4-区县
 * @param {string} params.name - 名称
 * @param {string} params.code - 代码
 * @returns {Promise} 返回几何数据
 */
export function getGeometryByType(params) {
  return request({
    url: '/ard/dataretrieval/geometry/byType',
    method: 'post',
    data: params
  })
}

/**
 * 查询立方体数据
 * @param {Object} params - 查询参数
 * @returns {Promise} 返回查询结果
 */
export function queryCubeData(params) {
  return request.post('/cube/query', params)
}

/**
 * 获取工作流选项
 * @returns {Promise} 返回工作流选项列表
 */
export function getWorkflowOptions() {
  return request.get('/cube/workflow/options')
}

/**
 * 导出立方体数据
 * @param {Object} params - 导出参数
 * @returns {Promise} 返回导出结果
 */
export function exportCubeData(params) {
  return request.post('/cube/export', params, {
    responseType: 'blob'
  })
}

/**
 * 数据检索 - 对接后端 DataSearchController
 * 注意：代理会将 /dev-api/data/search 重写为 /api/data/search
 * @param {Object} params - 检索参数
 * @returns {Promise} 返回检索结果
 */
export function searchData(params) {
  return request({
    url: '/data/search',
    method: 'post',
    data: params
  })
}

/**
 * 保存检索日志
 * @param {Object} logData - 日志数据
 * @returns {Promise} 返回保存结果
 */
export function saveSearchLog(logData) {
  return request({
    url: '/data/save-log',
    method: 'post',
    data: logData
  })
}

/**
 * 获取数据库归档表信息
 * @returns {Promise} 返回数据库信息
 */
export function getDatabaseInfo() {
  return request({
    url: '/data/database/info',
    method: 'get'
  })
}

/**
 * 获取数据详情
 * @param {string} jobId - 任务ID
 * @returns {Promise} 返回数据详情
 */
export function getDataDetail(jobId) {
  return request({
    url: `/data/detail/${jobId}`,
    method: 'get'
  })
}

