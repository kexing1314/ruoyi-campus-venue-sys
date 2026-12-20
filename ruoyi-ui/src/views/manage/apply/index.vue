<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="120px">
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
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="Edit"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['manage:apply:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="Delete"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['manage:apply:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          @click="handleExport"
          v-hasPermi="['manage:apply:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="applyList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="申报单号" align="center" prop="applyNo" />
      <el-table-column label="申报场地" align="center" prop="venueId">
        <template #default="scope">
          <span>{{ venueName(scope.row.venueId) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="申报人姓名" align="center" prop="applicantName" />
      <el-table-column label="活动名称" align="center" prop="activityName" />
      <el-table-column label="活动类型" align="center" prop="activityType">
        <template #default="scope">
          <dict-tag :options="biz_activity_type" :value="scope.row.activityType" />
        </template>
      </el-table-column>
      <el-table-column label="使用日期" align="center" prop="useDate" width="180">
        <template #default="scope">
          <span>{{ parseTime(scope.row.useDate, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="开始时间" align="center" prop="startTime" width="180">
        <template #default="scope">
          <span>{{ scope.row.startTime }}</span>
        </template>
      </el-table-column>
      <el-table-column label="结束时间" align="center" prop="endTime" width="180">
        <template #default="scope">
          <span>{{ scope.row.endTime }}</span>
        </template>
      </el-table-column>
      <el-table-column label="预计参与人数" align="center" prop="expectNum" />
      <el-table-column label="状态" align="center" prop="status">
        <template #default="scope">
          <dict-tag :options="biz_apply_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="审批人姓名" align="center" prop="approveName" />
      <el-table-column label="审批时间" align="center" prop="approveTime" width="180">
        <template #default="scope">
          <span>{{ parseTime(scope.row.approveTime, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Check" @click="handleApprove(scope.row)" v-hasPermi="['manage:apply:edit']" v-if="scope.row.status === '0'">审批</el-button>
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['manage:apply:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['manage:apply:remove']">删除</el-button>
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

    <!-- 添加或修改场地申报单对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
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
              <el-time-picker clearable
                v-model="form.startTime"
                format="HH:mm:ss"
                value-format="HH:mm:ss"
                placeholder="请选择开始时间">
              </el-time-picker>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="结束时间" prop="endTime">
              <el-time-picker clearable
                v-model="form.endTime"
                format="HH:mm:ss"
                value-format="HH:mm:ss"
                placeholder="请选择结束时间">
              </el-time-picker>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="预计参与人数" prop="expectNum">
              <el-input v-model="form.expectNum" placeholder="请输入预计参与人数" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="申请事由" prop="reason">
              <el-input v-model="form.reason" type="textarea" placeholder="请输入内容" />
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

    <!-- 审批场地申报对话框 -->
    <el-dialog :title="'审批申报单 ' + approveForm.applyNo" v-model="approveOpen" width="520px" append-to-body>
      <el-form ref="approveRef" :model="approveForm" :rules="approveRules" label-width="100px">
        <el-form-item label="活动名称">
          <el-input v-model="approveForm.activityName" disabled />
        </el-form-item>
        <el-form-item label="申报场地">
          <el-input v-model="approveForm.venueName" disabled />
        </el-form-item>
        <el-form-item label="使用时间">
          <el-input v-model="approveForm.timeText" disabled />
        </el-form-item>
        <el-form-item label="审批结果" prop="status">
          <el-radio-group v-model="approveForm.status">
            <el-radio value="1">通过</el-radio>
            <el-radio value="2">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审批意见" prop="approveRemark">
          <el-input v-model="approveForm.approveRemark" type="textarea" placeholder="请输入审批意见（驳回时必填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitApprove">确 定</el-button>
          <el-button @click="approveOpen = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Apply">
import { listApply, getApply, delApply, addApply, updateApply, submitApply, approveApply } from "@/api/manage/apply"
import { listVenue } from "@/api/manage/venue"

const { proxy } = getCurrentInstance()
const { biz_apply_status, biz_activity_type } = proxy.useDict("biz_apply_status", "biz_activity_type")
const venueOptions = ref([])

const applyList = ref([])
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
    applyNo: undefined,
    venueId: undefined,
    userId: undefined,
    deptId: undefined,
    applicantName: undefined,
    contactPhone: undefined,
    activityName: undefined,
    activityType: undefined,
    useDate: undefined,
    startTime: undefined,
    endTime: undefined,
    expectNum: undefined,
    reason: undefined,
    status: undefined,
    approveBy: undefined,
    approveName: undefined,
    approveTime: undefined,
    approveRemark: undefined,
  },
  rules: {
    venueId: [
      { required: true, message: "请选择申报场地", trigger: "change" }
    ],
    activityName: [
      { required: true, message: "活动名称不能为空", trigger: "blur" }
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

/** 查询场地申报单列表 */
function getList() {
  loading.value = true
  listApply(queryParams.value).then(response => {
    applyList.value = response.rows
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
    applyId: null,
    applyNo: null,
    venueId: null,
    userId: null,
    deptId: null,
    applicantName: null,
    contactPhone: null,
    activityName: null,
    activityType: null,
    useDate: null,
    startTime: null,
    endTime: null,
    expectNum: null,
    reason: null,
    status: null,
    approveBy: null,
    approveName: null,
    approveTime: null,
    approveRemark: null,
    delFlag: null,
    createBy: null,
    createTime: null,
    updateBy: null,
    updateTime: null,
    remark: null
  }
  proxy.resetForm("applyRef")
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
  ids.value = selection.map(item => item.applyId)
  single.value = selection.length != 1
  multiple.value = !selection.length
}

/** 新增按钮操作 */
function handleAdd() {
  reset()
  open.value = true
  title.value = "添加场地申报单"
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset()
  const _applyId = row.applyId || ids.value
  getApply(_applyId).then(response => {
    form.value = response.data
    open.value = true
    title.value = "修改场地申报单"
  })
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["applyRef"].validate(valid => {
    if (valid) {
      if (form.value.applyId != null) {
        updateApply(form.value).then(() => {
          proxy.$modal.msgSuccess("修改成功")
          open.value = false
          getList()
        })
      } else {
        submitApply(form.value).then(() => {
          proxy.$modal.msgSuccess("提交成功，请等待管理员审批")
          open.value = false
          getList()
        })
      }
    }
  })
}

/** 删除按钮操作 */
function handleDelete(row) {
  const _applyIds = row.applyId || ids.value
  proxy.$modal.confirm('是否确认删除场地申报单编号为"' + _applyIds + '"的数据项？').then(function() {
    return delApply(_applyIds)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => {})
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download('manage/apply/export', {
    ...queryParams.value
  }, `apply_${new Date().getTime()}.xlsx`)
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

// ---------- 审批（通过 / 驳回） ----------
const approveOpen = ref(false)
const approveForm = reactive({
  applyId: null,
  applyNo: "",
  activityName: "",
  venueName: "",
  timeText: "",
  status: "1",
  approveRemark: ""
})
const approveRules = {
  status: [{ required: true, message: "请选择审批结果", trigger: "change" }]
}

/** 打开审批弹窗 */
function handleApprove(row) {
  approveForm.applyId = row.applyId
  approveForm.applyNo = row.applyNo
  approveForm.activityName = row.activityName
  approveForm.venueName = venueName(row.venueId)
  approveForm.timeText = proxy.parseTime(row.useDate, '{y}-{m}-{d}') + ' ' + row.startTime + ' - ' + row.endTime
  approveForm.status = "1"
  approveForm.approveRemark = ""
  approveOpen.value = true
}

/** 提交审批 */
function submitApprove() {
  proxy.$refs["approveRef"].validate(valid => {
    if (!valid) return
    if (approveForm.status === "2" && !approveForm.approveRemark.trim()) {
      proxy.$modal.msgWarning("驳回时请填写审批意见")
      return
    }
    approveApply({
      applyId: approveForm.applyId,
      status: approveForm.status,
      approveRemark: approveForm.approveRemark
    }).then(() => {
      proxy.$modal.msgSuccess(approveForm.status === "1" ? "已通过该申报" : "已驳回该申报")
      approveOpen.value = false
      getList()
    })
  })
}

getList()
getVenueOptions()
</script>
