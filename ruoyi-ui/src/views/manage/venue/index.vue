<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="120px">
      <el-form-item label="场地名称" prop="venueName">
        <el-input
          v-model="queryParams.venueName"
          placeholder="请输入场地名称"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="Plus"
          @click="handleAdd"
          v-hasPermi="['manage:venue:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="Edit"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['manage:venue:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="Delete"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['manage:venue:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          @click="handleExport"
          v-hasPermi="['manage:venue:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="venueList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="场地编号" align="center" prop="venueCode" />
      <el-table-column label="场地名称" align="center" prop="venueName" />
      <el-table-column label="场地分类" align="center" prop="categoryId">
        <template #default="scope">
          <span>{{ categoryName(scope.row.categoryId) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="所在楼栋" align="center" prop="building" />
      <el-table-column label="具体位置" align="center" prop="location" />
      <el-table-column label="容纳人数" align="center" prop="capacity" />
      <el-table-column label="每日开放开始时间" align="center" prop="openTime" width="180">
        <template #default="scope">
          <span>{{ scope.row.openTime }}</span>
        </template>
      </el-table-column>
      <el-table-column label="每日开放结束时间" align="center" prop="closeTime" width="180">
        <template #default="scope">
          <span>{{ scope.row.closeTime }}</span>
        </template>
      </el-table-column>
      <el-table-column label="场地负责人" align="center" prop="manager" />
      <el-table-column label="负责人电话" align="center" prop="phone" />
      <el-table-column label="状态" align="center" prop="status">
        <template #default="scope">
          <dict-tag :options="biz_venue_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="250">
        <template #default="scope">
          <el-button link type="primary" icon="Calendar" @click="handleCalendar(scope.row)" v-hasPermi="['manage:venue:query']">占用日历</el-button>
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['manage:venue:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['manage:venue:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <pagination
      v-show="total>0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改场地信息对话框 -->
    <el-dialog :title="title" v-model="open" width="560px" append-to-body>
      <el-form ref="venueRef" :model="form" :rules="rules" label-width="140px">
        <el-row>
          <el-col :span="24">
            <el-form-item label="场地编号" prop="venueCode">
              <el-input v-model="form.venueCode" placeholder="请输入场地编号" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="场地名称" prop="venueName">
              <el-input v-model="form.venueName" placeholder="请输入场地名称" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="场地分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择场地分类">
                <el-option v-for="item in categoryOptions" :key="item.categoryId" :label="item.categoryName" :value="item.categoryId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="所在楼栋" prop="building">
              <el-input v-model="form.building" placeholder="请输入所在楼栋" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="具体位置" prop="location">
              <el-input v-model="form.location" placeholder="请输入具体位置" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="容纳人数" prop="capacity">
              <el-input v-model="form.capacity" placeholder="请输入容纳人数" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="每日开放开始时间" prop="openTime">
              <el-time-picker clearable
                v-model="form.openTime"
                format="HH:mm:ss"
                value-format="HH:mm:ss"
                placeholder="请选择每日开放开始时间">
              </el-time-picker>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="每日开放结束时间" prop="closeTime">
              <el-time-picker clearable
                v-model="form.closeTime"
                format="HH:mm:ss"
                value-format="HH:mm:ss"
                placeholder="请选择每日开放结束时间">
              </el-time-picker>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="场地负责人" prop="manager">
              <el-input v-model="form.manager" placeholder="请输入场地负责人" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="负责人电话" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入负责人电话" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择状态">
                <el-option v-for="dict in biz_venue_status" :key="dict.value" :label="dict.label" :value="dict.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 场地占用日历对话框 -->
    <el-dialog :title="calendarTitle" v-model="calendarOpen" width="760px" append-to-body>
      <div class="cal-tip">点击日期查看当天占用明细；数字表示当天已占用（待审批 + 已通过）的申报条数</div>
      <el-calendar v-model="calendarDate">
        <template #date-cell="{ data }">
          <div class="cal-cell" :class="{ 'cal-busy': (calMap[data.day] || 0) > 0 }">
            <div class="cal-day">{{ data.day.split('-')[2] }}</div>
            <div class="cal-count" v-if="(calMap[data.day] || 0) > 0">{{ calMap[data.day] }} 条</div>
          </div>
        </template>
      </el-calendar>
      <div class="day-title">{{ calendarDay }} 占用明细</div>
      <el-table v-if="dayList.length" :data="dayList" size="small" border>
        <el-table-column label="时段" width="150" align="center">
          <template #default="scope">
            <span>{{ hm(scope.row.startTime) }} - {{ hm(scope.row.endTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="活动名称" align="center" prop="activityName" show-overflow-tooltip />
        <el-table-column label="活动类型" width="110" align="center" prop="activityType">
          <template #default="scope">
            <dict-tag :options="biz_activity_type" :value="scope.row.activityType" />
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center" prop="status">
          <template #default="scope">
            <dict-tag :options="biz_apply_status" :value="scope.row.status" />
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="当天没有占用记录" :image-size="50" />
    </el-dialog>
  </div>
</template>

<script setup name="Venue">
import { listVenue, getVenue, delVenue, addVenue, updateVenue } from "@/api/manage/venue"
import { listCategory } from "@/api/manage/category"
import { getVenueCalendar, getVenueDay } from "@/api/manage/apply"

const { proxy } = getCurrentInstance()
const { biz_venue_status, biz_apply_status, biz_activity_type } = proxy.useDict("biz_venue_status", "biz_apply_status", "biz_activity_type")
const categoryOptions = ref([])

const venueList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref("")

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    venueCode: undefined,
    venueName: undefined,
    categoryId: undefined,
    building: undefined,
    location: undefined,
    capacity: undefined,
    openTime: undefined,
    closeTime: undefined,
    manager: undefined,
    phone: undefined,
    status: undefined,
  },
  rules: {
    venueCode: [
      { required: true, message: "场地编号不能为空", trigger: "blur" }
    ],
    venueName: [
      { required: true, message: "场地名称不能为空", trigger: "blur" }
    ],
    categoryId: [
      { required: true, message: "场地分类ID不能为空", trigger: "blur" }
    ],
  }
})

const { queryParams, form, rules } = toRefs(data)

/** 查询场地信息列表 */
function getList() {
  loading.value = true
  listVenue(queryParams.value).then(response => {
    venueList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

/** 取消按钮 */
function cancel() {
  open.value = false
  reset()
}

/** 表单重置 */
function reset() {
  form.value = {
    venueId: null,
    venueCode: null,
    venueName: null,
    categoryId: null,
    building: null,
    location: null,
    capacity: null,
    openTime: null,
    closeTime: null,
    manager: null,
    phone: null,
    status: null,
    delFlag: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null
  }
  proxy.resetForm("venueRef")
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm("queryRef")
  handleQuery()
}

/** 多选框选中数据 */
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.venueId)
  single.value = selection.length != 1
  multiple.value = !selection.length
}

/** 新增按钮操作 */
function handleAdd() {
  reset()
  open.value = true
  title.value = "添加场地信息"
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset()
  const _venueId = row.venueId || ids.value
  getVenue(_venueId).then(response => {
    form.value = response.data
    open.value = true
    title.value = "修改场地信息"
  })
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["venueRef"].validate(valid => {
    if (valid) {
      if (form.value.venueId != null) {
        updateVenue(form.value).then(() => {
          proxy.$modal.msgSuccess("修改成功")
          open.value = false
          getList()
        })
      } else {
        addVenue(form.value).then(() => {
          proxy.$modal.msgSuccess("新增成功")
          open.value = false
          getList()
        })
      }
    }
  })
}

/** 删除按钮操作 */
function handleDelete(row) {
  const _venueIds = row.venueId || ids.value
  proxy.$modal.confirm('是否确认删除场地信息编号为"' + _venueIds + '"的数据项？').then(function() {
    return delVenue(_venueIds)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => {})
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download('manage/venue/export', {
    ...queryParams.value
  }, `venue_${new Date().getTime()}.xlsx`)
}

/** 加载场地分类下拉（仅拥有分类查询权限时请求，避免申请人只读页出现无权限提示） */
function getCategoryOptions() {
  if (!proxy.$auth.hasPermi('manage:category:list')) return
  listCategory({ pageNum: 1, pageSize: 999 }).then(res => {
    categoryOptions.value = res.rows || []
  })
}

/** 分类ID 转 分类名称 */
function categoryName(id) {
  const c = categoryOptions.value.find(item => item.categoryId === id)
  return c ? c.categoryName : id
}

// ---------- 场地占用日历 ----------
const calendarOpen = ref(false)
const calendarTitle = ref("场地占用日历")
const calendarDate = ref(new Date())
const calendarDay = ref("")
const calendarVenueId = ref(null)
const calMap = ref({})
const dayList = ref([])

/** 打开占用日历 */
function handleCalendar(row) {
  calendarVenueId.value = row.venueId
  calendarTitle.value = "场地占用日历 - " + row.venueName
  calendarDate.value = new Date()
  calendarOpen.value = true
  loadMonth(proxy.parseTime(calendarDate.value, '{y}-{m}'))
  loadDay()
}

/** 加载某月每日占用数量 */
function loadMonth(month) {
  if (!calendarVenueId.value || !month) return
  getVenueCalendar({ venueId: calendarVenueId.value, month: month }).then(res => {
    const map = {}
    const days = (res.data && res.data.days) || []
    days.forEach(item => {
      map[item.date] = Number(item.count)
    })
    calMap.value = map
  })
}

/** 加载某日占用明细 */
function loadDay() {
  if (!calendarVenueId.value) return
  const day = proxy.parseTime(calendarDate.value, '{y}-{m}-{d}')
  calendarDay.value = day
  getVenueDay({ venueId: calendarVenueId.value, useDate: day }).then(res => {
    dayList.value = res.data || []
  })
}

/** HH:mm:ss 截成 HH:mm 展示 */
function hm(t) {
  return t ? String(t).substring(0, 5) : "-"
}

watch(calendarDate, val => {
  if (!calendarOpen.value) return
  loadMonth(proxy.parseTime(val, '{y}-{m}'))
  loadDay()
})

getList()
getCategoryOptions()
</script>

<style scoped>
.cal-tip {
  margin-bottom: 8px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
.cal-cell {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  line-height: 1.4;
}
.cal-cell.cal-busy {
  border-radius: 4px;
  background: var(--el-color-warning-light-9);
  color: var(--el-color-warning);
  font-weight: 500;
}
.cal-count {
  font-size: 11px;
}
.day-title {
  margin: 12px 0 8px;
  font-size: 14px;
  font-weight: 500;
  color: var(--el-text-color-primary);
}
</style>
