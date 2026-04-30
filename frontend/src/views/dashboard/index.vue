<template>
  <div class="dashboard">
    <el-row :gutter="20" class="mb-20">
      <el-col :span="6">
        <div class="stat-card stat-card--blue">
          <div class="stat-title">招聘职位数</div>
          <div class="stat-value">{{ overviewStats.position?.totalCount || 0 }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card--green">
          <div class="stat-title">简历总数</div>
          <div class="stat-value">{{ overviewStats.resume?.totalCount || 0 }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card--orange">
          <div class="stat-title">Offer发放数</div>
          <div class="stat-value">{{ overviewStats.offer?.sentCount || 0 }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card--purple">
          <div class="stat-title">已入职人数</div>
          <div class="stat-value">{{ overviewStats.resume?.hiredCount || 0 }}</div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <div class="page-container">
          <div class="page-header">
            <div class="page-title">简历状态分布</div>
          </div>
          <el-table :data="resumeStatusList" border style="width: 100%">
            <el-table-column prop="status" label="状态">
              <template slot-scope="scope">
                <el-tag :type="getStatusType(scope.row.status)">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="count" label="数量" />
            <el-table-column label="占比">
              <template slot-scope="scope">
                <el-progress 
                  :percentage="getPercentage(scope.row.count, overviewStats.resume?.totalCount)" 
                  :stroke-width="10"
                />
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="page-container">
          <div class="page-header">
            <div class="page-title">招聘快速入口</div>
          </div>
          <el-row :gutter="20">
            <el-col :span="12" class="mb-20">
              <el-card class="quick-card" shadow="hover" @click.native="$router.push('/position')">
                <i class="el-icon-suitcase quick-icon"></i>
                <span class="quick-text">发布新职位</span>
              </el-card>
            </el-col>
            <el-col :span="12" class="mb-20">
              <el-card class="quick-card" shadow="hover" @click.native="$router.push('/resume')">
                <i class="el-icon-document quick-icon"></i>
                <span class="quick-text">查看简历库</span>
              </el-card>
            </el-col>
            <el-col :span="12" class="mb-20">
              <el-card class="quick-card" shadow="hover" @click.native="$router.push('/interview')">
                <i class="el-icon-chat-dot-round quick-icon"></i>
                <span class="quick-text">安排面试</span>
              </el-card>
            </el-col>
            <el-col :span="12" class="mb-20">
              <el-card class="quick-card" shadow="hover" @click.native="$router.push('/onboarding')">
                <i class="el-icon-user quick-icon"></i>
                <span class="quick-text">办理入职</span>
              </el-card>
            </el-col>
          </el-row>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getRecruitmentOverview } from '@/api'

export default {
  name: 'Dashboard',
  data() {
    return {
      overviewStats: {}
    }
  },
  computed: {
    resumeStatusList() {
      const resume = this.overviewStats.resume || {}
      return [
        { status: 'SUBMITTED', count: resume.submittedCount || 0 },
        { status: 'SCREENING', count: resume.screeningCount || 0 },
        { status: 'INTERVIEWED', count: resume.interviewedCount || 0 },
        { status: 'OFFERED', count: resume.offeredCount || 0 },
        { status: 'HIRED', count: resume.hiredCount || 0 },
        { status: 'REJECTED', count: resume.rejectedCount || 0 }
      ]
    }
  },
  created() {
    this.fetchData()
  },
  methods: {
    fetchData() {
      getRecruitmentOverview().then(res => {
        this.overviewStats = res.data
      })
    },
    getStatusType(status) {
      const typeMap = {
        'SUBMITTED': 'primary',
        'SCREENING': 'warning',
        'INTERVIEWED': 'info',
        'OFFERED': 'success',
        'HIRED': 'success',
        'REJECTED': 'danger'
      }
      return typeMap[status] || 'info'
    },
    getStatusText(status) {
      const textMap = {
        'SUBMITTED': '已提交',
        'SCREENING': '筛选中',
        'INTERVIEWED': '已面试',
        'OFFERED': '已发Offer',
        'HIRED': '已入职',
        'REJECTED': '已拒绝'
      }
      return textMap[status] || status
    },
    getPercentage(count, total) {
      if (!total || total === 0) return 0
      return Math.round((count / total) * 100)
    }
  }
}
</script>

<style lang="scss" scoped>
.dashboard {
  .quick-card {
    cursor: pointer;
    text-align: center;
    transition: all 0.3s;
    &:hover {
      transform: translateY(-2px);
      .quick-icon {
        color: #409EFF;
      }
    }
  }
  .quick-icon {
    font-size: 36px;
    color: #909399;
    margin-bottom: 10px;
    transition: all 0.3s;
  }
  .quick-text {
    font-size: 14px;
    color: #606266;
  }
}
</style>
