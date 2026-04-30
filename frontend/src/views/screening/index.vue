<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title">筛选评估</div>
    </div>

    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="候选人">
        <el-input v-model="searchForm.keyword" placeholder="姓名/电话" clearable style="width: 150px" />
      </el-form-item>
      <el-form-item label="筛选类型">
        <el-select v-model="searchForm.screeningType" placeholder="请选择" clearable style="width: 130px">
          <el-option label="HR初筛" value="HR_SCREENING" />
          <el-option label="技术评估" value="TECHNICAL_EVALUATION" />
          <el-option label="经理评估" value="MANAGER_EVALUATION" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width: 120px">
          <el-option label="待评估" value="PENDING" />
          <el-option label="评估中" value="IN_PROGRESS" />
          <el-option label="通过" value="PASSED" />
          <el-option label="不通过" value="REJECTED" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="screeningList" border v-loading="loading">
      <el-table-column prop="resumeName" label="候选人" width="100" />
      <el-table-column prop="screeningType" label="筛选类型" width="120">
        <template slot-scope="scope">
          <el-tag :type="getScreeningTypeColor(scope.row.screeningType)">
            {{ getScreeningTypeText(scope.row.screeningType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="screenerName" label="筛选人" width="100" />
      <el-table-column prop="totalScore" label="总分" width="80">
        <template slot-scope="scope">
          <span :class="getScoreClass(scope.row.totalScore)">
            {{ scope.row.totalScore || 0 }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="grade" label="级别" width="80">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.grade" :type="getGradeType(scope.row.grade)">
            {{ scope.row.grade }}
          </el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="hrScreeningTime" label="HR筛选时间" width="160">
        <template slot-scope="scope">
          {{ scope.row.hrScreeningTime || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="technicalEvalTime" label="技术评估时间" width="160">
        <template slot-scope="scope">
          {{ scope.row.technicalEvalTime || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="250" fixed="right">
        <template slot-scope="scope">
          <el-button type="text" size="small" @click="handleView(scope.row)">查看</el-button>
          <el-button type="text" size="small" @click="handleEvaluate(scope.row)">评估</el-button>
          <el-button type="text" size="small" v-if="scope.row.status === 'PASSED'" @click="handleScheduleInterview(scope.row)">邀约面试</el-button>
          <el-button type="text" size="small" class="danger-text" @click="handleDelete(scope.row)">删除</el-button>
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

    <el-dialog title="筛选评估详情" :visible.sync="detailVisible" width="700px">
      <el-descriptions :column="2" border v-if="currentScreening">
        <el-descriptions-item label="候选人">{{ currentScreening.resumeName }}</el-descriptions-item>
        <el-descriptions-item label="筛选类型">
          <el-tag :type="getScreeningTypeColor(currentScreening.screeningType)">
            {{ getScreeningTypeText(currentScreening.screeningType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="筛选人">{{ currentScreening.screenerName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentScreening.status)">
            {{ getStatusText(currentScreening.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="总分">
          <span :class="getScoreClass(currentScreening.totalScore)">
            {{ currentScreening.totalScore || 0 }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="级别">
          <el-tag v-if="currentScreening.grade" :type="getGradeType(currentScreening.grade)">
            {{ currentScreening.grade }}
          </el-tag>
          <span v-else>-</span>
        </el-descriptions-item>
      </el-descriptions>
      <el-divider>HR初筛结果</el-divider>
      <el-descriptions :column="2" border v-if="currentScreening.hrScreeningPassed !== null">
        <el-descriptions-item label="是否通过">
          <el-tag :type="currentScreening.hrScreeningPassed ? 'success' : 'danger'">
            {{ currentScreening.hrScreeningPassed ? '通过' : '不通过' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="筛选时间">{{ currentScreening.hrScreeningTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="评分" :span="2">
          <el-rate v-model="currentScreening.hrScreeningScore" disabled show-score text-color="#ff9900" />
        </el-descriptions-item>
        <el-descriptions-item label="评价" :span="2">{{ currentScreening.hrScreeningComments || '无' }}</el-descriptions-item>
      </el-descriptions>
      <el-divider>技术评估结果</el-divider>
      <el-descriptions :column="2" border v-if="currentScreening.technicalEvalPassed !== null">
        <el-descriptions-item label="是否通过">
          <el-tag :type="currentScreening.technicalEvalPassed ? 'success' : 'danger'">
            {{ currentScreening.technicalEvalPassed ? '通过' : '不通过' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="评估时间">{{ currentScreening.technicalEvalTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="技术栈匹配" :span="1">{{ currentScreening.techMatchScore || 0 }}分</el-descriptions-item>
        <el-descriptions-item label="项目经验" :span="1">{{ currentScreening.projectScore || 0 }}分</el-descriptions-item>
        <el-descriptions-item label="能力评价" :span="2">{{ currentScreening.technicalComments || '无' }}</el-descriptions-item>
      </el-descriptions>
      <el-divider>经理评估结果</el-divider>
      <el-descriptions :column="2" border v-if="currentScreening.managerEvalPassed !== null">
        <el-descriptions-item label="是否通过">
          <el-tag :type="currentScreening.managerEvalPassed ? 'success' : 'danger'">
            {{ currentScreening.managerEvalPassed ? '通过' : '不通过' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="评估时间">{{ currentScreening.managerEvalTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="综合能力" :span="1">{{ currentScreening.competencyScore || 0 }}分</el-descriptions-item>
        <el-descriptions-item label="文化匹配" :span="1">{{ currentScreening.cultureFitScore || 0 }}分</el-descriptions-item>
        <el-descriptions-item label="薪资谈判空间" :span="1">{{ currentScreening.salaryNegotiationSpace || '-' }}</el-descriptions-item>
        <el-descriptions-item label="薪资预期" :span="1">{{ currentScreening.salaryExpectation || '-' }}</el-descriptions-item>
        <el-descriptions-item label="经理评价" :span="2">{{ currentScreening.managerComments || '无' }}</el-descriptions-item>
      </el-descriptions>
      <span slot="footer" class="dialog-footer">
        <el-button @click="detailVisible = false">关闭</el-button>
      </span>
    </el-dialog>

    <el-dialog :title="evaluateTitle" :visible.sync="evaluateVisible" width="700px">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="HR初筛" name="hr">
          <el-form :model="hrForm" label-width="120px">
            <el-form-item label="是否通过">
              <el-radio-group v-model="hrForm.hrScreeningPassed">
                <el-radio :label="true">通过</el-radio>
                <el-radio :label="false">不通过</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="评分">
              <el-rate v-model="hrForm.hrScreeningScore" show-score text-color="#ff9900" />
            </el-form-item>
            <el-form-item label="评价">
              <el-input v-model="hrForm.hrScreeningComments" type="textarea" :rows="3" placeholder="请输入评价" />
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="技术评估" name="technical">
          <el-form :model="techForm" label-width="120px">
            <el-form-item label="是否通过">
              <el-radio-group v-model="techForm.technicalEvalPassed">
                <el-radio :label="true">通过</el-radio>
                <el-radio :label="false">不通过</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="技术栈匹配">
              <el-slider v-model="techForm.techMatchScore" :min="0" :max="100" show-input />
            </el-form-item>
            <el-form-item label="项目经验">
              <el-slider v-model="techForm.projectScore" :min="0" :max="100" show-input />
            </el-form-item>
            <el-form-item label="能力评价">
              <el-input v-model="techForm.technicalComments" type="textarea" :rows="3" placeholder="请输入能力评价" />
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="经理评估" name="manager">
          <el-form :model="managerForm" label-width="120px">
            <el-form-item label="是否通过">
              <el-radio-group v-model="managerForm.managerEvalPassed">
                <el-radio :label="true">通过</el-radio>
                <el-radio :label="false">不通过</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="综合能力">
              <el-slider v-model="managerForm.competencyScore" :min="0" :max="100" show-input />
            </el-form-item>
            <el-form-item label="文化匹配">
              <el-slider v-model="managerForm.cultureFitScore" :min="0" :max="100" show-input />
            </el-form-item>
            <el-form-item label="薪资谈判空间">
              <el-select v-model="managerForm.salaryNegotiationSpace" placeholder="请选择" style="width: 100%">
                <el-option label="大" value="LARGE" />
                <el-option label="中" value="MEDIUM" />
                <el-option label="小" value="SMALL" />
              </el-select>
            </el-form-item>
            <el-form-item label="薪资预期">
              <el-input v-model="managerForm.salaryExpectation" placeholder="请输入薪资预期" />
            </el-form-item>
            <el-form-item label="经理评价">
              <el-input v-model="managerForm.managerComments" type="textarea" :rows="3" placeholder="请输入经理评价" />
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
      <span slot="footer" class="dialog-footer">
        <el-button @click="evaluateVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitEvaluate">提交</el-button>
      </span>
    </el-dialog>

    <el-dialog title="邀约面试" :visible.sync="interviewVisible" width="600px">
      <el-form :model="interviewForm" :rules="interviewRules" ref="interviewFormRef" label-width="100px">
        <el-form-item label="面试轮次" prop="interviewRound">
          <el-radio-group v-model="interviewForm.interviewRound">
            <el-radio :label="1">一面</el-radio>
            <el-radio :label="2">二面</el-radio>
            <el-radio :label="3">三面</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="面试类型" prop="interviewType">
          <el-select v-model="interviewForm.interviewType" placeholder="请选择" style="width: 100%">
            <el-option label="技术面试" value="TECHNICAL" />
            <el-option label="HR面试" value="HR" />
            <el-option label="经理面试" value="MANAGER" />
            <el-option label="终面" value="FINAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="面试官" prop="interviewerId">
          <el-select v-model="interviewForm.interviewerId" placeholder="请选择" style="width: 100%">
            <el-option
              v-for="item in interviewerOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="面试时间" prop="interviewTime">
          <el-date-picker
            v-model="interviewForm.interviewTime"
            type="datetime"
            placeholder="请选择面试时间"
            style="width: 100%"
            value-format="yyyy-MM-dd HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="面试地点" prop="interviewLocation">
          <el-input v-model="interviewForm.interviewLocation" placeholder="请输入面试地点" />
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="interviewVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitInterview">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import {
  getScreeningPage, getScreening, deleteScreening,
  updateHrEvaluation, updateTechnicalEvaluation, updateManagerEvaluation,
  scheduleScreeningInterview, passScreening, rejectScreening,
  getInterviewerList
} from '@/api'

export default {
  name: 'Screening',
  data() {
    return {
      loading: false,
      screeningList: [],
      interviewerOptions: [],
      total: 0,
      searchForm: {
        current: 1,
        size: 10,
        keyword: '',
        screeningType: '',
        status: ''
      },
      detailVisible: false,
      evaluateVisible: false,
      interviewVisible: false,
      evaluateTitle: '筛选评估',
      activeTab: 'hr',
      currentScreening: null,
      hrForm: {
        hrScreeningPassed: null,
        hrScreeningScore: 0,
        hrScreeningComments: ''
      },
      techForm: {
        technicalEvalPassed: null,
        techMatchScore: 50,
        projectScore: 50,
        technicalComments: ''
      },
      managerForm: {
        managerEvalPassed: null,
        competencyScore: 50,
        cultureFitScore: 50,
        salaryNegotiationSpace: '',
        salaryExpectation: '',
        managerComments: ''
      },
      interviewForm: {
        screeningId: null,
        interviewRound: 1,
        interviewType: 'TECHNICAL',
        interviewerId: null,
        interviewTime: '',
        interviewLocation: ''
      },
      interviewRules: {
        interviewRound: [
          { required: true, message: '请选择面试轮次', trigger: 'change' }
        ],
        interviewType: [
          { required: true, message: '请选择面试类型', trigger: 'change' }
        ],
        interviewerId: [
          { required: true, message: '请选择面试官', trigger: 'change' }
        ],
        interviewTime: [
          { required: true, message: '请选择面试时间', trigger: 'change' }
        ]
      }
    }
  },
  created() {
    this.fetchData()
    this.fetchInterviewers()
  },
  methods: {
    fetchInterviewers() {
      getInterviewerList().then(res => {
        this.interviewerOptions = res.data || []
      })
    },
    fetchData() {
      this.loading = true
      getScreeningPage(this.searchForm).then(res => {
        this.screeningList = res.data?.records || []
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
        screeningType: '',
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
      getScreening(row.id).then(res => {
        this.currentScreening = res.data
        this.detailVisible = true
      })
    },
    handleEvaluate(row) {
      this.currentScreening = row
      this.evaluateTitle = '评估 - ' + row.resumeName
      this.resetEvalForms()
      getScreening(row.id).then(res => {
        const data = res.data
        if (data.hrScreeningPassed !== null) {
          this.hrForm = {
            hrScreeningPassed: data.hrScreeningPassed,
            hrScreeningScore: data.hrScreeningScore || 0,
            hrScreeningComments: data.hrScreeningComments || ''
          }
        }
        if (data.technicalEvalPassed !== null) {
          this.techForm = {
            technicalEvalPassed: data.technicalEvalPassed,
            techMatchScore: data.techMatchScore || 50,
            projectScore: data.projectScore || 50,
            technicalComments: data.technicalComments || ''
          }
        }
        if (data.managerEvalPassed !== null) {
          this.managerForm = {
            managerEvalPassed: data.managerEvalPassed,
            competencyScore: data.competencyScore || 50,
            cultureFitScore: data.cultureFitScore || 50,
            salaryNegotiationSpace: data.salaryNegotiationSpace || '',
            salaryExpectation: data.salaryExpectation || '',
            managerComments: data.managerComments || ''
          }
        }
        this.evaluateVisible = true
      })
    },
    handleScheduleInterview(row) {
      this.currentScreening = row
      this.interviewForm.screeningId = row.id
      this.interviewForm.interviewRound = 1
      this.interviewForm.interviewType = 'TECHNICAL'
      this.interviewForm.interviewerId = null
      this.interviewForm.interviewTime = ''
      this.interviewForm.interviewLocation = ''
      this.interviewVisible = true
    },
    handleSubmitEvaluate() {
      let promise = null
      if (this.activeTab === 'hr') {
        promise = updateHrEvaluation(this.currentScreening.id, this.hrForm)
      } else if (this.activeTab === 'technical') {
        promise = updateTechnicalEvaluation(this.currentScreening.id, this.techForm)
      } else if (this.activeTab === 'manager') {
        promise = updateManagerEvaluation(this.currentScreening.id, this.managerForm)
      }
      if (promise) {
        promise.then(() => {
          this.$message.success('提交成功')
          this.evaluateVisible = false
          this.fetchData()
        })
      }
    },
    handleSubmitInterview() {
      this.$refs.interviewFormRef.validate(valid => {
        if (valid) {
          scheduleScreeningInterview(this.interviewForm.screeningId, this.interviewForm).then(() => {
            this.$message.success('邀约面试成功')
            this.interviewVisible = false
            this.fetchData()
          })
        }
      })
    },
    handleDelete(row) {
      this.$confirm('确定要删除该筛选评估吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteScreening(row.id).then(() => {
          this.$message.success('删除成功')
          this.fetchData()
        })
      }).catch(() => {})
    },
    resetEvalForms() {
      this.hrForm = {
        hrScreeningPassed: null,
        hrScreeningScore: 0,
        hrScreeningComments: ''
      }
      this.techForm = {
        technicalEvalPassed: null,
        techMatchScore: 50,
        projectScore: 50,
        technicalComments: ''
      }
      this.managerForm = {
        managerEvalPassed: null,
        competencyScore: 50,
        cultureFitScore: 50,
        salaryNegotiationSpace: '',
        salaryExpectation: '',
        managerComments: ''
      }
    },
    getScreeningTypeText(value) {
      const map = {
        'HR_SCREENING': 'HR初筛',
        'TECHNICAL_EVALUATION': '技术评估',
        'MANAGER_EVALUATION': '经理评估'
      }
      return map[value] || value
    },
    getScreeningTypeColor(value) {
      const map = {
        'HR_SCREENING': 'primary',
        'TECHNICAL_EVALUATION': 'success',
        'MANAGER_EVALUATION': 'warning'
      }
      return map[value] || 'info'
    },
    getStatusText(value) {
      const map = {
        'PENDING': '待评估',
        'IN_PROGRESS': '评估中',
        'PASSED': '通过',
        'REJECTED': '不通过'
      }
      return map[value] || value
    },
    getStatusType(value) {
      const map = {
        'PENDING': 'info',
        'IN_PROGRESS': 'warning',
        'PASSED': 'success',
        'REJECTED': 'danger'
      }
      return map[value] || 'info'
    },
    getGradeType(value) {
      const map = {
        'S': 'danger',
        'A': 'warning',
        'B': 'primary',
        'C': 'info'
      }
      return map[value] || 'info'
    },
    getScoreClass(score) {
      if (!score) return ''
      if (score >= 80) return 'high-score'
      if (score >= 60) return 'medium-score'
      return 'low-score'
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
.high-score {
  color: #67c23a;
  font-weight: bold;
}
.medium-score {
  color: #e6a23c;
  font-weight: bold;
}
.low-score {
  color: #f56c6c;
  font-weight: bold;
}
</style>
