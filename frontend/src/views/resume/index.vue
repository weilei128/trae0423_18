<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title">简历库</div>
      <el-button type="primary" @click="handleAdd">
        <i class="el-icon-plus"></i> 添加简历
      </el-button>
    </div>

    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="关键词">
        <el-input v-model="searchForm.keyword" placeholder="姓名/电话/邮箱" clearable style="width: 180px" />
      </el-form-item>
      <el-form-item label="应聘职位">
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
        <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px">
          <el-option label="待筛选" value="PENDING" />
          <el-option label="筛选中" value="SCREENING" />
          <el-option label="面试中" value="INTERVIEWING" />
          <el-option label="Offer中" value="OFFERING" />
          <el-option label="已入职" value="HIRED" />
          <el-option label="已拒绝" value="REJECTED" />
        </el-select>
      </el-form-item>
      <el-form-item label="渠道">
        <el-select v-model="searchForm.channel" placeholder="请选择渠道" clearable style="width: 120px">
          <el-option label="招聘网站" value="WEBSITE" />
          <el-option label="内部推荐" value="REFERRAL" />
          <el-option label="猎头" value="HEADHUNTER" />
          <el-option label="校园招聘" value="CAMPUS" />
          <el-option label="其他" value="OTHER" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="resumeList" border v-loading="loading">
      <el-table-column prop="candidateName" label="姓名" width="100" />
      <el-table-column prop="gender" label="性别" width="80" />
      <el-table-column prop="age" label="年龄" width="80" />
      <el-table-column prop="phone" label="电话" width="120" />
      <el-table-column prop="email" label="邮箱" width="150" show-overflow-tooltip />
      <el-table-column prop="positionName" label="应聘职位" width="120" />
      <el-table-column prop="education" label="学历" width="80">
        <template slot-scope="scope">
          {{ getEducationText(scope.row.education) }}
        </template>
      </el-table-column>
      <el-table-column prop="workYears" label="工作年限" width="80">
        <template slot-scope="scope">
          {{ scope.row.workYears || '不限' }}年
        </template>
      </el-table-column>
      <el-table-column prop="channel" label="渠道" width="100">
        <template slot-scope="scope">
          {{ getChannelText(scope.row.channel) }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="isDuplicate" label="是否重复" width="100">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.isDuplicate" type="danger">是</el-tag>
          <el-tag v-else type="success">否</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template slot-scope="scope">
          <el-button type="text" size="small" @click="handleView(scope.row)">查看</el-button>
          <el-button type="text" size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button type="text" size="small" @click="handleScreening(scope.row)">筛选</el-button>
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="800px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="姓名" prop="candidateName">
              <el-input v-model="form.candidateName" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="性别" prop="gender">
              <el-select v-model="form.gender" placeholder="请选择性别" style="width: 100%">
                <el-option label="男" value="MALE" />
                <el-option label="女" value="FEMALE" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="年龄" prop="age">
              <el-input-number v-model="form.age" :min="16" :max="70" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="电话" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="身份证号" prop="idCard">
              <el-input v-model="form.idCard" placeholder="请输入身份证号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="籍贯" prop="birthplace">
              <el-input v-model="form.birthplace" placeholder="请输入籍贯" />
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
            <el-form-item label="期望薪资" prop="expectedSalary">
              <el-input v-model="form.expectedSalary" placeholder="请输入期望薪资" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="学历" prop="education">
              <el-select v-model="form.education" placeholder="请选择学历" style="width: 100%">
                <el-option label="不限" value="UNLIMITED" />
                <el-option label="大专" value="COLLEGE" />
                <el-option label="本科" value="BACHELOR" />
                <el-option label="硕士" value="MASTER" />
                <el-option label="博士" value="DOCTOR" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="毕业院校" prop="school">
              <el-input v-model="form.school" placeholder="请输入毕业院校" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="专业" prop="major">
              <el-input v-model="form.major" placeholder="请输入专业" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="工作年限" prop="workYears">
              <el-input-number v-model="form.workYears" :min="0" :max="50" style="width: 100%">
                <template slot="append">年</template>
              </el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="渠道" prop="channel">
              <el-select v-model="form.channel" placeholder="请选择渠道" style="width: 100%">
                <el-option label="招聘网站" value="WEBSITE" />
                <el-option label="内部推荐" value="REFERRAL" />
                <el-option label="猎头" value="HEADHUNTER" />
                <el-option label="校园招聘" value="CAMPUS" />
                <el-option label="其他" value="OTHER" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="当前状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="待筛选" value="PENDING" />
                <el-option label="筛选中" value="SCREENING" />
                <el-option label="面试中" value="INTERVIEWING" />
                <el-option label="Offer中" value="OFFERING" />
                <el-option label="已入职" value="HIRED" />
                <el-option label="已拒绝" value="REJECTED" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="工作经历" prop="workExperience">
          <el-input
            v-model="form.workExperience"
            type="textarea"
            placeholder="请输入工作经历"
            :rows="3"
          />
        </el-form-item>
        <el-form-item label="项目经验" prop="projectExperience">
          <el-input
            v-model="form.projectExperience"
            type="textarea"
            placeholder="请输入项目经验"
            :rows="3"
          />
        </el-form-item>
        <el-form-item label="技能特长" prop="skills">
          <el-input
            v-model="form.skills"
            type="textarea"
            placeholder="请输入技能特长"
            :rows="3"
          />
        </el-form-item>
        <el-form-item label="自我评价" prop="selfEvaluation">
          <el-input
            v-model="form.selfEvaluation"
            type="textarea"
            placeholder="请输入自我评价"
            :rows="3"
          />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            placeholder="请输入备注"
            :rows="2"
          />
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </span>
    </el-dialog>

    <el-dialog title="简历详情" :visible.sync="detailVisible" width="800px">
      <el-descriptions :column="3" border v-if="currentResume">
        <el-descriptions-item label="姓名">{{ currentResume.candidateName }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ currentResume.gender }}</el-descriptions-item>
        <el-descriptions-item label="年龄">{{ currentResume.age }}岁</el-descriptions-item>
        <el-descriptions-item label="电话">{{ currentResume.phone }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ currentResume.email }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ currentResume.idCard }}</el-descriptions-item>
        <el-descriptions-item label="应聘职位">{{ currentResume.positionName }}</el-descriptions-item>
        <el-descriptions-item label="期望薪资">{{ currentResume.expectedSalary }}</el-descriptions-item>
        <el-descriptions-item label="渠道">{{ getChannelText(currentResume.channel) }}</el-descriptions-item>
        <el-descriptions-item label="学历">{{ getEducationText(currentResume.education) }}</el-descriptions-item>
        <el-descriptions-item label="毕业院校">{{ currentResume.school }}</el-descriptions-item>
        <el-descriptions-item label="专业">{{ currentResume.major }}</el-descriptions-item>
        <el-descriptions-item label="工作年限">{{ currentResume.workYears || 0 }}年</el-descriptions-item>
        <el-descriptions-item label="当前状态">
          <el-tag :type="getStatusType(currentResume.status)">
            {{ getStatusText(currentResume.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="是否重复">
          <el-tag :type="currentResume.isDuplicate ? 'danger' : 'success'">
            {{ currentResume.isDuplicate ? '是' : '否' }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <el-divider>工作经历</el-divider>
      <div v-if="currentResume.workExperience">{{ currentResume.workExperience }}</div>
      <el-divider>项目经验</el-divider>
      <div v-if="currentResume.projectExperience">{{ currentResume.projectExperience }}</div>
      <el-divider>技能特长</el-divider>
      <div v-if="currentResume.skills">{{ currentResume.skills }}</div>
      <el-divider>自我评价</el-divider>
      <div v-if="currentResume.selfEvaluation">{{ currentResume.selfEvaluation }}</div>
      <el-divider>备注</el-divider>
      <div v-if="currentResume.remark">{{ currentResume.remark }}</div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="detailVisible = false">关闭</el-button>
      </span>
    </el-dialog>

    <el-dialog title="添加筛选评估" :visible.sync="screeningVisible" width="600px">
      <el-form :model="screeningForm" :rules="screeningRules" ref="screeningFormRef" label-width="100px">
        <el-form-item label="简历">
          <el-input :value="currentResume?.candidateName" disabled />
        </el-form-item>
        <el-form-item label="筛选类型" prop="screeningType">
          <el-select v-model="screeningForm.screeningType" placeholder="请选择筛选类型" style="width: 100%">
            <el-option label="HR初筛" value="HR_SCREENING" />
            <el-option label="技术评估" value="TECHNICAL_EVALUATION" />
            <el-option label="经理评估" value="MANAGER_EVALUATION" />
          </el-select>
        </el-form-item>
        <el-form-item label="筛选人" prop="screenerName">
          <el-input v-model="screeningForm.screenerName" placeholder="请输入筛选人" />
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="screeningVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreateScreening">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import {
  getResumePage, getResume, createResume, updateResume, deleteResume,
  getActivePositions, createScreening
} from '@/api'

export default {
  name: 'Resume',
  data() {
    return {
      loading: false,
      resumeList: [],
      positionOptions: [],
      total: 0,
      searchForm: {
        current: 1,
        size: 10,
        keyword: '',
        positionId: null,
        status: '',
        channel: ''
      },
      dialogVisible: false,
      dialogTitle: '添加简历',
      detailVisible: false,
      screeningVisible: false,
      currentResume: null,
      form: {
        id: null,
        candidateName: '',
        gender: '',
        age: 25,
        phone: '',
        email: '',
        idCard: '',
        birthplace: '',
        positionId: null,
        positionName: '',
        expectedSalary: '',
        education: '',
        school: '',
        major: '',
        workYears: 0,
        channel: '',
        status: 'PENDING',
        workExperience: '',
        projectExperience: '',
        skills: '',
        selfEvaluation: '',
        remark: ''
      },
      screeningForm: {
        resumeId: null,
        screeningType: 'HR_SCREENING',
        screenerName: ''
      },
      rules: {
        candidateName: [
          { required: true, message: '请输入姓名', trigger: 'blur' }
        ],
        phone: [
          { required: true, message: '请输入电话', trigger: 'blur' }
        ],
        positionId: [
          { required: true, message: '请选择应聘职位', trigger: 'change' }
        ]
      },
      screeningRules: {
        screeningType: [
          { required: true, message: '请选择筛选类型', trigger: 'change' }
        ],
        screenerName: [
          { required: true, message: '请输入筛选人', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.fetchPositionOptions()
    this.fetchData()
  },
  methods: {
    fetchPositionOptions() {
      getActivePositions().then(res => {
        this.positionOptions = res.data || []
      })
    },
    fetchData() {
      this.loading = true
      getResumePage(this.searchForm).then(res => {
        this.resumeList = res.data?.records || []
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
        status: '',
        channel: ''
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
      this.dialogTitle = '添加简历'
      this.resetForm()
      this.dialogVisible = true
    },
    handleView(row) {
      getResume(row.id).then(res => {
        this.currentResume = res.data
        this.detailVisible = true
      })
    },
    handleEdit(row) {
      this.dialogTitle = '编辑简历'
      getResume(row.id).then(res => {
        this.form = { ...res.data }
        this.dialogVisible = true
      })
    },
    handleScreening(row) {
      this.currentResume = row
      this.screeningForm.resumeId = row.id
      this.screeningForm.screenerName = ''
      this.screeningVisible = true
    },
    handleCreateScreening() {
      this.$refs.screeningFormRef.validate(valid => {
        if (valid) {
          createScreening(this.screeningForm).then(() => {
            this.$message.success('创建筛选评估成功')
            this.screeningVisible = false
            this.fetchData()
          })
        }
      })
    },
    handlePositionChange(val) {
      const position = this.positionOptions.find(item => item.id === val)
      if (position) {
        this.form.positionName = position.positionName
      }
    },
    handleDelete(row) {
      this.$confirm('确定要删除该简历吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteResume(row.id).then(() => {
          this.$message.success('删除成功')
          this.fetchData()
        })
      }).catch(() => {})
    },
    handleSubmit() {
      this.$refs.formRef.validate(valid => {
        if (valid) {
          const action = this.form.id ? updateResume : createResume
          action(this.form).then(() => {
            this.$message.success(this.form.id ? '更新成功' : '添加成功')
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
        candidateName: '',
        gender: '',
        age: 25,
        phone: '',
        email: '',
        idCard: '',
        birthplace: '',
        positionId: null,
        positionName: '',
        expectedSalary: '',
        education: '',
        school: '',
        major: '',
        workYears: 0,
        channel: '',
        status: 'PENDING',
        workExperience: '',
        projectExperience: '',
        skills: '',
        selfEvaluation: '',
        remark: ''
      }
    },
    getEducationText(value) {
      const map = {
        'UNLIMITED': '不限',
        'COLLEGE': '大专',
        'BACHELOR': '本科',
        'MASTER': '硕士',
        'DOCTOR': '博士'
      }
      return map[value] || value
    },
    getChannelText(value) {
      const map = {
        'WEBSITE': '招聘网站',
        'REFERRAL': '内部推荐',
        'HEADHUNTER': '猎头',
        'CAMPUS': '校园招聘',
        'OTHER': '其他'
      }
      return map[value] || value
    },
    getStatusText(value) {
      const map = {
        'PENDING': '待筛选',
        'SCREENING': '筛选中',
        'INTERVIEWING': '面试中',
        'OFFERING': 'Offer中',
        'HIRED': '已入职',
        'REJECTED': '已拒绝'
      }
      return map[value] || value
    },
    getStatusType(value) {
      const map = {
        'PENDING': 'info',
        'SCREENING': 'warning',
        'INTERVIEWING': 'primary',
        'OFFERING': 'success',
        'HIRED': 'success',
        'REJECTED': 'danger'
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
