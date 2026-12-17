<template>
  <div class="app-container home-page">
    <!-- 欢迎栏 -->
    <el-card shadow="never" class="welcome-card">
      <div class="welcome-row">
        <div>
          <div class="welcome-title">{{ greeting }}，{{ userStore.nickName }}！</div>
          <div class="welcome-sub">
            {{ isAdmin ? '当前身份：系统管理员，负责场地申报审批与基础数据维护' : '当前身份：申请人，可浏览场地并提交场地使用申报' }}
            <span class="welcome-meta">累计申报 {{ stats.total }} 条 · 场地 {{ stats.venueCount }} 个</span>
          </div>
        </div>
        <div class="welcome-actions">
          <el-button v-if="isAdmin" type="primary" icon="Edit" @click="go('/venue/apply')">去审批</el-button>
          <el-button v-else type="primary" icon="Plus" @click="go('/venue/myapply')">新增申报</el-button>
          <el-button icon="OfficeBuilding" @click="go('/venue/info')">场地信息</el-button>
        </div>
      </div>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :xs="12" :sm="6" v-for="card in statCards" :key="card.label">
        <el-card shadow="hover" class="stat-card" @click="go(card.path)">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value" :class="card.cls">{{ card.value }}</div>
          <div class="stat-foot">{{ card.foot }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <!-- 最近申报 -->
      <el-col :xs="24" :lg="16">
        <el-card shadow="never" class="panel-card">
          <template #header>
            <div class="panel-head">
              <span>{{ isAdmin ? '最近申报' : '我的最近申报' }}</span>
              <el-button link type="primary" @click="go(isAdmin ? '/venue/apply' : '/venue/myapply')">查看全部</el-button>
            </div>
          </template>
          <el-table v-loading="loading" :data="stats.recent">
            <el-table-column label="申报单号" align="center" prop="applyNo" width="190" />
            <el-table-column label="申报场地" align="center" prop="venueId">
              <template #default="scope">
                <span>{{ venueName(scope.row.venueId) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="活动名称" align="center" prop="activityName" show-overflow-tooltip />
            <el-table-column label="活动类型" align="center" prop="activityType" width="100">
              <template #default="scope">
                <dict-tag :options="biz_activity_type" :value="scope.row.activityType" />
              </template>
            </el-table-column>
            <el-table-column label="使用日期" align="center" prop="useDate" width="110">
              <template #default="scope">
                <span>{{ parseTime(scope.row.useDate, '{y}-{m}-{d}') }}</span>
              </template>
            </el-table-column>
            <el-table-column label="使用时间" align="center" width="150">
              <template #default="scope">
                <span>{{ hm(scope.row.startTime) }} - {{ hm(scope.row.endTime) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" align="center" prop="status" width="100">
              <template #default="scope">
                <dict-tag :options="biz_apply_status" :value="scope.row.status" />
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 右侧：图表 / 公告 -->
      <el-col :xs="24" :lg="8">
        <el-card shadow="never" class="panel-card">
          <template #header>
            <div class="panel-head"><span>{{ isAdmin ? '申报状态占比' : '我的申报状态占比' }}</span></div>
          </template>
          <div ref="pieRef" class="chart-box" v-show="stats.total > 0"></div>
          <el-empty v-if="stats.total === 0" description="暂无申报数据" :image-size="60" />
        </el-card>

        <el-card shadow="never" class="panel-card" v-if="isAdmin">
          <template #header>
            <div class="panel-head"><span>场地使用率 Top5（已通过）</span></div>
          </template>
          <div ref="barRef" class="chart-box" v-show="stats.venueTop && stats.venueTop.length > 0"></div>
          <el-empty v-if="!stats.venueTop || stats.venueTop.length === 0" description="暂无已通过的申报" :image-size="60" />
        </el-card>

        <el-card shadow="never" class="panel-card" v-else>
          <template #header>
            <div class="panel-head"><span>场地使用须知</span></div>
          </template>
          <div v-if="stats.notices && stats.notices.length">
            <div v-for="(n, i) in stats.notices" :key="i" class="notice-item">
              <div class="notice-title">{{ n.noticeTitle }}</div>
              <div class="notice-body">{{ stripHtml(n.noticeContent) }}</div>
            </div>
          </div>
          <el-empty v-else description="暂无公告" :image-size="60" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="Index">
import * as echarts from 'echarts'
import { useRouter } from 'vue-router'
import { getApplyStats } from "@/api/manage/apply"
import { listVenue } from "@/api/manage/venue"
import useUserStore from '@/store/modules/user'

const { proxy } = getCurrentInstance()
const userStore = useUserStore()
const router = useRouter()
const { biz_apply_status, biz_activity_type } = proxy.useDict("biz_apply_status", "biz_activity_type")

const loading = ref(true)
const stats = ref({
  total: 0,
  pending: 0,
  passed: 0,
  rejected: 0,
  withdrawn: 0,
  venueCount: 0,
  venueTop: [],
  recent: [],
  notices: []
})
const venueOptions = ref([])
const pieRef = ref(null)
const barRef = ref(null)
let pieChart = null
let barChart = null

/** 是否超级管理员（若依 root） */
const isAdmin = computed(() => {
  return (userStore.roles || []).includes('admin') || (userStore.permissions || []).includes('*:*:*')
})

/** 按时段问候 */
const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了'
  if (h < 12) return '早上好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

/** 四张统计卡片 */
const statCards = computed(() => {
  const s = stats.value
  return [
    { label: isAdmin.value ? '待审批申报' : '我的待审批', value: s.pending, cls: 'text-warning', foot: '等待管理员审批', path: isAdmin.value ? '/venue/apply' : '/venue/myapply' },
    { label: '已通过', value: s.passed, cls: 'text-success', foot: '已批准占用场地', path: isAdmin.value ? '/venue/apply' : '/venue/myapply' },
    { label: '已驳回', value: s.rejected, cls: 'text-danger', foot: '可修改后重新申请', path: isAdmin.value ? '/venue/apply' : '/venue/myapply' },
    { label: '已撤销', value: s.withdrawn, cls: 'text-info', foot: '申请人主动撤回', path: isAdmin.value ? '/venue/apply' : '/venue/myapply' }
  ]
})

/** 查询统计数据 */
function getStats() {
  loading.value = true
  getApplyStats().then(res => {
    stats.value = res.data || stats.value
    loading.value = false
    nextTick(() => {
      renderPie()
      if (isAdmin.value) {
        renderBar()
      }
      handleResize()
    })
  }).catch(() => {
    loading.value = false
  })
}

/** 加载场地列表（用于把 venueId 显示成场地名称） */
function getVenues() {
  listVenue({ pageNum: 1, pageSize: 999 }).then(res => {
    venueOptions.value = res.rows || []
  })
}

/** 场地ID 转 场地名称 */
function venueName(id) {
  const v = venueOptions.value.find(item => item.venueId === id)
  return v ? v.venueName : id
}

/** HH:mm:ss 截成 HH:mm 展示 */
function hm(t) {
  return t ? String(t).substring(0, 5) : '-'
}

/** 去掉公告里的 HTML 标签并截断 */
function stripHtml(html) {
  if (!html) return ''
  const text = String(html).replace(/<[^>]+>/g, '').replace(/&nbsp;/g, ' ').trim()
  return text.length > 90 ? text.substring(0, 90) + '...' : text
}

/** 路由跳转 */
function go(path) {
  router.push(path)
}

/** 渲染状态占比环形图 */
function renderPie() {
  if (!pieRef.value) return
  if (!pieChart) {
    pieChart = echarts.init(pieRef.value)
  }
  const s = stats.value
  pieChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, itemWidth: 12, itemHeight: 12 },
    series: [
      {
        name: '申报状态',
        type: 'pie',
        radius: ['45%', '68%'],
        center: ['50%', '45%'],
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        data: [
          { name: '待审批', value: s.pending },
          { name: '已通过', value: s.passed },
          { name: '已驳回', value: s.rejected },
          { name: '已撤销', value: s.withdrawn }
        ]
      }
    ]
  })
}

/** 渲染场地使用率 Top5 横向柱状图（仅管理员） */
function renderBar() {
  if (!barRef.value) return
  if (!barChart) {
    barChart = echarts.init(barRef.value)
  }
  const top = stats.value.venueTop || []
  barChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 10, right: 28, top: 10, bottom: 10, containLabel: true },
    xAxis: { type: 'value', minInterval: 1 },
    yAxis: { type: 'category', inverse: true, data: top.map(i => i.name) },
    series: [
      {
        type: 'bar',
        barWidth: 16,
        label: { show: true, position: 'right' },
        itemStyle: { borderRadius: [0, 4, 4, 0] },
        data: top.map(i => i.count)
      }
    ]
  })
}

/** 窗口尺寸变化时重绘图表 */
function handleResize() {
  pieChart && pieChart.resize()
  barChart && barChart.resize()
}

onMounted(() => {
  getVenues()
  getStats()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  pieChart && pieChart.dispose()
  barChart && barChart.dispose()
})
</script>

<style scoped>
.home-page .welcome-card {
  margin-bottom: 16px;
}
.welcome-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
}
.welcome-title {
  font-size: 18px;
  font-weight: 500;
  color: var(--el-text-color-primary);
  line-height: 1.6;
}
.welcome-sub {
  margin-top: 4px;
  font-size: 13px;
  color: var(--el-text-color-secondary);
}
.welcome-meta {
  margin-left: 12px;
  color: var(--el-text-color-placeholder);
}
.stat-row {
  margin-bottom: 16px;
}
.stat-card {
  cursor: pointer;
}
.stat-label {
  font-size: 13px;
  color: var(--el-text-color-secondary);
}
.stat-value {
  margin: 6px 0;
  font-size: 28px;
  font-weight: 500;
  line-height: 1.2;
}
.stat-foot {
  font-size: 12px;
  color: var(--el-text-color-placeholder);
}
.text-warning {
  color: var(--el-color-warning);
}
.text-success {
  color: var(--el-color-success);
}
.text-danger {
  color: var(--el-color-danger);
}
.text-info {
  color: var(--el-color-info);
}
.panel-card {
  margin-bottom: 16px;
}
.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 14px;
  font-weight: 500;
}
.chart-box {
  width: 100%;
  height: 240px;
}
.notice-item + .notice-item {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--el-border-color-lighter);
}
.notice-title {
  font-size: 13px;
  font-weight: 500;
  color: var(--el-text-color-primary);
  line-height: 1.6;
}
.notice-body {
  margin-top: 4px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
  line-height: 1.6;
}
</style>
