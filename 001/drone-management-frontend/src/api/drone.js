// 导入 axios 库，用于发起 HTTP 请求
import axios from 'axios'

// 创建 axios 实例，配置基础参数
const request = axios.create({
  baseURL: '/api',       // 基础请求路径，会被 Vite 代理到后端 http://localhost:8080/api
  timeout: 15000        // 请求超时时间，15秒
})

// 响应拦截器：统一处理后端返回的数据格式
request.interceptors.response.use(
  response => {
    // 取出响应体中的 data 部分
    const res = response.data
    // 检查后端返回的状态码是否为成功（200）
    if (res.code !== 200) {
      // 非成功状态码，打印错误信息并抛出异常
      console.error('API Error:', res.message)
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    // 成功则返回响应数据
    return res
  },
  error => {
    // 请求失败（网络错误、超时等），打印错误信息并抛出异常
    console.error('Request Error:', error)
    return Promise.reject(error)
  }
)

/**
 * 获取无人机分页列表
 * @param {Object} params - 查询参数
 * @param {number} params.pageNum - 页码（默认1）
 * @param {number} params.pageSize - 每页条数（默认10）
 * @param {string} [params.name] - 名称模糊搜索
 * @param {string} [params.type] - 类型筛选
 * @param {number} [params.status] - 状态筛选（1=启用，0=停用）
 * @returns {Promise} 返回分页结果
 */
export function getDronePage(params) {
  return request.get('/drones/page', { params })
}

/**
 * 根据ID获取单个无人机详情
 * @param {number} id - 无人机ID
 * @returns {Promise} 返回无人机详情
 */
export function getDroneById(id) {
  return request.get(`/drones/${id}`)
}

/**
 * 创建新无人机
 * @param {Object} data - 无人机数据
 * @param {string} data.name - 无人机名称（必填）
 * @param {string} [data.model] - 型号
 * @param {string} [data.type] - 类型
 * @param {number} [data.maxAltitude] - 最大高度（米）
 * @param {number} [data.maxSpeed] - 最大速度（km/h）
 * @param {number} [data.flightTime] - 续航时间（分钟）
 * @param {number} [data.payloadCapacity] - 载重能力（克）
 * @param {number} [data.controlRange] - 控制距离（公里）
 * @param {number} [data.batteryCapacity] - 电池容量（mAh）
 * @param {number} [data.weight] - 重量（克）
 * @param {number} [data.status] - 状态（1=启用，0=停用，默认1）
 * @returns {Promise} 返回创建的无人机数据
 */
export function createDrone(data) {
  return request.post('/drones', data)
}

/**
 * 更新无人机信息
 * @param {Object} data - 无人机数据（必须包含id）
 * @param {number} data.id - 无人机ID（必填）
 * @param {string} [data.name] - 无人机名称
 * @param {string} [data.model] - 型号
 * @param {string} [data.type] - 类型
 * @param {number} [data.maxAltitude] - 最大高度（米）
 * @param {number} [data.maxSpeed] - 最大速度（km/h）
 * @param {number} [data.flightTime] - 续航时间（分钟）
 * @param {number} [data.payloadCapacity] - 载重能力（克）
 * @param {number} [data.controlRange] - 控制距离（公里）
 * @param {number} [data.batteryCapacity] - 电池容量（mAh）
 * @param {number} [data.weight] - 重量（克）
 * @param {number} [data.status] - 状态（1=启用，0=停用）
 * @returns {Promise} 返回更新后的无人机数据
 */
export function updateDrone(data) {
  return request.put('/drones', data)
}

/**
 * 删除无人机
 * @param {number} id - 无人机ID
 * @returns {Promise} 返回删除结果
 */
export function deleteDrone(id) {
  return request.delete(`/drones/${id}`)
}

/**
 * 获取所有无人机列表（不分页）
 * @param {Object} [params] - 查询参数
 * @param {string} [params.name] - 名称模糊搜索
 * @param {string} [params.type] - 类型筛选
 * @param {number} [params.status] - 状态筛选
 * @returns {Promise} 返回无人机列表数组
 */
export function getAllDrones(params) {
  return request.get('/drones', { params })
}