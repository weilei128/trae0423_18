<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title">Offer管理</div>
      <el-button type="primary" @click="handleAdd">
        <i class="el-icon-plus"></i> 新建Offer
      </el-button>
    </div>

    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="候选人">
        <el-input v-model="searchForm.keyword" placeholder="姓名/电话" clearable style="width: 150px" />
      </el-form-item>
      <el-form-item label="职位">
        <el-select v-model="searchForm.positionId" placeholder="请选择职位" clearable style="width: 150px">
          <el-option
            v-for="item in positionOptions"
            :key="item.id"
            :label="item.positionName"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width: 120px">
          <el-option label="待发送" value="DRAFT" />
          <el-option label="已发送" value="SENT" />
          <el-option label="待确认" value="PENDING_CONFIRM" />
          <el-option label="已接受" value="ACCEPTED" />
          <el-option label="已拒绝" value="REJECTED" />
          <el-option label="已归档" value="ARCHIVED" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="offerList" border v-loading="loading">
      <el-table-column prop="candidateName" label="候选人" width="100" />
      <el-table-column prop="positionName" label="应聘职位" width="120" />
      <el-table-column prop="salaryMin" label="薪资范围" width="120">
        <template slot-scope="scope">
          {{ scope.row.salaryMin }} - {{ scope.row.salaryMax }}K
        </template>
      </el-table-column>
      <el-table-column prop="offerType" label="Offer类型" width="100">
        <template slot-scope="scope">
          {{ getOfferTypeText(scope.row.offerType) }}
        </template>
      </el-table-column>
      <el-table-column prop="entryDate" label="入职日期" width="120" />
      <el-table-column prop="probationMonths" label="试用期" width="100">
        <template slot-scope="scope">
          {{ scope.row.probationMonths || 0 }}个月
        </template>
      </el-table-column>
      <el-table-column prop="sentTime" label="发送时间" width="160">
        <template slot-scope="scope">
          {{ scope.row.sentTime || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="validityDays" label="有效期" width="100">
        <template slot-scope="scope">
          {{ scope.row.validityDays || 0 }}天
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="280" fixed="right">
        <template slot-scope="scope">
          <el-button type="text" size="small" @click="handleView(scope.row)">查看</el-button>
          <el-button type="text" size="small" v-if="scope.row.status === 'DRAFT'" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button type="text" size="small" v-if="scope.row.status === 'DRAFT'" @click="handleSend(scope.row)">发送</el-button>
          <el-button type="text" size="small" v-if="scope.row.status === 'SENT' || scope.row.status === 'PENDING_CONFIRM'" @click="handleAccept(scope.row)">接受</el-button>
          <el-button type="text" size="small" v-if="scope.row.status === 'SENT' || scope.row.status === 'PENDING_CONFIRM'" class="danger-text" @click="handleReject(scope.row)">拒绝</el-button>
          <el-button type="text" size="small" v-if="scope.row.status === 'ACCEPTED'" @click="handleArchive(scope.row)">归档</el-button>
          <el-button type="text" size="small" v-if="scope.row.status === 'ACCEPTED'" @click="handleOnboarding(scope.row)">入职</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      class="pagination"
      background
      layout="total, sizes, prev, pager, next, jumper"
      :page-sizes="[10, 20, 50, 100]"
      :page-size="searchForm.size"
      :current-page="searchForm.current"
      :total="total"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />

    <el-dialog title="Offer详情" :visible.sync="detailVisible" width="700px">
      <el-descriptions :column="2" border v-if="currentOffer">
        <el-descriptions-item label="候选人">{{ currentOffer.candidateName }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ currentOffer.phone }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ currentOffer.email }}</el-descriptions-item>
        <el-descriptions-item label="应聘职位">{{ currentOffer.positionName }}</el-descriptions-item>
        <el-descriptions-item label="Offer类型">
          {{ getOfferTypeText(currentOffer.offerType) }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentOffer.status)">
            {{ getStatusText(currentOffer.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="薪资最低">{{ currentOffer.salaryMin }}K</el-descriptions-item>
        <el-descriptions-item label="薪资最高">{{ currentOffer.salaryMax }}K</el-descriptions-item>
        <el-descriptions-item label="试用期">{{ currentOffer.probationMonths || 0 }}个月</el-descriptions-item>
        <el-descriptions-item label="试用期薪资">{{ currentOffer.probationSalary || '-' }}K</el-descriptions-item>
        <el-descriptions-item label="工作地点">{{ currentOffer.workLocation || '-' }}</el-descriptions-item>
        <el-descriptions-item label="入职日期">{{ currentOffer.entryDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="有效期">{{ currentOffer.validityDays || 0 }}天</el-descriptions-item>
        <el-descriptions-item label="发送时间">{{ currentOffer.sentTime || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-divider>其他信息</el-divider>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="福利待遇">{{ currentOffer.benefits || '无' }}</el-descriptions-item>
        <el-descriptions-item label="Offer内容">{{ currentOffer.offerContent || '无' }}</el-descriptions-item>
        <el-descriptions-item label="拒绝原因">{{ currentOffer.rejectReason || '无' }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ currentOffer.remark || '无' }}</el-descriptions-item>
      </el-descriptions>
      <span slot="footer" class="dialog-footer">
        <el-button @click="detailVisible = false">关闭</el-button>
      </span>
    </el-dialog>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="700px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="候选人" prop="candidateName">
              <el-input v-model="form.candidateName" placeholder="请输入候选人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="电话" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入电话" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关联面试" prop="interviewId">
              <el-select v-model="form.interviewId" placeholder="请选择关联面试" clearable style="width: 100%">
                <el-option
                  v-for="item in interviewOptions"
                  :key="item.id"
                  :label="item.candidateName + ' - ' + item.positionName"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="应聘职位" prop="positionId">
              <el-select v-model="form.positionId" placeholder="请选择职位" style="width: 100%" @change="handlePositionChange">
                <el-option
                  v-for="item in positionOptions"
                  :key="item.id"
                  :label="item.positionName"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Offer类型" prop="offerType">
              <el-select v-model="form.offerType" placeholder="请选择Offer类型" style="width: 100%">
                <el-option label="正式Offer" value="FORMAL" />
                <el-option label="实习Offer" value="INTERNSHIP" />
                <el-option label="社招Offer" value="SOCIAL" />
                <el-option label="校招Offer" value="CAMPUS" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="薪资最低(K)" prop="salaryMin">
              <el-input-number v-model="form.salaryMin" :min="0" :max="1000" :precision="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="薪资最高(K)" prop="salaryMax">
              <el-input-number v-model="form.salaryMax" :min="0" :max="1000" :precision="1" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="试用期(月)" prop="probationMonths">
              <el-input-number v-model="form.probationMonths" :min="0" :max="12" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="试用期薪资(K)" prop="probationSalary">
              <el-input-number v-model="form.probationSalary" :min="0" :max="1000" :precision="1" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="工作地点" prop="workLocation">
              <el-input v-model="form.workLocation" placeholder="请输入工作地点" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入职日期" prop="entryDate">
              <el-date-picker
                v-model="form.entryDate"
                type="date"
                placeholder="请选择入职日期"
                style="width: 100%"
                value-format="yyyy-MM-dd"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="有效期(天)" prop="validityDays">
          <el-input-number v-model="form.validityDays" :min="1" :max="365" />
        </el-form-item>
        <el-form-item label="福利待遇" prop="benefits">
          <el-input v-model="form.benefits" type="textarea" :rows="3" placeholder="请输入福利待遇" />
        </el-form-item>
        <el-form-item label="Offer内容" prop="offerContent">
          <el-input v-model="form.offerContent" type="textarea" :rows="4" placeholder="请输入Offer详细内容" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </span>
    </el-dialog>

    <el-dialog title="拒绝Offer" :visible.sync="rejectVisible" width="500px">
      <el-form :model="rejectForm" :rules="rejectRules" ref="rejectFormRef" label-width="100px">
        <el-form-item label="候选人">
          <el-input :value="currentOffer?.candidateName" disabled />
        </el-form-item>
        <el-form-item label="拒绝原因" prop="rejectReason">
          <el-input v-model="rejectForm.rejectReason" type="textarea" :rows="3" placeholder="请输入拒绝原因" />
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitReject">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import {
  getOfferPage, getOffer, createOffer, updateOffer, sendOffer,
  acceptOffer, rejectOffer, archiveOffer, getActivePositions,
  getInterviewList, createOnboarding
} from '@/api'

export default {
  name: 'Offer',
  data() {
    return {
      loading: false,
      offerList: [],
      positionOptions: [],
      interviewOptions: [],
      total: 0,
      searchForm: {
        current: 1,
        size: 10,
        keyword: '',
        positionId: null,
        status: ''
      },
      detailVisible: false,
      dialogVisible: false,
      rejectVisible: false,
      dialogTitle: '新建Offer',
      currentOffer: null,
      form: {
        id: null,
        interviewId: null,
        resumeId: null,
        positionId: null,
        positionName: '',
        candidateName: '',
        phone: '',
        email: '',
        offerType: 'FORMAL',
        salaryMin: 0,
        salaryMax: 0,
        probationMonths: 3,
        probationSalary: 0,
        workLocation: '',
        entryDate: '',
        validityDays: 7,
        benefits: '',
        offerContent: '',
        remark: '',
        status: 'DRAFT'
      },
      rejectForm: {
        id: null,
        rejectReason: ''
      },
      rules: {
        candidateName: [
          { required: true, message: '请输入候选人姓名', trigger: 'blur' }
        ],
        phone: [
          { required: true, message: '请输入电话', trigger: 'blur' }
        ],
        positionId: [
          { required: true, message: '请选择职位', trigger: 'change' }
        ],
        salaryMin: [
          { required: true, message: '请输入薪资最低', trigger: 'blur' }
        ],
        salaryMax: [
          { required: true, message: '请输入薪资最高', trigger: 'blur' }
        ]
      },
      rejectRules: {
        rejectReason: [
          { required: true, message: '请输入拒绝原因', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.fetchPositions()
    this.fetchInterviews()
    this.fetchData()
  },
  methods: {
    fetchPositions() {
      getActivePositions().then(res => {
        this.positionOptions = res.data || []
      })
    },
    fetchInterviews() {
      getInterviewList().then(res => {
        this.interviewOptions = (res.data || []).filter(item => item.status === 'PASSED')
      })
    },
    fetchData() {
      this.loading = true
      getOfferPage(this.searchForm).then(res => {
        this.offerList = res.data?.records || []
        this.total = res.data?.total || 0
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    handleSearch() {
      this.searchForm.current = 1
      this.fetchData()
    },
    handleReset() {
      this.searchForm = {
        current: 1,
        size: 10,
        keyword: '',
        positionId: null,
        status: ''
      }
      this.fetchData()
    },
    handleSizeChange(val) {
      this.searchForm.size = val
      this.fetchData()
    },
    handleCurrentChange(val) {
      this.searchForm.current = val
      this.fetchData()
    },
    handleAdd() {
      this.dialogTitle = '新建Offer'
      this.resetForm()
      this.dialogVisible = true
    },
    handleView(row) {
      getOffer(row.id).then(res => {
        this.currentOffer = res.data
        this.detailVisible = true
      })
    },
    handleEdit(row) {
      this.dialogTitle = '编辑Offer'
      getOffer(row.id).then(res => {
        this.form = { ...res.data }
        this.dialogVisible = true
      })
    },
    handleSend(row) {
      this.$confirm('确定要发送该Offer吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        sendOffer(row.id).then(() => {
          this.$message.success('发送成功')
          this.fetchData()
        })
      }).catch(() => {})
    },
    handleAccept(row) {
      this.$confirm('确定要将该Offer标记为已接受吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        acceptOffer(row.id).then(() => {
          this.$message.success('操作成功')
          this.fetchData()
        })
      }).catch(() => {})
    },
    handleReject(row) {
      this.currentOffer = row
      this.rejectForm = {
        id: row.id,
        rejectReason: ''
      }
      this.rejectVisible = true
    },
    handleSubmitReject() {
      this.$refs.rejectFormRef.validate(valid => {
        if (valid) {
          rejectOffer(this.rejectForm.id, this.rejectForm.rejectReason).then(() => {
            this.$message.success('操作成功')
            this.rejectVisible = false
            this.fetchData()
          })
        }
      })
    },
    handleArchive(row) {
      this.$confirm('确定要归档该Offer吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        archiveOffer(row.id).then(() => {
          this.$message.success('归档成功')
          this.fetchData()
        })
      }).catch(() => {})
    },
    handleOnboarding(row) {
      this.$confirm('确定要为该候选人创建入职流程吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        createOnboarding({
          offerId: row.id,
          resumeId: row.resumeId,
          candidateName: row.candidateName,
          phone: row.phone,
          email: row.email,
          positionId: row.positionId,
          positionName: row.positionName,
          entryDate: row.entryDate
        }).then(() => {
          this.$message.success('入职流程创建成功')
          this.fetchData()
        })
      }).catch(() => {})
    },
    handlePositionChange(val) {
      const position = this.positionOptions.find(item => item.id === val)
      if (position) {
        this.form.positionName = position.positionName
      }
    },
    handleSubmit() {
      this.$refs.formRef.validate(valid => {
        if (valid) {
          const action = this.form.id ? updateOffer : createOffer
          action(this.form).then(() => {
            this.$message.success(this.form.id ? '更新成功' : '创建成功')
            this.dialogVisible = false
            this.fetchData()
          })
        }
      })
    },
    resetForm() {
      this.$refs.formRef?.resetFields()
      this.form = {
        id: null,
        interviewId: null,
        resumeId: null,
        positionId: null,
        positionName: '',
        candidateName: '',
        phone: '',
        email: '',
        offerType: 'FORMAL',
        salaryMin: 0,
        salaryMax: 0,
        probationMonths: 3,
        probationSalary: 0,
        workLocation: '',
        entryDate: '',
        validityDays: 7,
        benefits: '',
        offerContent: '',
        remark: '',
        status: 'DRAFT'
      }
    },
    getOfferTypeText(value) {
      const map = {
        'FORMAL': '正式Offer',
        'INTERNSHIP': '实习Offer',
        'SOCIAL': '社招Offer',
        'CAMPUS': '校招Offer'
      }
      return map[value] || value
    },
    getStatusText(value) {
      const map = {
        'DRAFT': '待发送',
        'SENT': '已发送',
        'PENDING_CONFIRM': '待确认',
        'ACCEPTED': '已接受',
        'REJECTED': '已拒绝',
        'ARCHIVED': '已归档'
      }
      return map[value] || value
    },
    getStatusType(value) {
      const map = {
        'DRAFT': 'info',
        'SENT': 'warning',
        'PENDING_CONFIRM': 'primary',
        'ACCEPTED': 'success',
        'REJECTED': 'danger',
        'ARCHIVED': 'info'
      }
      return map[value] || 'info'
    }
  }
}
</script>

<style lang="scss" scoped>
.pagination {
  margin-top: 20px;
  text-align: right;
}
.danger-text {
  color: #f56c6c !important;
}
</style>
