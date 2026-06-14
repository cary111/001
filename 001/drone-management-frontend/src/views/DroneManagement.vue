<template>
  <!-- 无人机管理页面容器 -->
  <div class="drone-management">

    <!-- 页面标题与操作栏 -->
    <div class="d-flex justify-content-between align-items-center mb-4">
      <div>
        <h4 class="fw-bold mb-1">🛸 无人机管理</h4>
        <p class="text-muted mb-0" style="font-size: 14px;">共 {{ total }} 架无人机</p>
      </div>
      <!-- 添加无人机按钮 -->
      <button class="btn btn-add" @click="openAddDialog">
        <span class="me-1">＋</span> 添加无人机
      </button>
    </div>

    <!-- 搜索卡片 -->
    <div class="card search-card mb-4">
      <div class="card-body py-3">
        <div class="row g-2 align-items-end">
          <!-- 名称搜索框 -->
          <div class="col-md-3">
            <label class="form-label small text-muted mb-1">名称</label>
            <input type="text" class="form-control form-control-sm" v-model="searchForm.name" placeholder="搜索名称..." />
          </div>
          <!-- 类型筛选 -->
          <div class="col-md-2">
            <label class="form-label small text-muted mb-1">类型</label>
            <select class="form-select form-select-sm" v-model="searchForm.type">
              <option value="">全部</option>
              <option value="消费级">消费级</option>
              <option value="迷你级">迷你级</option>
              <option value="专业级">专业级</option>
              <option value="工业级">工业级</option>
              <option value="军用级">军用级</option>
            </select>
          </div>
          <!-- 状态筛选 -->
          <div class="col-md-2">
            <label class="form-label small text-muted mb-1">状态</label>
            <select class="form-select form-select-sm" v-model="searchForm.status">
              <option value="">全部</option>
              <option :value="1">启用</option>
              <option :value="0">停用</option>
            </select>
          </div>
          <!-- 搜索和重置按钮 -->
          <div class="col-md-3 d-flex gap-2">
            <button class="btn btn-primary btn-sm flex-fill" @click="search">🔍 搜索</button>
            <button class="btn btn-outline-secondary btn-sm flex-fill" @click="resetSearch">↻ 重置</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 表格卡片 -->
    <div class="card table-card">
      <div class="card-body p-0">
        <div class="table-responsive">
          <table class="table table-hover align-middle mb-0">
            <thead>
              <tr>
                <th style="width: 60px;">ID</th>
                <th>名称</th>
                <th>型号</th>
                <th>类型</th>
                <th>性能参数</th>
                <th style="width: 80px;">状态</th>
                <th style="width: 180px;">操作</th>
              </tr>
            </thead>
            <tbody>
              <!-- 加载中状态 -->
              <tr v-if="loading" class="text-center">
                <td colspan="7" class="py-5">
                  <div class="spinner-border text-primary spinner-border-sm me-2" role="status"></div>
                  加载中...
                </td>
              </tr>
              <!-- 空数据状态 -->
              <tr v-else-if="droneList.length === 0" class="text-center">
                <td colspan="7" class="py-5 text-muted">
                  <div style="font-size: 48px; opacity: 0.3;">📭</div>
                  <p class="mt-2 mb-0">暂无数据</p>
                </td>
              </tr>
              <!-- 数据列表 -->
              <tr v-for="drone in droneList" :key="drone.id">
                <td class="fw-bold text-muted">#{{ drone.id }}</td>
                <td>
                  <span class="fw-semibold">{{ drone.name }}</span>
                  <span class="d-block small text-muted">{{ drone.model }}</span>
                </td>
                <td>{{ drone.model }}</td>
                <td><span class="badge type-badge">{{ drone.type || '-' }}</span></td>
                <td>
                  <div class="param-list small">
                    <span class="param-item" title="最大高度">⬆ {{ drone.maxAltitude || '-' }}m</span>
                    <span class="param-item" title="最大速度">⚡ {{ drone.maxSpeed || '-' }}km/h</span>
                    <span class="param-item" title="续航时间">🔋 {{ drone.flightTime || '-' }}min</span>
                  </div>
                </td>
                <td>
                  <span :class="'badge ' + (drone.status === 1 ? 'badge-on' : 'badge-off')">
                    {{ drone.status === 1 ? '启用' : '停用' }}
                  </span>
                </td>
                <td>
                  <div class="btn-group btn-group-sm">
                    <button class="btn btn-outline-info" @click="openDetailDialog(drone)" title="查看详情">👁</button>
                    <button class="btn btn-outline-warning" @click="openEditDialog(drone)" title="编辑">✎</button>
                    <button class="btn btn-outline-danger" @click="handleDelete(drone.id)" title="删除">✕</button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <!-- 分页组件 -->
    <div class="d-flex justify-content-between align-items-center mt-3" v-if="totalPages > 0">
      <small class="text-muted">第 {{ pageNum }} / {{ totalPages }} 页</small>
      <nav>
        <ul class="pagination pagination-sm mb-0">
          <li :class="'page-item ' + (pageNum <= 1 ? 'disabled' : '')">
            <a class="page-link" @click="changePage(pageNum - 1)">‹</a>
          </li>
          <li :class="'page-item ' + (p === pageNum ? 'active' : '')" v-for="p in pageRange" :key="p">
            <a class="page-link" @click="changePage(p)">{{ p }}</a>
          </li>
          <li :class="'page-item ' + (pageNum >= totalPages ? 'disabled' : '')">
            <a class="page-link" @click="changePage(pageNum + 1)">›</a>
          </li>
        </ul>
      </nav>
    </div>

    <!-- 模态框（添加/编辑/详情） -->
    <div class="modal fade" :class="{ show: showModal }" :style="{ display: showModal ? 'block' : 'none' }" tabindex="-1">
      <div class="modal-dialog modal-lg modal-dialog-centered">
        <div class="modal-content border-0 shadow">
          <!-- 模态框头部 -->
          <div class="modal-header border-0 pb-0">
            <h5 class="modal-title fw-bold">
              <span v-if="modalMode === 'add'">🆕 添加无人机</span>
              <span v-else-if="modalMode === 'edit'">✎ 编辑无人机</span>
              <span v-else>👁 无人机详情</span>
            </h5>
            <button type="button" class="btn-close" @click="closeModal"></button>
          </div>
          <!-- 模态框内容 -->
          <div class="modal-body">
            <div class="row g-3">
              <!-- 名称 -->
              <div class="col-md-6">
                <label class="form-label small fw-semibold">名称 <span class="text-danger">*</span></label>
                <input type="text" class="form-control" v-model="form.name" :disabled="modalMode === 'detail'"
                  placeholder="输入无人机名称" />
              </div>
              <!-- 型号 -->
              <div class="col-md-6">
                <label class="form-label small fw-semibold">型号</label>
                <input type="text" class="form-control" v-model="form.model" :disabled="modalMode === 'detail'"
                  placeholder="如：M3-001" />
              </div>
              <!-- 类型 -->
              <div class="col-md-4">
                <label class="form-label small fw-semibold">类型</label>
                <select class="form-select" v-model="form.type" :disabled="modalMode === 'detail'">
                  <option value="">请选择</option>
                  <option value="消费级">消费级</option>
                  <option value="迷你级">迷你级</option>
                  <option value="专业级">专业级</option>
                  <option value="工业级">工业级</option>
                  <option value="军用级">军用级</option>
                </select>
              </div>
              <!-- 最大高度 -->
              <div class="col-md-4">
                <label class="form-label small fw-semibold">最大高度（米）</label>
                <input type="number" class="form-control" v-model="form.maxAltitude" :disabled="modalMode === 'detail'" placeholder="如：6000" />
              </div>
              <!-- 最大速度 -->
              <div class="col-md-4">
                <label class="form-label small fw-semibold">最大速度（km/h）</label>
                <input type="number" class="form-control" v-model="form.maxSpeed" :disabled="modalMode === 'detail'" placeholder="如：21" />
              </div>
              <!-- 续航时间 -->
              <div class="col-md-4">
                <label class="form-label small fw-semibold">续航时间（分钟）</label>
                <input type="number" class="form-control" v-model="form.flightTime" :disabled="modalMode === 'detail'" placeholder="如：46" />
              </div>
              <!-- 载重能力 -->
              <div class="col-md-4">
                <label class="form-label small fw-semibold">载重能力（克）</label>
                <input type="number" class="form-control" v-model="form.payloadCapacity" :disabled="modalMode === 'detail'" placeholder="如：0.9" step="0.1" />
              </div>
              <!-- 控制距离 -->
              <div class="col-md-4">
                <label class="form-label small fw-semibold">控制距离（公里）</label>
                <input type="number" class="form-control" v-model="form.controlRange" :disabled="modalMode === 'detail'" placeholder="如：15" />
              </div>
              <!-- 电池容量 -->
              <div class="col-md-4">
                <label class="form-label small fw-semibold">电池容量（mAh）</label>
                <input type="number" class="form-control" v-model="form.batteryCapacity" :disabled="modalMode === 'detail'" placeholder="如：5000" />
              </div>
              <!-- 重量 -->
              <div class="col-md-4">
                <label class="form-label small fw-semibold">重量（克）</label>
                <input type="number" class="form-control" v-model="form.weight" :disabled="modalMode === 'detail'" placeholder="如：895" step="0.1" />
              </div>
              <!-- 状态 -->
              <div class="col-md-4">
                <label class="form-label small fw-semibold">状态</label>
                <select class="form-select" v-model="form.status" :disabled="modalMode === 'detail'">
                  <option :value="1">启用</option>
                  <option :value="0">停用</option>
                </select>
              </div>
            </div>
            <!-- AI描述（仅详情模式显示） -->
            <div class="mt-3" v-if="currentDrone && currentDrone.aiDescription">
              <label class="form-label small fw-semibold">AI 描述</label>
              <textarea class="form-control bg-light" rows="3" :value="currentDrone.aiDescription" disabled></textarea>
            </div>
          </div>
          <!-- 模态框底部 -->
          <div class="modal-footer border-0 pt-0">
            <button type="button" class="btn btn-light" @click="closeModal">取消</button>
            <button type="button" class="btn btn-primary px-4" @click="handleSubmit" v-if="modalMode !== 'detail'">
              {{ modalMode === 'add' ? '确认添加' : '保存修改' }}
            </button>
          </div>
        </div>
      </div>
    </div>
    <!-- 模态框遮罩层 -->
    <div class="modal-backdrop fade" :class="{ show: showModal }" :style="{ display: showModal ? 'block' : 'none' }" @click="closeModal"></div>

    <!-- Toast 通知组件 -->
    <div class="toast-container">
      <div class="toast" :class="{ show: toast.show }" :style="{ background: toast.type === 'success' ? '#10b981' : '#ef4444' }">
        <div class="toast-body text-white d-flex align-items-center">
          <span class="me-2">{{ toast.type === 'success' ? '✓' : '✕' }}</span>
          {{ toast.message }}
        </div>
      </div>
    </div>
  </div>
</template>

<script>
// 导入 API 函数
import { getDronePage, createDrone, updateDrone, deleteDrone } from '../api/drone'

export default {
  // 组件名称
  name: 'DroneManagement',
  // 响应式数据
  data() {
    return {
      droneList: [],           // 无人机列表数据
      pageNum: 1,              // 当前页码
      pageSize: 10,            // 每页条数
      total: 0,                // 总记录数
      totalPages: 0,           // 总页数
      loading: false,          // 加载状态
      searchForm: { name: '', type: '', status: '' },  // 搜索表单
      showModal: false,        // 模态框显示状态
      modalMode: 'add',        // 模态框模式：add（添加）、edit（编辑）、detail（详情）
      form: this.getEmptyForm(),  // 表单数据
      currentDrone: null,      // 当前选中的无人机（用于详情展示）
      toast: { show: false, message: '', type: 'success' }  // Toast 通知
    }
  },
  // 计算属性
  computed: {
    /**
     * 计算分页页码范围（最多显示5页）
     */
    pageRange() {
      const range = []
      const maxVisible = 5
      let start = Math.max(1, this.pageNum - Math.floor(maxVisible / 2))
      let end = Math.min(this.totalPages, start + maxVisible - 1)
      if (end - start + 1 < maxVisible) {
        start = Math.max(1, end - maxVisible + 1)
      }
      for (let i = start; i <= end; i++) range.push(i)
      return range
    }
  },
  // 生命周期钩子：组件挂载后执行
  mounted() {
    // 初始化加载数据
    this.fetchData()
  },
  // 方法定义
  methods: {
    /**
     * 获取空表单数据（重置表单时使用）
     */
    getEmptyForm() {
      return {
        name: '', model: '', type: '',
        maxAltitude: null, maxSpeed: null, flightTime: null,
        payloadCapacity: null, controlRange: null,
        batteryCapacity: null, weight: null, status: 1
      }
    },

    /**
     * 显示 Toast 通知
     * @param {string} message - 提示消息
     * @param {string} type - 类型：success（成功）、error（错误）
     */
    showToast(message, type = 'success') {
      this.toast = { show: true, message, type }
      setTimeout(() => { this.toast.show = false }, 2500)
    },

    /**
     * 异步获取无人机列表数据
     */
    async fetchData() {
      // 设置加载状态
      this.loading = true
      try {
        // 构建查询参数
        const params = { pageNum: this.pageNum, pageSize: this.pageSize }
        if (this.searchForm.name) params.name = this.searchForm.name
        if (this.searchForm.type) params.type = this.searchForm.type
        if (this.searchForm.status !== '' && this.searchForm.status !== null) params.status = this.searchForm.status
        
        // 调用 API 获取分页数据
        const res = await getDronePage(params)
        if (res.data) {
          this.droneList = res.data.list || []
          this.pageNum = res.data.pageNum || 1
          this.total = res.data.total || 0
          this.totalPages = res.data.pages || 0
        }
      } catch (e) {
        // 错误处理
        this.showToast('获取列表失败: ' + e.message, 'error')
      } finally {
        // 关闭加载状态
        this.loading = false
      }
    },

    /**
     * 执行搜索（重置页码为1）
     */
    search() {
      this.pageNum = 1
      this.fetchData()
    },

    /**
     * 重置搜索条件
     */
    resetSearch() {
      this.searchForm = { name: '', type: '', status: '' }
      this.pageNum = 1
      this.fetchData()
    },

    /**
     * 切换页码
     * @param {number} page - 目标页码
     */
    changePage(page) {
      if (page < 1 || page > this.totalPages) return
      this.pageNum = page
      this.fetchData()
    },

    /**
     * 打开添加对话框
     */
    openAddDialog() {
      this.modalMode = 'add'
      this.currentDrone = null
      this.form = this.getEmptyForm()
      this.showModal = true
    },

    /**
     * 打开编辑对话框
     * @param {Object} drone - 无人机数据
     */
    openEditDialog(drone) {
      this.modalMode = 'edit'
      this.currentDrone = { ...drone }
      // 将无人机数据复制到表单
      this.form = {
        id: drone.id, name: drone.name, model: drone.model, type: drone.type,
        maxAltitude: drone.maxAltitude, maxSpeed: drone.maxSpeed,
        flightTime: drone.flightTime, payloadCapacity: drone.payloadCapacity,
        controlRange: drone.controlRange, batteryCapacity: drone.batteryCapacity,
        weight: drone.weight, status: drone.status
      }
      this.showModal = true
    },

    /**
     * 打开详情对话框
     * @param {Object} drone - 无人机数据
     */
    openDetailDialog(drone) {
      this.modalMode = 'detail'
      this.currentDrone = { ...drone }
      this.form = { ...drone }
      this.showModal = true
    },

    /**
     * 关闭模态框
     */
    closeModal() {
      this.showModal = false
      this.currentDrone = null
    },

    /**
     * 提交表单（添加或编辑）
     */
    async handleSubmit() {
      // 表单验证：名称必填
      if (!this.form.name || this.form.name.trim() === '') {
        this.showToast('请输入无人机名称', 'error')
        return
      }
      try {
        if (this.modalMode === 'add') {
          // 添加无人机
          await createDrone(this.form)
          this.showToast('无人机添加成功！')
        } else if (this.modalMode === 'edit') {
          // 修改无人机
          await updateDrone(this.form)
          this.showToast('保存成功！')
        }
        // 关闭对话框并刷新数据
        this.closeModal()
        this.fetchData()
      } catch (e) {
        // 错误处理
        this.showToast('操作失败: ' + e.message, 'error')
      }
    },

    /**
     * 删除无人机
     * @param {number} id - 无人机ID
     */
    async handleDelete(id) {
      // 确认删除
      if (!confirm('确定要删除这架无人机吗？')) return
      try {
        await deleteDrone(id)
        this.showToast('删除成功！')
        this.fetchData()
      } catch (e) {
        this.showToast('删除失败: ' + e.message, 'error')
      }
    }
  }
}
</script>

<style scoped>
/* ===== 全局样式 ===== */
.drone-management {
  font-size: 14px;
}

/* ===== 添加按钮 ===== */
.btn-add {
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: #fff;
  border: none;
  padding: 8px 20px;
  border-radius: 10px;
  font-weight: 500;
  transition: all 0.2s;
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.3);
}
.btn-add:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(99, 102, 241, 0.4);
  color: #fff;
}

/* ===== 搜索卡片 ===== */
.search-card {
  border: none;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
  background: #f8fafc;
}

/* ===== 表格卡片 ===== */
.table-card {
  border: none;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
  overflow: hidden;
}

.table thead {
  background: #f1f5f9;
}
.table thead th {
  font-weight: 600;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: #64748b;
  border-bottom: none;
  padding: 12px 16px;
}
.table tbody td {
  padding: 14px 16px;
  vertical-align: middle;
  border-color: #f1f5f9;
}
.table tbody tr:hover {
  background: #f8fafc;
}

/* ===== 参数标签 ===== */
.param-list {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}
.param-item {
  background: #f1f5f9;
  padding: 2px 8px;
  border-radius: 6px;
  color: #475569;
  font-size: 12px;
  white-space: nowrap;
}

/* ===== 自定义 Badge ===== */
.type-badge {
  background: #e0e7ff;
  color: #4338ca;
  font-weight: 500;
  font-size: 12px;
  padding: 4px 10px;
  border-radius: 6px;
}
.badge-on {
  background: #d1fae5;
  color: #059669;
  font-weight: 500;
  font-size: 12px;
  padding: 4px 10px;
  border-radius: 6px;
}
.badge-off {
  background: #f1f5f9;
  color: #64748b;
  font-weight: 500;
  font-size: 12px;
  padding: 4px 10px;
  border-radius: 6px;
}

/* ===== 操作按钮组 ===== */
.btn-group .btn-outline-info { border-color: #e0e7ff; color: #6366f1; }
.btn-group .btn-outline-info:hover { background: #6366f1; color: #fff; border-color: #6366f1; }
.btn-group .btn-outline-warning { border-color: #fef3c7; color: #d97706; }
.btn-group .btn-outline-warning:hover { background: #d97706; color: #fff; border-color: #d97706; }
.btn-group .btn-outline-danger { border-color: #fee2e2; color: #ef4444; }
.btn-group .btn-outline-danger:hover { background: #ef4444; color: #fff; border-color: #ef4444; }

/* ===== 分页 ===== */
.pagination .page-link {
  border: none;
  color: #64748b;
  border-radius: 8px;
  margin: 0 2px;
  padding: 6px 12px;
  font-size: 14px;
  cursor: pointer;
}
.pagination .page-item.active .page-link {
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: #fff;
  box-shadow: 0 2px 8px rgba(99, 102, 241, 0.3);
}
.pagination .page-item.disabled .page-link {
  opacity: 0.4;
  cursor: not-allowed;
}

/* ===== 模态框 ===== */
.modal-content {
  border-radius: 16px;
}
.modal-header .btn-close:focus {
  box-shadow: none;
}
.modal-body .form-label {
  margin-bottom: 4px;
  font-size: 13px;
}
.modal-body .form-control,
.modal-body .form-select {
  font-size: 14px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  padding: 8px 12px;
}
.modal-body .form-control:focus,
.modal-body .form-select:focus {
  border-color: #6366f1;
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
}

/* ===== Toast 通知 ===== */
.toast-container {
  position: fixed;
  top: 20px;
  right: 20px;
  z-index: 9999;
}
.toast-container .toast {
  min-width: 260px;
  border: none;
  border-radius: 10px;
  padding: 6px 4px;
  opacity: 0;
  transform: translateX(100%);
  transition: all 0.3s ease;
}
.toast-container .toast.show {
  opacity: 1;
  transform: translateX(0);
}

/* ===== 辅助样式 ===== */
.fw-semibold { font-weight: 600; }
.gap-2 { gap: 0.5rem; }
.me-1 { margin-right: 0.25rem; }
.me-2 { margin-right: 0.5rem; }

/* 响应式 */
@media (max-width: 768px) {
  .param-list { flex-direction: column; gap: 2px; }
}
</style>