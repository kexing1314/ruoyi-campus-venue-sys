<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="100px">
      <el-form-item label="申报单号" prop="applyNo">
        <el-input
          v-model="queryParams.applyNo"
          placeholder="请输入申报单号"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="活动名称" prop="activityName">
        <el-input
          v-model="queryParams.activityName"
          placeholder="请输入活动名称"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="使用日期" prop="useDate">
        <el-date-picker clearable
          v-model="queryParams.useDate"
          type="date"
          value-format="YYYY-MM-DD"
          placeholder="请选择使用日期">
        </el-date-picker>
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
          v-hasPermi="['manage:apply:add']"
        >新增申报</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="applyList">
      <el-table-column label="申报单号" align="center" prop="applyNo" width="200" />
      <el-table-column label="申报场地" align="center" prop="venueId">
        <template #default="scope">
          <span>{{ venueName(scope.row.venueId) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="活动名称" align="center" prop="activityName" />
      <el-table-column label="活动类型" align="center" prop="activityType">
        <template #default="scope">
          <dict-tag :options="biz_activity_type" :value="scope.row.activityType" />
        </template>
      </el-table-column>
      <el-table-column label="使用日期" align="center" prop="useDate" width="110">
        <template #default="scope">
          <span>{{ parseTime(scope.row.useDate, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="开始时间" align="center" prop="startTime" width="100">
        <template #default="scope">
          <span>{{ scope.row.startTime }}</span>
        </template>
      </el-table-column>
      <el-table-column label="结束时间" align="center" prop="endTime" width="100">
        <template #default="scope">
          <span>{{ scope.row.endTime }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status">
        <template #default="scope">
          <dict-tag :options="biz_apply_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="审批人" align="center" prop="approveName" />
      <el-table-column label="审批时间" align="center" prop="approveTime" width="180">
        <template #default="scope">
          <span>{{ parseTime(scope.row.approveTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="160">
        <template #default="scope">
          <el-button link type="primary" icon="View" @click="handleDetail(scope.row)">详情</el-button>
          <el-button link type="primary" icon="RefreshLeft" @click="handleWithdraw(scope.row)" v-if="scope.row.status === '0'">撤回</el-button>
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

    <!-- 新增申报对话框 -->
    <el-dialog :title="title" v-model="open" width="560px" append-to-body>
      <el-form ref="applyRef" :model="form" :rules="rules" label-width="120px">
        <el-row>
          <el-col :span="24">
            <el-form-item label="申报场地" prop="venueId">
              <el-select v-model="form.venueId" placeholder="请选择场地">
                <el-option v-for="item in venueOptions" :key="item.venueId" :label="item.venueName" :value="item.venueId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="活动名称" prop="activityName">
              <el-input v-model="form.activityName" placeholder="请输入活动名称" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="活动类型" prop="activityType">
              <el-select v-model="form.activityType" placeholder="请选择活动类型">
                <el-option v-for="dict in biz_activity_type" :key="dict.value" :label="dict.label" :value="dict.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="使用日期" prop="useDate">
              <el-date-picker clearable
                v-model="form.useDate"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="请选择使用日期">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker clearable
                v-model="form.startTime"
                type="time"
                value-format="HH:mm:ss"
                placeholder="请选择开始时间">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker clearable
                v-model="form.endTime"
                type="time"
                value-format="HH:mm:ss"
                placeholder="请选择结束时间">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="预计参与人数" prop="expectNum">
              <el-input v-model="form.expectNum" placeholder="请输入预计参与人数" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="申请事由" prop="reason">
              <el-input v-model="form.reason" type="textarea" placeholder="请输入申请事由" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">提 交</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 申报详情对话框 -->
    <el-dialog title="申报详情" v-model="detailOpen" width="680px" append-to-body>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="申报单号">{{ detail.applyNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <dict-tag :options="biz_apply_status" :value="detail.status" />
        </el-descriptions-item>
        <el-descriptions-item label="申报场地">{{ venueName(detail.venueId) }}</el-descriptions-item>
        <el-descriptions-item label="活动名称">{{ detail.activityName }}</el-descriptions-item>
        <el-descriptions-item label="活动类型">
          <dict-tag :options="biz_activity_type" :value="detail.activityType" />
        </el-descriptions-item>
        <el-descriptions-item label="使用日期">{{ parseTime(detail.useDate, '{y}-{m}-{d}') }}</el-descriptions-item>
        <el-descriptions-item label="使用时间">{{ detail.startTime }} - {{ detail.endTime }}</el-descriptions-item>
        <el-descriptions-item label="预计参与人数">{{ detail.expectNum }}</el-descriptions-item>
        <el-descriptions-item label="申请事由" :span="2">{{ detail.reason }}</el-descriptions-item>
        <el-descriptions-item label="审批人" :span="2">{{ detail.approveName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审批意见" :span="2">{{ detail.approveRemark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-divider content-position="left">审批记录</el-divider>
      <el-timeline v-if="timeline.length">
        <el-timeline-item
          v-for="item in timeline"
          :key="item.approvalId"
          :timestamp="parseTime(item.approveTime, '{y}-{m}-{d} {h}:{i}:{s}')"
          placement="top"
          :type="timelineType(item.result)"
        >
          <div>
            <span style="font-weight: 500">{{ item.nodeName }}</span>
            <dict-tag :options="biz_approval_result" :value="item.result" style="margin-left: 8px" />
            <span style="margin-left: 8px; color: var(--el-text-color-secondary)">{{ item.approveName }}</span>
          </div>
          <div v-if="item.opinion" style="margin-top: 4px">{{ item.opinion }}</div>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-else description="暂无审批记录" :image-size="60" />
    </el-dialog>
  </div>
</template>

<script setup name="MyApply">
import { listMyApply, submitApply, withdrawApply } from "@/api/manage/apply"
import { listVenue } from "@/api/manage/venue"
import { listApproval } from "@/api/manage/approval"

const { proxy } = getCurrentInstance()
const { biz_apply_status, biz_activity_type, biz_approval_result } = proxy.useDict("biz_apply_status", "biz_activity_type", "biz_approval_result")
const venueOptions = ref([])

const applyList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const total = ref(0)
const title = ref("")
const detailOpen = ref(false)
const detail = ref({})
const timeline = ref([])
const detailId = ref(null)

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    applyNo: undefined,
    activityName: undefined,
    useDate: undefined
  },
  rules: {
    venueId: [
      { required: true, message: "请选择申报场地", trigger: "change" }
    ],
    contactPhone: [
      { required: true, message: "联系电话不能为空", trigger: "blur" }
    ],
    activityName: [
      { required: true, message: "活动名称不能为空", trigger: "blur" }
    ],
    activityType: [
      { required: true, message: "请选择活动类型", trigger: "change" }
    ],
    useDate: [
      { required: true, message: "使用日期不能为空", trigger: "change" }
    ],
    startTime: [
      { required: true, message: "开始时间不能为空", trigger: "change" }
    ],
    endTime: [
      { required: true, message: "结束时间不能为空", trigger: "change" }
    ],
  }
})

const { queryParams, form, rules } = toRefs(data)

/** 查询我的申报列表 */
function getList() {
  loading.value = true
  listMyApply(queryParams.value).then(response => {
    applyList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

/** 加载场地下拉 */
function getVenueOptions() {
  listVenue({ pageNum: 1, pageSize: 999 }).then(res => {
    venueOptions.value = res.rows || []
  })
}

/** 场地ID 转 场地名称 */
function venueName(id) {
  const v = venueOptions.value.find(item => item.venueId === id)
  return v ? v.venueName : id
}

/** 审批结果对应的节点颜色 */
function timelineType(result) {
  if (result === "0") return "success"
  if (result === "1") return "danger"
  if (result === "2") return "info"
  return "primary"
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

/** 新增按钮操作 */
function handleAdd() {
  reset()
  open.value = true
  title.value = "新增场地申报"
}

/** 表单重置 */
function reset() {
  form.value = {
    applyId: null,
    venueId: null,
    contactPhone: null,
    activityName: null,
    activityType: "0",
    useDate: null,
    startTime: null,
    endTime: null,
    expectNum: null,
    reason: null
  }
  proxy.resetForm("applyRef")
}

/** 取消按钮 */
function cancel() {
  open.value = false
  reset()
}

/** 提交申报 */
function submitForm() {
  proxy.$refs["applyRef"].validate(valid => {
    if (!valid) return
    submitApply(form.value).then(() => {
      proxy.$modal.msgSuccess("提交成功，请等待管理员审批")
      open.value = false
      getList()
    })
  })
}

/** 撤回申报 */
function handleWithdraw(row) {
  proxy.$modal.confirm('确认撤回申报单 "' + row.applyNo + '" 吗？撤回后不可恢复。').then(() => {
    return withdrawApply(row.applyId)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("撤回成功")
  }).catch(() => {})
}

/** 查看详情 + 审批记录 */
function handleDetail(row) {
  detail.value = row
  timeline.value = []
  detailOpen.value = true
  listApproval({ applyId: row.applyId, pageNum: 1, pageSize: 50 }).then(res => {
    timeline.value = (res.rows || []).sort((a, b) => a.approvalId - b.approvalId)
  })
}

getList()
getVenueOptions()
</script>
