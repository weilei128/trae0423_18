<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title">职位管理</div>
      <el-button type="primary" @click="handleAdd">
        <i class="el-icon-plus"></i> 发布新职位
      </el-button>
    </div>

    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="职位名称">
        <el-input v-model="searchForm.positionName" placeholder="请输入职位名称" clearable />
      </el-form-item>
      <el-form-item label="所属部门">
        <el-select v-model="searchForm.deptId" placeholder="请选择部门" clearable style="width: 150px">
          <el-option
            v-for="item in departmentOptions"
            :key="item.id"
            :label="item.deptName"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px">
          <el-option label="招聘中" value="ACTIVE" />
          <el-option label="已关闭" value="CLOSED" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="positionList" border v-loading="loading">
      <el-table-column prop="positionName" label="职位名称" min-width="150" />
      <el-table-column prop="positionCode" label="职位编码" width="120" />
      <el-table-column prop="deptName" label="所属部门" width="120" />
      <el-table-column prop="jobType" label="工作类型" width="100" />
      <el-table-column prop="salaryMin" label="薪资范围" width="120">
        <template slot-scope="scope">
          {{ scope.row.salaryMin }} - {{ scope.row.salaryMax }}K
        </template>
      </el-table-column>
      <el-table-column prop="headcount" label="招聘人数" width="100">
        <template slot-scope="scope">
          {{ scope.row.filledCount || 0 }} / {{ scope.row.headcount }}
        </template>
      </el-table-column>
      <el-table-column prop="deadline" label="截止日期" width="120" />
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'info'">
            {{ scope.row.status === 'ACTIVE' ? '招聘中' : '已关闭' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template slot-scope="scope">
          <el-button type="text" size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button type="text" size="small" v-if="scope.row.status === 'ACTIVE'" @click="handleClose(scope.row)">关闭</el-button>
          <el-button type="text" size="small" v-if="scope.row.status === 'CLOSED'" @click="handleReopen(scope.row)">重新发布</el-button>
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="700px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="职位名称" prop="positionName">
              <el-input v-model="form.positionName" placeholder="请输入职位名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="职位编码" prop="positionCode">
              <el-input v-model="form.positionCode" placeholder="请输入职位编码" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属部门" prop="deptId">
              <el-select v-model="form.deptId" placeholder="请选择部门" style="width: 100%" @change="handleDeptChange">
                <el-option
                  v-for="item in departmentOptions"
                  :key="item.id"
                  :label="item.deptName"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工作地点" prop="jobLocation">
              <el-input v-model="form.jobLocation" placeholder="请输入工作地点" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="工作类型" prop="jobType">
              <el-select v-model="form.jobType" placeholder="请选择工作类型" style="width: 100%">
                <el-option label="全职" value="FULL_TIME" />
                <el-option label="兼职" value="PART_TIME" />
                <el-option label="实习" value="INTERN" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工作经验" prop="experience">
              <el-select v-model="form.experience" placeholder="请选择工作经验" style="width: 100%">
                <el-option label="不限" value="UNLIMITED" />
                <el-option label="1年以内" value="WITHIN_1_YEAR" />
                <el-option label="1-3年" value="1_TO_3_YEARS" />
                <el-option label="3-5年" value="3_TO_5_YEARS" />
                <el-option label="5-10年" value="5_TO_10_YEARS" />
                <el-option label="10年以上" value="OVER_10_YEARS" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学历要求" prop="education">
              <el-select v-model="form.education" placeholder="请选择学历要求" style="width: 100%">
                <el-option label="不限" value="UNLIMITED" />
                <el-option label="大专" value="COLLEGE" />
                <el-option label="本科" value="BACHELOR" />
                <el-option label="硕士" value="MASTER" />
                <el-option label="博士" value="DOCTOR" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="招聘人数" prop="headcount">
              <el-input-number v-model="form.headcount" :min="1" :max="100" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="薪资最低" prop="salaryMin">
              <el-input-number v-model="form.salaryMin" :min="0" :max="1000" :precision="1" style="width: 100%">
                <template slot="append">K</template>
              </el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="薪资最高" prop="salaryMax">
              <el-input-number v-model="form.salaryMax" :min="0" :max="1000" :precision="1" style="width: 100%">
                <template slot="append">K</template>
              </el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="截止日期" prop="deadline">
          <el-date-picker
            v-model="form.deadline"
            type="date"
            placeholder="请选择截止日期"
            value-format="yyyy-MM-dd"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="职位描述" prop="jobDescription">
          <el-input
            v-model="form.jobDescription"
            type="textarea"
            placeholder="请输入职位描述"
            :rows="4"
          />
        </el-form-item>
        <el-form-item label="任职要求" prop="jobRequirements">
          <el-input
            v-model="form.jobRequirements"
            type="textarea"
            placeholder="请输入任职要求"
            :rows="4"
          />
        </el-form-item>
        <el-form-item label="福利待遇" prop="benefits">
          <el-input
            v-model="form.benefits"
            type="textarea"
            placeholder="请输入福利待遇"
            :rows="3"
          />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="紧急招聘" prop="isUrgent">
              <el-radio-group v-model="form.isUrgent">
                <el-radio :label="1">是</el-radio>
                <el-radio :label="0">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="优先级" prop="priority">
              <el-select v-model="form.priority" placeholder="请选择优先级" style="width: 100%">
                <el-option label="低" :value="1" />
                <el-option label="中" :value="2" />
                <el-option label="高" :value="3" />
                <el-option label="紧急" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { getPositionPage, getPosition, getActivePositions, createPosition, updatePosition, closePosition, reopenPosition, deletePosition, getDepartmentList } from '@/api'

export default {
  name: 'Position',
  data() {
    return {
      loading: false,
      positionList: [],
      departmentOptions: [],
      total: 0,
      searchForm: {
        current: 1,
        size: 10,
        positionName: '',
        deptId: null,
        status: ''
      },
      dialogVisible: false,
      dialogTitle: '发布新职位',
      form: {
        id: null,
        positionName: '',
        positionCode: '',
        deptId: null,
        deptName: '',
        jobLocation: '',
        jobType: 'FULL_TIME',
        experience: 'UNLIMITED',
        education: 'UNLIMITED',
        salaryMin: 0,
        salaryMax: 0,
        headcount: 1,
        filledCount: 0,
        jobDescription: '',
        jobRequirements: '',
        benefits: '',
        deadline: '',
        isUrgent: 0,
        priority: 2
      },
      rules: {
        positionName: [
          { required: true, message: '请输入职位名称', trigger: 'blur' }
        ],
        positionCode: [
          { required: true, message: '请输入职位编码', trigger: 'blur' }
        ],
        deptId: [
          { required: true, message: '请选择部门', trigger: 'change' }
        ]
      }
    }
  },
  created() {
    this.fetchDepartmentList()
    this.fetchData()
  },
  methods: {
    fetchDepartmentList() {
      getDepartmentList().then(res => {
        this.departmentOptions = res.data || []
      })
    },
    fetchData() {
      this.loading = true
      getPositionPage(this.searchForm).then(res => {
        this.positionList = res.data?.records || []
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
        positionName: '',
        deptId: null,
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
      this.dialogTitle = '发布新职位'
      this.resetForm()
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.dialogTitle = '编辑职位'
      getPosition(row.id).then(res => {
        this.form = { ...res.data }
        this.dialogVisible = true
      })
    },
    handleDeptChange(val) {
      const dept = this.departmentOptions.find(item => item.id === val)
      if (dept) {
        this.form.deptName = dept.deptName
      }
    },
    handleClose(row) {
      this.$confirm('确定要关闭该职位吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        closePosition(row.id).then(() => {
          this.$message.success('关闭成功')
          this.fetchData()
        })
      }).catch(() => {})
    },
    handleReopen(row) {
      reopenPosition(row.id).then(() => {
        this.$message.success('重新发布成功')
        this.fetchData()
      })
    },
    handleDelete(row) {
      this.$confirm('确定要删除该职位吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deletePosition(row.id).then(() => {
          this.$message.success('删除成功')
          this.fetchData()
        })
      }).catch(() => {})
    },
    handleSubmit() {
      this.$refs.formRef.validate(valid => {
        if (valid) {
          const action = this.form.id ? updatePosition : createPosition
          action(this.form).then(() => {
            this.$message.success(this.form.id ? '更新成功' : '发布成功')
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
        positionName: '',
        positionCode: '',
        deptId: null,
        deptName: '',
        jobLocation: '',
        jobType: 'FULL_TIME',
        experience: 'UNLIMITED',
        education: 'UNLIMITED',
        salaryMin: 0,
        salaryMax: 0,
        headcount: 1,
        filledCount: 0,
        jobDescription: '',
        jobRequirements: '',
        benefits: '',
        deadline: '',
        isUrgent: 0,
        priority: 2
      }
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
