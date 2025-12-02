import request from '@/utils/request'

// 查询立方体数据列表（后端分页）
// export function queryCubeData(params) {
//   // 约定与 后端一致：pageNum/pageSize 为分页参数
//   return request({
//     url: '/cube/data/list',
//     method: 'get',
//     params
//   })
// }
// 查询遥感影像
export function searchTifData(data) {
  return request({
    url: '/ard/dataretrieval/tif/search',
    method: 'post',
    data
  })
}
//查询标准立方体
export function queryCubeData(data) {
  return request({
    url: '/ard/dataretrieval/cube/search',
    method: 'post',
    data
  })
}
//查询时序分析立方体
export function queryTimeSeriesCube(data) {
  return request({
    url: '/ard/dataretrieval/scene/search',
    method: 'post',
    data
  })
}
//查询任务
export function queryTask(params) {
  return request({
    url: '/cube/data/task/list',
    method: 'get',
    params
  })
}

// 行政区划相关接口

// 根据国家代码获取省份列表
export function getProvincesByCountry(countryCode) {
  return request({
    url: '/ard/dataretrieval/region/province',
    method: 'get',
    params: { regionId: countryCode }
  })
}

// 根据省份代码获取城市列表
export function getCitiesByProvince(provinceCode) {
  return request({
    url: '/ard/dataretrieval/region/city',
    method: 'get',
    params: { regionId: provinceCode }
  })
}

// 根据城市代码获取区县列表
export function getDistrictsByCity(cityCode) {
  return request({
    url: '/ard/dataretrieval/region/district',
    method: 'get',
    params: { regionId: cityCode }
  })
}

// 根据行政区划代码获取详细信息
export function getAdministrativeInfo(code) {
  return request({
    url: '/ard/dataretrieval/geometry/code',
    method: 'get',
    params: { code }
  })
}

// 按类型(code、type)获取行政区GeoJSON
export function getGeometryByType(payload) {
  return request({
    url: '/ard/dataretrieval/geometry/byType',
    method: 'post',
    data: payload
  })
}

// 工作流相关接口

// 获取工作流选项列表（用于下拉选择）
export function getWorkflowOptions() {
  return request({
    url: '/ard/dataretrieval/workflow/options',
    method: 'get'
  })
}

// 查询工作流列表
export function getWorkflowList(params) {
  return request({
    url: '/ard/dataretrieval/workflow/list',
    method: 'get',
    params
  })
}

// 查询公开工作流列表
export function getPublicWorkflowList(params) {
  return request({
    url: '/ard/dataretrieval/workflow/public/list',
    method: 'get',
    params
  })
}

// 根据分类查询工作流列表
export function getWorkflowListByCategory(category) {
  return request({
    url: `/ard/dataretrieval/workflow/category/${category}`,
    method: 'get'
  })
}

// 根据用户ID查询工作流列表
export function getWorkflowListByUserId(userId) {
  return request({
    url: `/ard/dataretrieval/workflow/user/${userId}`,
    method: 'get'
  })
}

// 导出立方体数据
export function exportCubeData(params) {
  return request({
    url: '/ard/dataretrieval/cube/export',
    method: 'post',
    data: params,
    responseType: 'blob' // 重要：设置响应类型为blob，用于下载文件
  })
}