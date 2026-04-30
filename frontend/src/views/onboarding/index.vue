<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title">入职办理</div>
    </div>

    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="候选人">
        <el-input v-model="searchForm.keyword" placeholder="姓名/电话" clearable style="width: 150px" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width: 140px">
          <el-option label="待入职" value="PENDING" />
          <el-option label="资料收集中" value="COLLECTING" />
          <el-option label="背调中" value="BACKGROUND_CHECKING" />
          <el-option label="账号开通中" value="ACCOUNT_CREATING" />
          <el-option label="已完成" value="COMPLETED" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="onboardingList" border v-loading="loading">
      <el-table-column prop="candidateName" label="候选人" width="100" />
      <el-table-column prop="phone" label="电话" width="120" />
      <el-table-column prop="email" label="邮箱" width="150" show-overflow-tooltip />
      <el-table-column prop="positionName" label="应聘职位" width="120" />
      <el-table-column prop="entryDate" label="入职日期" width="120" />
      <el-table-column prop="materialsCollected" label="材料收集" width="100">
        <template slot-scope="scope">
          <el-progress
            :percentage="getMaterialProgress(scope.row)"
            :status="getMaterialStatus(scope.row)"
            :stroke-width="10"
          />
        </template>
      </el-table-column>
      <el-table-column prop="backgroundCheckStatus" label="背调状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="getCheckStatusType(scope.row.backgroundCheckStatus)">
            {{ getCheckStatusText(scope.row.backgroundCheckStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="systemAccountStatus" label="账号状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="getAccountStatusType(scope.row.systemAccountStatus)">
            {{ getAccountStatusText(scope.row.systemAccountStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="250" fixed="right">
        <template slot-scope="scope">
          <el-button type="text" size="small" @click="handleView(scope.row)">查看</el-button>
          <el-button type="text" size="small" @click="handleMaterials(scope.row)">材料</el-button>
          <el-button type="text" size="small" v-if="scope.row.status !== 'COMPLETED'" @click="handleBackgroundCheck(scope.row)">背调</el-button>
          <el-button type="text" size="small" v-if="scope.row.status !== 'COMPLETED'" @click="handleCreateAccount(scope.row)">账号</el-button>
          <el-button type="text" size="small" v-if="canComplete(scope.row)" @click="handleComplete(scope.row)">完成</el-button>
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

    <el-dialog title="入职详情" :visible.sync="detailVisible" width="700px">
      <el-descriptions :column="2" border v-if="currentOnboarding">
        <el-descriptions-item label="候选人">{{ currentOnboarding.candidateName }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ currentOnboarding.phone }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ currentOnboarding.email }}</el-descriptions-item>
        <el-descriptions-item label="应聘职位">{{ currentOnboarding.positionName }}</el-descriptions-item>
        <el-descriptions-item label="入职日期">{{ currentOnboarding.entryDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentOnboarding.status)">
            {{ getStatusText(currentOnboarding.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="背调状态">
          <el-tag :type="getCheckStatusType(currentOnboarding.backgroundCheckStatus)">
            {{ getCheckStatusText(currentOnboarding.backgroundCheckStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="账号状态">
          <el-tag :type="getAccountStatusType(currentOnboarding.systemAccountStatus)">
            {{ getAccountStatusText(currentOnboarding.systemAccountStatus) }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <el-divider>其他信息</el-divider>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="入职地点">{{ currentOnboarding.onboardingLocation || '无' }}</el-descriptions-item>
        <el-descriptions-item label="背调报告">{{ currentOnboarding.backgroundCheckReport || '无' }}</el-descriptions-item>
        <el-descriptions-item label="系统账号">{{ currentOnboarding.systemUsername || '无' }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ currentOnboarding.remark || '无' }}</el-descriptions-item>
      </el-descriptions>
      <span slot="footer" class="dialog-footer">
        <el-button @click="detailVisible = false">关闭</el-button>
      </span>
    </el-dialog>

    <el-dialog title="入职材料管理" :visible.sync="materialsVisible" width="600px">
      <div class="materials-header">
        <span>候选人：{{ currentOnboarding?.candidateName }}</span>
        <el-button type="primary" size="small" @click="handleRefreshMaterials">
          <i class="el-icon-refresh"></i> 刷新
        </el-button>
      </div>
      <el-table :data="materialList" border v-loading="materialsLoading">
        <el-table-column prop="materialName" label="材料名称" min-width="150" />
        <el-table-column prop="materialType" label="材料类型" width="120">
          <template slot-scope="scope">
            {{ getMaterialTypeText(scope.row.materialType) }}
          </template>
        </el-table-column>
        <el-table-column prop="isRequired" label="是否必需" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.isRequired ? 'danger' : 'info'">
              {{ scope.row.isRequired ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="收集状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.collected ? 'success' : 'warning'">
              {{ scope.row.collected ? '已收集' : '待收集' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="collectedTime" label="收集时间" width="160">
          <template slot-scope="scope">
            {{ scope.row.collectedTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template slot-scope="scope">
            <el-button
              type="text"
              size="small"
              v-if="!scope.row.collected"
              @click="handleCollectMaterial(scope.row)"
            >
              确认收集
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <span slot="footer" class="dialog-footer">
        <el-button @click="materialsVisible = false">关闭</el-button>
      </span>
    </el-dialog>

    <el-dialog title="背景调查" :visible.sync="bgCheckVisible" width="500px">
      <el-form :model="bgCheckForm" :rules="bgCheckRules" ref="bgCheckFormRef" label-width="100px">
        <el-form-item label="候选人">
          <el-input :value="currentOnboarding?.candidateName" disabled />
        </el-form-item>
        <el-form-item label="背调状态" prop="backgroundCheckStatus">
          <el-radio-group v-model="bgCheckForm.backgroundCheckStatus">
            <el-radio label="IN_PROGRESS">进行中</el-radio>
            <el-radio label="PASSED">通过</el-radio>
            <el-radio label="FAILED">不通过</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="背调报告" prop="backgroundCheckReport">
          <el-input v-model="bgCheckForm.backgroundCheckReport" type="textarea" :rows="4" placeholder="请输入背调报告" />
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="bgCheckVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitBgCheck">提交</el-button>
      </span>
    </el-dialog>

    <el-dialog title="开通系统账号" :visible.sync="accountVisible" width="500px">
      <el-form :model="accountForm" :rules="accountRules" ref="accountFormRef" label-width="100px">
        <el-form-item label="候选人">
          <el-input :value="currentOnboarding?.candidateName" disabled />
        </el-form-item>
        <el-form-item label="账号状态" prop="systemAccountStatus">
          <el-radio-group v-model="accountForm.systemAccountStatus">
            <el-radio label="IN_PROGRESS">申请中</el-radio>
            <el-radio label="COMPLETED">已开通</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="用户名" prop="systemUsername">
          <el-input v-model="accountForm.systemUsername" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="systemPassword">
          <el-input v-model="accountForm.systemPassword" placeholder="请输入密码" show-password />
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="accountVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitAccount">提交</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import {
  getOnboardingPage, getOnboarding, updateOnboarding,
  completeBackgroundCheck, createSystemAccount, completeOnboarding,
  getOnboardingMaterialList, collectOnboardingMaterial
} from '@/api'

export default {
  name: 'Onboarding',
  data() {
    return {
      loading: false,
      onboardingList: [],
      materialList: [],
      materialsLoading: false,
      total: 0,
      searchForm: {
        current: 1,
        size: 10,
        keyword: '',
        status: ''
      },
      detailVisible: false,
      materialsVisible: false,
      bgCheckVisible: false,
      accountVisible: false,
      currentOnboarding: null,
      bgCheckForm: {
        onboardingId: null,
        backgroundCheckStatus: 'IN_PROGRESS',
        backgroundCheckReport: ''
      },
      accountForm: {
        onboardingId: null,
        systemAccountStatus: 'IN_PROGRESS',
        systemUsername: '',
        systemPassword: ''
      },
      bgCheckRules: {
        backgroundCheckStatus: [
          { required: true, message: '请选择背调状态', trigger: 'change' }
        ]
      },
      accountRules: {
        systemAccountStatus: [
          { required: true, message: '请选择账号状态', trigger: 'change' }
        ],
        systemUsername: [
          { required: true, message: '请输入用户名', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.fetchData()
  },
  methods: {
    fetchData() {
      this.loading = true
      getOnboardingPage(this.searchForm).then(res => {
        this.onboardingList = res.data?.records || []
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
    handleView(row) {
      getOnboarding(row.id).then(res => {
        this.currentOnboarding = res.data
        this.detailVisible = true
      })
    },
    handleMaterials(row) {
      this.currentOnboarding = row
      this.fetchMaterials(row.id)
      this.materialsVisible = true
    },
    handleRefreshMaterials() {
      if (this.currentOnboarding) {
        this.fetchMaterials(this.currentOnboarding.id)
      }
    },
    fetchMaterials(onboardingId) {
      this.materialsLoading = true
      getOnboardingMaterialList(onboardingId).then(res => {
        this.materialList = res.data || []
        this.materialsLoading = false
      }).catch(() => {
        this.materialsLoading = false
      })
    },
    handleCollectMaterial(row) {
      this.$confirm('确认该材料已收集？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        collectOnboardingMaterial(row.id).then(() => {
          this.$message.success('确认收集成功')
          this.fetchMaterials(this.currentOnboarding.id)
          this.fetchData()
        })
      }).catch(() => {})
    },
    handleBackgroundCheck(row) {
      this.currentOnboarding = row
      getOnboarding(row.id).then(res => {
        this.bgCheckForm = {
          onboardingId: row.id,
          backgroundCheckStatus: res.data.backgroundCheckStatus || 'IN_PROGRESS',
          backgroundCheckReport: res.data.backgroundCheckReport || ''
        }
        this.bgCheckVisible = true
      })
    },
    handleCreateAccount(row) {
      this.currentOnboarding = row
      getOnboarding(row.id).then(res => {
        this.accountForm = {
          onboardingId: row.id,
          systemAccountStatus: res.data.systemAccountStatus || 'IN_PROGRESS',
          systemUsername: res.data.systemUsername || '',
          systemPassword: ''
        }
        this.accountVisible = true
      })
    },
    handleSubmitBgCheck() {
      this.$refs.bgCheckFormRef.validate(valid => {
        if (valid) {
          if (this.bgCheckForm.backgroundCheckStatus === 'PASSED' || this.bgCheckForm.backgroundCheckStatus === 'FAILED') {
            completeBackgroundCheck(this.bgCheckForm.onboardingId, this.bgCheckForm.backgroundCheckReport).then(() => {
              this.$message.success('背调记录提交成功')
              this.bgCheckVisible = false
              this.fetchData()
            })
          } else {
            updateOnboarding({
              id: this.bgCheckForm.onboardingId,
              backgroundCheckStatus: this.bgCheckForm.backgroundCheckStatus
            }).then(() => {
              this.$message.success('背调状态更新成功')
              this.bgCheckVisible = false
              this.fetchData()
            })
          }
        }
      })
    },
    handleSubmitAccount() {
      this.$refs.accountFormRef.validate(valid => {
        if (valid) {
          if (this.accountForm.systemAccountStatus === 'COMPLETED') {
            createSystemAccount(
              this.accountForm.onboardingId,
              this.accountForm.systemUsername,
              this.accountForm.systemPassword
            ).then(() => {
              this.$message.success('账号开通成功')
              this.accountVisible = false
              this.fetchData()
            })
          } else {
            updateOnboarding({
              id: this.accountForm.onboardingId,
              systemAccountStatus: this.accountForm.systemAccountStatus
            }).then(() => {
              this.$message.success('账号状态更新成功')
              this.accountVisible = false
              this.fetchData()
            })
          }
        }
      })
    },
    handleComplete(row) {
      this.$confirm('确定要完成该入职流程吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        completeOnboarding(row.id).then(() => {
          this.$message.success('入职流程已完成')
          this.fetchData()
        })
      }).catch(() => {})
    },
    canComplete(row) {
      if (row.status === 'COMPLETED') return false
      if (row.backgroundCheckStatus === 'IN_PROGRESS') return false
      if (row.systemAccountStatus === 'IN_PROGRESS') return false
      return true
    },
    getMaterialProgress(row) {
      if (!row.totalMaterials || row.totalMaterials === 0) return 0
      return Math.round((row.collectedMaterials || 0) / row.totalMaterials * 100)
    },
    getMaterialStatus(row) {
      const progress = this.getMaterialProgress(row)
      if (progress === 100) return 'success'
      if (progress > 0) return undefined
      return 'exception'
    },
    getMaterialTypeText(value) {
      const map = {
        'ID_CARD': '身份证',
        'DEGREE': '学历证书',
        'RESUME': '简历',
        'PHOTO': '照片',
        'OTHER': '其他'
      }
      return map[value] || value
    },
    getCheckStatusText(value) {
      const map = {
        'PENDING': '待开始',
        'IN_PROGRESS': '进行中',
        'PASSED': '通过',
        'FAILED': '不通过'
      }
      return map[value] || value
    },
    getCheckStatusType(value) {
      const map = {
        'PENDING': 'info',
        'IN_PROGRESS': 'warning',
        'PASSED': 'success',
        'FAILED': 'danger'
      }
      return map[value] || 'info'
    },
    getAccountStatusText(value) {
      const map = {
        'PENDING': '待申请',
        'IN_PROGRESS': '申请中',
        'COMPLETED': '已开通'
      }
      return map[value] || value
    },
    getAccountStatusType(value) {
      const map = {
        'PENDING': 'info',
        'IN_PROGRESS': 'warning',
        'COMPLETED': 'success'
      }
      return map[value] || 'info'
    },
    getStatusText(value) {
      const map = {
        'PENDING': '待入职',
        'COLLECTING': '资料收集中',
        'BACKGROUND_CHECKING': '背调中',
        'ACCOUNT_CREATING': '账号开通中',
        'COMPLETED': '已完成'
      }
      return map[value] || value
    },
    getStatusType(value) {
      const map = {
        'PENDING': 'info',
        'COLLECTING': 'warning',
        'BACKGROUND_CHECKING': 'warning',
        'ACCOUNT_CREATING': 'warning',
        'COMPLETED': 'success'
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
.materials-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}
</style>
