<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title">面试管理</div>
    </div>

    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="候选人">
        <el-input v-model="searchForm.keyword" placeholder="姓名/电话" clearable style="width: 150px" />
      </el-form-item>
      <el-form-item label="面试类型">
        <el-select v-model="searchForm.interviewType" placeholder="请选择" clearable style="width: 120px">
          <el-option label="技术面试" value="TECHNICAL" />
          <el-option label="HR面试" value="HR" />
          <el-option label="经理面试" value="MANAGER" />
          <el-option label="终面" value="FINAL" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="searchForm.status" placeholder="请选择" clearable style="width: 120px">
          <el-option label="待面试" value="PENDING" />
          <el-option label="面试中" value="IN_PROGRESS" />
          <el-option label="已完成" value="COMPLETED" />
          <el-option label="已通过" value="PASSED" />
          <el-option label="未通过" value="FAILED" />
          <el-option label="已取消" value="CANCELLED" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="interviewList" border v-loading="loading">
      <el-table-column prop="candidateName" label="候选人" width="100" />
      <el-table-column prop="positionName" label="应聘职位" width="120" />
      <el-table-column prop="interviewRound" label="轮次" width="80">
        <template slot-scope="scope">
          {{ scope.row.interviewRound }}{{ getRoundText(scope.row.interviewRound) }}
        </template>
      </el-table-column>
      <el-table-column prop="interviewType" label="类型" width="100">
        <template slot-scope="scope">
          <el-tag :type="getInterviewTypeColor(scope.row.interviewType)">
            {{ getInterviewTypeText(scope.row.interviewType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="interviewerName" label="面试官" width="100" />
      <el-table-column prop="interviewTime" label="面试时间" width="160" />
      <el-table-column prop="interviewLocation" label="面试地点" width="120" />
      <el-table-column prop="score" label="评分" width="80">
        <template slot-scope="scope">
          <span :class="getScoreClass(scope.row.score)">
            {{ scope.row.score || '-' }}
          </span>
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
          <el-button type="text" size="small" v-if="scope.row.status === 'PENDING'" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button type="text" size="small" v-if="scope.row.status === 'PENDING' || scope.row.status === 'IN_PROGRESS'" @click="handleEvaluate(scope.row)">评价</el-button>
          <el-button type="text" size="small" v-if="scope.row.status === 'COMPLETED'" @click="handlePass(scope.row)">通过</el-button>
          <el-button type="text" size="small" v-if="scope.row.status === 'COMPLETED'" class="danger-text" @click="handleFail(scope.row)">不通过</el-button>
          <el-button type="text" size="small" v-if="scope.row.status === 'PASSED'" @click="handleNextRound(scope.row)">下一轮</el-button>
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

    <el-dialog title="面试详情" :visible.sync="detailVisible" width="700px">
      <el-descriptions :column="2" border v-if="currentInterview">
        <el-descriptions-item label="候选人">{{ currentInterview.candidateName }}</el-descriptions-item>
        <el-descriptions-item label="应聘职位">{{ currentInterview.positionName }}</el-descriptions-item>
        <el-descriptions-item label="面试轮次">
          {{ currentInterview.interviewRound }}{{ getRoundText(currentInterview.interviewRound) }}
        </el-descriptions-item>
        <el-descriptions-item label="面试类型">
          <el-tag :type="getInterviewTypeColor(currentInterview.interviewType)">
            {{ getInterviewTypeText(currentInterview.interviewType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="面试官">{{ currentInterview.interviewerName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentInterview.status)">
            {{ getStatusText(currentInterview.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="面试时间">{{ currentInterview.interviewTime }}</el-descriptions-item>
        <el-descriptions-item label="面试地点">{{ currentInterview.interviewLocation }}</el-descriptions-item>
        <el-descriptions-item label="评分">
          <span :class="getScoreClass(currentInterview.score)">
            {{ currentInterview.score || '-' }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="评价时间">{{ currentInterview.evaluationTime || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-divider>面试评价</el-divider>
      <el-descriptions :column="1" border v-if="currentInterview.evaluation">
        <el-descriptions-item label="技术能力">
          <el-rate v-model="currentInterview.technicalScore" disabled show-score text-color="#ff9900" />
        </el-descriptions-item>
        <el-descriptions-item label="沟通能力">
          <el-rate v-model="currentInterview.communicationScore" disabled show-score text-color="#ff9900" />
        </el-descriptions-item>
        <el-descriptions-item label="逻辑思维">
          <el-rate v-model="currentInterview.logicScore" disabled show-score text-color="#ff9900" />
        </el-descriptions-item>
        <el-descriptions-item label="综合素质">
          <el-rate v-model="currentInterview.comprehensiveScore" disabled show-score text-color="#ff9900" />
        </el-descriptions-item>
        <el-descriptions-item label="面试评价">{{ currentInterview.evaluation || '无' }}</el-descriptions-item>
        <el-descriptions-item label="优缺点">{{ currentInterview.strengthsWeaknesses || '无' }}</el-descriptions-item>
        <el-descriptions-item label="推荐建议">{{ currentInterview.recommendation || '无' }}</el-descriptions-item>
      </el-descriptions>
      <span slot="footer" class="dialog-footer">
        <el-button @click="detailVisible = false">关闭</el-button>
      </span>
    </el-dialog>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="候选人">
          <el-input :value="form.candidateName" disabled />
        </el-form-item>
        <el-form-item label="面试轮次" prop="interviewRound">
          <el-radio-group v-model="form.interviewRound">
            <el-radio :label="1">一面</el-radio>
            <el-radio :label="2">二面</el-radio>
            <el-radio :label="3">三面</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="面试类型" prop="interviewType">
          <el-select v-model="form.interviewType" placeholder="请选择" style="width: 100%">
            <el-option label="技术面试" value="TECHNICAL" />
            <el-option label="HR面试" value="HR" />
            <el-option label="经理面试" value="MANAGER" />
            <el-option label="终面" value="FINAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="面试官" prop="interviewerId">
          <el-select v-model="form.interviewerId" placeholder="请选择" style="width: 100%">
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
            v-model="form.interviewTime"
            type="datetime"
            placeholder="请选择面试时间"
            style="width: 100%"
            value-format="yyyy-MM-dd HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="面试地点" prop="interviewLocation">
          <el-input v-model="form.interviewLocation" placeholder="请输入面试地点" />
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </span>
    </el-dialog>

    <el-dialog title="面试评价" :visible.sync="evaluateVisible" width="600px">
      <el-form :model="evaluateForm" :rules="evaluateRules" ref="evaluateFormRef" label-width="120px">
        <el-form-item label="技术能力">
          <el-rate v-model="evaluateForm.technicalScore" show-score text-color="#ff9900" />
        </el-form-item>
        <el-form-item label="沟通能力">
          <el-rate v-model="evaluateForm.communicationScore" show-score text-color="#ff9900" />
        </el-form-item>
        <el-form-item label="逻辑思维">
          <el-rate v-model="evaluateForm.logicScore" show-score text-color="#ff9900" />
        </el-form-item>
        <el-form-item label="综合素质">
          <el-rate v-model="evaluateForm.comprehensiveScore" show-score text-color="#ff9900" />
        </el-form-item>
        <el-form-item label="面试评价">
          <el-input v-model="evaluateForm.evaluation" type="textarea" :rows="3" placeholder="请输入面试评价" />
        </el-form-item>
        <el-form-item label="优缺点">
          <el-input v-model="evaluateForm.strengthsWeaknesses" type="textarea" :rows="2" placeholder="请输入优缺点分析" />
        </el-form-item>
        <el-form-item label="推荐建议" prop="recommendation">
          <el-radio-group v-model="evaluateForm.recommendation">
            <el-radio label="强烈推荐">强烈推荐</el-radio>
            <el-radio label="推荐">推荐</el-radio>
            <el-radio label="待定">待定</el-radio>
            <el-radio label="不推荐">不推荐</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="evaluateVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitEvaluation">提交</el-button>
      </span>
    </el-dialog>

    <el-dialog title="安排下一轮面试" :visible.sync="nextRoundVisible" width="600px">
      <el-form :model="nextRoundForm" :rules="nextRoundRules" ref="nextRoundFormRef" label-width="100px">
        <el-form-item label="候选人">
          <el-input :value="currentInterview?.candidateName" disabled />
        </el-form-item>
        <el-form-item label="当前轮次">
          <el-input :value="currentInterview?.interviewRound + '轮'" disabled />
        </el-form-item>
        <el-form-item label="下一轮次" prop="interviewRound">
          <el-radio-group v-model="nextRoundForm.interviewRound">
            <el-radio :label="currentInterview?.interviewRound + 1">
              {{ currentInterview?.interviewRound + 1 }}{{ getRoundText(currentInterview?.interviewRound + 1) }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="面试类型" prop="interviewType">
          <el-select v-model="nextRoundForm.interviewType" placeholder="请选择" style="width: 100%">
            <el-option label="技术面试" value="TECHNICAL" />
            <el-option label="HR面试" value="HR" />
            <el-option label="经理面试" value="MANAGER" />
            <el-option label="终面" value="FINAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="面试官" prop="interviewerId">
          <el-select v-model="nextRoundForm.interviewerId" placeholder="请选择" style="width: 100%">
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
            v-model="nextRoundForm.interviewTime"
            type="datetime"
            placeholder="请选择面试时间"
            style="width: 100%"
            value-format="yyyy-MM-dd HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="面试地点" prop="interviewLocation">
          <el-input v-model="nextRoundForm.interviewLocation" placeholder="请输入面试地点" />
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="nextRoundVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitNextRound">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import {
  getInterviewPage, getInterview, createInterview, updateInterview,
  submitInterviewEvaluation, passInterview, failInterview,
  scheduleNextInterviewRound, getInterviewerList
} from '@/api'

export default {
  name: 'Interview',
  data() {
    return {
      loading: false,
      interviewList: [],
      interviewerOptions: [],
      total: 0,
      searchForm: {
        current: 1,
        size: 10,
        keyword: '',
        interviewType: '',
        status: ''
      },
      detailVisible: false,
      dialogVisible: false,
      evaluateVisible: false,
      nextRoundVisible: false,
      dialogTitle: '编辑面试',
      currentInterview: null,
      form: {
        id: null,
        screeningId: null,
        candidateName: '',
        positionName: '',
        interviewRound: 1,
        interviewType: 'TECHNICAL',
        interviewerId: null,
        interviewerName: '',
        interviewTime: '',
        interviewLocation: '',
        status: 'PENDING'
      },
      evaluateForm: {
        interviewId: null,
        technicalScore: 0,
        communicationScore: 0,
        logicScore: 0,
        comprehensiveScore: 0,
        evaluation: '',
        strengthsWeaknesses: '',
        recommendation: ''
      },
      nextRoundForm: {
        interviewId: null,
        interviewRound: 2,
        interviewType: 'MANAGER',
        interviewerId: null,
        interviewerName: '',
        interviewTime: '',
        interviewLocation: ''
      },
      rules: {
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
        ],
        interviewLocation: [
          { required: true, message: '请输入面试地点', trigger: 'blur' }
        ]
      },
      evaluateRules: {
        recommendation: [
          { required: true, message: '请选择推荐建议', trigger: 'change' }
        ]
      },
      nextRoundRules: {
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
      getInterviewPage(this.searchForm).then(res => {
        this.interviewList = res.data?.records || []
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
        interviewType: '',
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
      getInterview(row.id).then(res => {
        this.currentInterview = res.data
        this.detailVisible = true
      })
    },
    handleEdit(row) {
      this.dialogTitle = '编辑面试'
      getInterview(row.id).then(res => {
        this.form = { ...res.data }
        this.dialogVisible = true
      })
    },
    handleEvaluate(row) {
      this.currentInterview = row
      this.evaluateForm = {
        interviewId: row.id,
        technicalScore: 0,
        communicationScore: 0,
        logicScore: 0,
        comprehensiveScore: 0,
        evaluation: '',
        strengthsWeaknesses: '',
        recommendation: ''
      }
      this.evaluateVisible = true
    },
    handlePass(row) {
      this.$confirm('确定要将该面试标记为通过吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        passInterview(row.id).then(() => {
          this.$message.success('操作成功')
          this.fetchData()
        })
      }).catch(() => {})
    },
    handleFail(row) {
      this.$confirm('确定要将该面试标记为不通过吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        failInterview(row.id).then(() => {
          this.$message.success('操作成功')
          this.fetchData()
        })
      }).catch(() => {})
    },
    handleNextRound(row) {
      this.currentInterview = row
      this.nextRoundForm = {
        interviewId: row.id,
        interviewRound: row.interviewRound + 1,
        interviewType: 'MANAGER',
        interviewerId: null,
        interviewerName: '',
        interviewTime: '',
        interviewLocation: ''
      }
      this.nextRoundVisible = true
    },
    handleSubmit() {
      this.$refs.formRef.validate(valid => {
        if (valid) {
          const interviewer = this.interviewerOptions.find(item => item.id === this.form.interviewerId)
          if (interviewer) {
            this.form.interviewerName = interviewer.name
          }
          updateInterview(this.form).then(() => {
            this.$message.success('更新成功')
            this.dialogVisible = false
            this.fetchData()
          })
        }
      })
    },
    handleSubmitEvaluation() {
      this.$refs.evaluateFormRef.validate(valid => {
        if (valid) {
          submitInterviewEvaluation(this.evaluateForm).then(() => {
            this.$message.success('评价提交成功')
            this.evaluateVisible = false
            this.fetchData()
          })
        }
      })
    },
    handleSubmitNextRound() {
      this.$refs.nextRoundFormRef.validate(valid => {
        if (valid) {
          const interviewer = this.interviewerOptions.find(item => item.id === this.nextRoundForm.interviewerId)
          if (interviewer) {
            this.nextRoundForm.interviewerName = interviewer.name
          }
          scheduleNextInterviewRound(this.currentInterview.id, this.nextRoundForm).then(() => {
            this.$message.success('安排下一轮面试成功')
            this.nextRoundVisible = false
            this.fetchData()
          })
        }
      })
    },
    getRoundText(round) {
      const map = { 1: '面', 2: '面', 3: '面' }
      return map[round] || '面'
    },
    getInterviewTypeText(value) {
      const map = {
        'TECHNICAL': '技术面试',
        'HR': 'HR面试',
        'MANAGER': '经理面试',
        'FINAL': '终面'
      }
      return map[value] || value
    },
    getInterviewTypeColor(value) {
      const map = {
        'TECHNICAL': 'primary',
        'HR': 'success',
        'MANAGER': 'warning',
        'FINAL': 'danger'
      }
      return map[value] || 'info'
    },
    getStatusText(value) {
      const map = {
        'PENDING': '待面试',
        'IN_PROGRESS': '面试中',
        'COMPLETED': '已完成',
        'PASSED': '已通过',
        'FAILED': '未通过',
        'CANCELLED': '已取消'
      }
      return map[value] || value
    },
    getStatusType(value) {
      const map = {
        'PENDING': 'info',
        'IN_PROGRESS': 'warning',
        'COMPLETED': 'primary',
        'PASSED': 'success',
        'FAILED': 'danger',
        'CANCELLED': 'info'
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
