/**
 * ProcessType 配置文件
 * 
 * 用于建立 processType 字段与中文描述的对应关系
 * 
 * 注意：
 * 1. processType 可能会变化（重新配置工作流后，新ID出现）
 * 2. 同一个中文描述可能对应多个 processType
 * 3. 格式：processType: '中文描述'
 * 
 * 示例：
 * '61': 'GF06原始数据处理'
 * '81': 'GF06原始数据处理'  // 新的工作流ID，但功能相同
 */

const processTypeConfig = {
  // GF06系列
  '61': 'GF06原始数据处理',
  '81': 'GF06原始数据处理',  // 新版本
  '62': 'GF06辐射定标',
  '51': 'GF06几何校正',
  '101': 'GF06产品生成',
  '102': 'GF06正射校正',
  
  // GF5A系列
  '120': 'GF5A定标流程',
  '121': 'GF5A辐射处理',
  '122': 'GF5A大气校正',
  '123': 'GF5A产品生成',
  
  // GF01系列
  '10': 'GF01原始数据处理',
  '11': 'GF01辐射定标',
  '12': 'GF01几何校正',
  '13': 'GF01融合处理',
  
  // GF02系列
  '20': 'GF02原始数据处理',
  '21': 'GF02辐射定标',
  '22': 'GF02几何校正',
  '23': 'GF02正射校正',
  
  // GF03系列
  '30': 'GF03原始数据处理',
  '31': 'GF03SAR处理',
  '32': 'GF03几何校正',
  '33': 'GF03辐射定标',
  
  // GF04系列
  '40': 'GF04原始数据处理',
  '41': 'GF04辐射定标',
  '42': 'GF04几何校正',
  '43': 'GF04产品生成',
  
  // 通用处理流程
  '200': '数据质量检查',
  '201': '数据格式转换',
  '202': '数据归档',
  '203': '数据分发',
  '204': '云检测',
  '205': '镶嵌处理',
  
  // 高级产品生成
  '300': 'NDVI产品生成',
  '301': '地表温度产品',
  '302': '叶面积指数产品',
  '303': '土地覆盖分类',
  '304': '变化检测',
  
  // 特殊处理流程
  '400': '应急快视产品',
  '401': '灾害评估产品',
  '402': '海洋监测产品',
  '403': '农业监测产品'
}

/**
 * 根据 processType 获取中文描述
 * @param {string} processType - 处理类型ID
 * @returns {string} 中文描述，如果未找到则返回原始ID
 */
export function getProcessTypeName(processType) {
  return processTypeConfig[processType] || `ProcessType-${processType}`
}

/**
 * 根据中文描述获取所有对应的 processType
 * @param {string} name - 中文描述
 * @returns {Array} processType 数组
 */
export function getProcessTypesByName(name) {
  const result = []
  for (const [key, value] of Object.entries(processTypeConfig)) {
    if (value === name) {
      result.push(key)
    }
  }
  return result
}

/**
 * 获取所有可用的处理类型选项
 * @returns {Array} 选项数组 [{value, label}]
 */
export function getAllProcessTypeOptions() {
  // 去重：相同的中文描述只保留一个
  const uniqueNames = new Set(Object.values(processTypeConfig))
  return Array.from(uniqueNames).map(name => {
    const types = getProcessTypesByName(name)
    return {
      value: types[0], // 使用第一个ID作为值
      label: name,
      allTypes: types // 保存所有相关的ID
    }
  }).sort((a, b) => a.label.localeCompare(b.label, 'zh-CN'))
}

export default processTypeConfig


