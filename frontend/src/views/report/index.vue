<template>
  <div class="page-container">
    <div class="page-header">
      <div class="page-title">招聘数据报表</div>
      <el-button type="primary" @click="handleRefresh">
        <i class="el-icon-refresh"></i> 刷新数据
      </el-button>
    </div>

    <el-row :gutter="20" class="mb-20">
      <el-col :span="6">
        <div class="stat-card stat-card--blue">
          <div class="stat-title">招聘职位数</div>
          <div class="stat-value">{{ overviewStats.position?.totalCount || 0 }}</div>
          <div class="stat-footer">
            其中招聘中：<span class="highlight">{{ overviewStats.position?.activeCount || 0 }}</span> 个
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card--green">
          <div class="stat-title">简历总数</div>
          <div class="stat-value">{{ overviewStats.resume?.totalCount || 0 }}</div>
          <div class="stat-footer">
            已入职：<span class="highlight">{{ overviewStats.resume?.hiredCount || 0 }}</span> 人
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card--orange">
          <div class="stat-title">面试总数</div>
          <div class="stat-value">{{ overviewStats.interview?.totalCount || 0 }}</div>
          <div class="stat-footer">
            通过率：<span class="highlight">{{ interviewPassRate }}%</span>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card--purple">
          <div class="stat-title">Offer发放数</div>
          <div class="stat-value">{{ overviewStats.offer?.sentCount || 0 }}</div>
          <div class="stat-footer">
            接受率：<span class="highlight">{{ offerAcceptRate }}%</span>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <div class="chart-container">
          <div class="chart-header">
            <div class="chart-title">渠道转化率</div>
          </div>
          <div ref="channelChart" class="chart"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-container">
          <div class="chart-header">
            <div class="chart-title">岗位填充周期</div>
          </div>
          <div ref="positionCycleChart" class="chart"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <div class="chart-container">
          <div class="chart-header">
            <div class="chart-title">面试通过率</div>
          </div>
          <div ref="interviewPassChart" class="chart"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-container">
          <div class="chart-header">
            <div class="chart-title">月度入职趋势</div>
          </div>
          <div ref="monthlyTrendChart" class="chart"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <div class="chart-container">
          <div class="chart-header">
            <div class="chart-title">部门招聘统计</div>
          </div>
          <div ref="deptChart" class="chart"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <div class="page-container">
          <div class="page-header">
            <div class="page-title">渠道转化明细</div>
          </div>
          <el-table :data="channelConversionList" border>
            <el-table-column prop="channel" label="渠道" width="120">
              <template slot-scope="scope">
                <el-tag>{{ getChannelText(scope.row.channel) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="totalResumes" label="简历数" />
            <el-table-column prop="screeningPassed" label="筛选通过" />
            <el-table-column prop="interviewed" label="已面试" />
            <el-table-column prop="interviewPassed" label="面试通过" />
            <el-table-column prop="offerSent" label="已发Offer" />
            <el-table-column prop="hired" label="已入职" />
            <el-table-column prop="conversionRate" label="转化率">
              <template slot-scope="scope">
                <span :class="getRateClass(scope.row.conversionRate)">
                  {{ scope.row.conversionRate || 0 }}%
                </span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="page-container">
          <div class="page-header">
            <div class="page-title">职位填充明细</div>
          </div>
          <el-table :data="positionFillList" border>
            <el-table-column prop="positionName" label="职位名称" min-width="150" />
            <el-table-column prop="deptName" label="部门" width="100" />
            <el-table-column prop="headcount" label="招聘人数" />
            <el-table-column prop="filledCount" label="已入职" />
            <el-table-column prop="fillDays" label="填充天数">
              <template slot-scope="scope">
                <span v-if="scope.row.fillDays">{{ scope.row.fillDays }}天</span>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="avgFillDays" label="平均填充">
              <template slot-scope="scope">
                <span v-if="scope.row.avgFillDays">{{ scope.row.avgFillDays }}天</span>
                <span v-else>-</span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import {
  getChannelConversionRate, getPositionFillCycle, getInterviewPassRate,
  getRecruitmentOverview, getMonthlyHireTrend, getDeptRecruitmentStats
} from '@/api'

export default {
  name: 'Report',
  data() {
    return {
      overviewStats: {},
      channelConversionList: [],
      positionFillList: [],
      interviewPassList: [],
      monthlyHireTrend: [],
      deptRecruitmentStats: [],
      channelChart: null,
      positionCycleChart: null,
      interviewPassChart: null,
      monthlyTrendChart: null,
      deptChart: null
    }
  },
  computed: {
    interviewPassRate() {
      const interview = this.overviewStats.interview || {}
      if (!interview.totalCount || interview.totalCount === 0) return 0
      return Math.round((interview.passedCount || 0) / interview.totalCount * 100)
    },
    offerAcceptRate() {
      const offer = this.overviewStats.offer || {}
      if (!offer.sentCount || offer.sentCount === 0) return 0
      return Math.round((offer.acceptedCount || 0) / offer.sentCount * 100)
    }
  },
  mounted() {
    this.fetchData()
  },
  beforeDestroy() {
    this.chartResizeHandler && window.removeEventListener('resize', this.chartResizeHandler)
    this.disposeCharts()
  },
  methods: {
    disposeCharts() {
      this.channelChart && this.channelChart.dispose()
      this.positionCycleChart && this.positionCycleChart.dispose()
      this.interviewPassChart && this.interviewPassChart.dispose()
      this.monthlyTrendChart && this.monthlyTrendChart.dispose()
      this.deptChart && this.deptChart.dispose()
    },
    fetchData() {
      Promise.all([
        getRecruitmentOverview(),
        getChannelConversionRate(),
        getPositionFillCycle(),
        getInterviewPassRate(),
        getMonthlyHireTrend(),
        getDeptRecruitmentStats()
      ]).then(res => {
        this.overviewStats = res[0].data || {}
        this.channelConversionList = res[1].data || []
        this.positionFillList = res[2].data || []
        this.interviewPassList = res[3].data || []
        this.monthlyHireTrend = res[4].data || []
        this.deptRecruitmentStats = res[5].data || []
        
        this.$nextTick(() => {
          this.initCharts()
        })
      })
    },
    handleRefresh() {
      this.fetchData()
      this.$message.success('数据已刷新')
    },
    initCharts() {
      this.initChannelChart()
      this.initPositionCycleChart()
      this.initInterviewPassChart()
      this.initMonthlyTrendChart()
      this.initDeptChart()
      
      this.chartResizeHandler = () => {
        this.channelChart && this.channelChart.resize()
        this.positionCycleChart && this.positionCycleChart.resize()
        this.interviewPassChart && this.interviewPassChart.resize()
        this.monthlyTrendChart && this.monthlyTrendChart.resize()
        this.deptChart && this.deptChart.resize()
      }
      window.addEventListener('resize', this.chartResizeHandler)
    },
    initChannelChart() {
      const el = this.$refs.channelChart
      if (!el) return
      
      if (this.channelChart) {
        this.channelChart.dispose()
      }
      
      this.channelChart = echarts.init(el)
      
      const channelData = this.channelConversionList || []
      const xData = channelData.map(item => this.getChannelText(item.channel))
      const resumeData = channelData.map(item => item.totalResumes || 0)
      const hiredData = channelData.map(item => item.hired || 0)
      
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        legend: {
          data: ['简历数', '入职数']
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: xData
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '简历数',
            type: 'bar',
            data: resumeData,
            itemStyle: {
              color: '#409EFF'
            }
          },
          {
            name: '入职数',
            type: 'bar',
            data: hiredData,
            itemStyle: {
              color: '#67C23A'
            }
          }
        ]
      }
      
      this.channelChart.setOption(option)
    },
    initPositionCycleChart() {
      const el = this.$refs.positionCycleChart
      if (!el) return
      
      if (this.positionCycleChart) {
        this.positionCycleChart.dispose()
      }
      
      this.positionCycleChart = echarts.init(el)
      
      const positionData = this.positionFillList || []
      const xData = positionData.slice(0, 10).map(item => item.positionName)
      const avgFillDays = positionData.slice(0, 10).map(item => item.avgFillDays || 0)
      
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          },
          formatter: '{b}<br/>平均填充天数: {c}天'
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: xData,
          axisLabel: {
            interval: 0,
            rotate: 30
          }
        },
        yAxis: {
          type: 'value',
          name: '天数'
        },
        series: [
          {
            name: '平均填充天数',
            type: 'bar',
            data: avgFillDays,
            itemStyle: {
              color: '#E6A23C'
            }
          }
        ]
      }
      
      this.positionCycleChart.setOption(option)
    },
    initInterviewPassChart() {
      const el = this.$refs.interviewPassChart
      if (!el) return
      
      if (this.interviewPassChart) {
        this.interviewPassChart.dispose()
      }
      
      this.interviewPassChart = echarts.init(el)
      
      const interviewData = this.interviewPassList || []
      const roundLabels = ['一面', '二面', '三面', '终面']
      const passedData = interviewData.map(item => item.passedCount || 0)
      const totalData = interviewData.map(item => item.totalCount || 0)
      
      const option = {
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['面试总数', '通过数']
        },
        radar: {
          indicator: [
            { name: '一面', max: 100 },
            { name: '二面', max: 100 },
            { name: '三面', max: 100 },
            { name: '终面', max: 100 }
          ]
        },
        series: [
          {
            type: 'radar',
            data: [
              {
                value: totalData.length > 0 ? totalData : [0, 0, 0, 0],
                name: '面试总数',
                itemStyle: {
                  color: '#409EFF'
                }
              },
              {
                value: passedData.length > 0 ? passedData : [0, 0, 0, 0],
                name: '通过数',
                itemStyle: {
                  color: '#67C23A'
                }
              }
            ]
          }
        ]
      }
      
      this.interviewPassChart.setOption(option)
    },
    initMonthlyTrendChart() {
      const el = this.$refs.monthlyTrendChart
      if (!el) return
      
      if (this.monthlyTrendChart) {
        this.monthlyTrendChart.dispose()
      }
      
      this.monthlyTrendChart = echarts.init(el)
      
      const trendData = this.monthlyHireTrend || []
      const xData = trendData.map(item => item.month)
      const hireData = trendData.map(item => item.hireCount || 0)
      const offerData = trendData.map(item => item.offerCount || 0)
      const interviewData = trendData.map(item => item.interviewCount || 0)
      
      const option = {
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['入职数', 'Offer数', '面试数']
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: xData
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '入职数',
            type: 'line',
            data: hireData,
            smooth: true,
            itemStyle: {
              color: '#67C23A'
            },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
                { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
              ])
            }
          },
          {
            name: 'Offer数',
            type: 'line',
            data: offerData,
            smooth: true,
            itemStyle: {
              color: '#E6A23C'
            }
          },
          {
            name: '面试数',
            type: 'line',
            data: interviewData,
            smooth: true,
            itemStyle: {
              color: '#409EFF'
            }
          }
        ]
      }
      
      this.monthlyTrendChart.setOption(option)
    },
    initDeptChart() {
      const el = this.$refs.deptChart
      if (!el) return
      
      if (this.deptChart) {
        this.deptChart.dispose()
      }
      
      this.deptChart = echarts.init(el)
      
      const deptData = this.deptRecruitmentStats || []
      const xData = deptData.map(item => item.deptName)
      const positionData = deptData.map(item => item.positionCount || 0)
      const resumeData = deptData.map(item => item.resumeCount || 0)
      const hireData = deptData.map(item => item.hireCount || 0)
      
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        legend: {
          data: ['职位数', '简历数', '入职数']
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: xData
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '职位数',
            type: 'bar',
            data: positionData,
            itemStyle: {
              color: '#409EFF'
            }
          },
          {
            name: '简历数',
            type: 'bar',
            data: resumeData,
            itemStyle: {
              color: '#E6A23C'
            }
          },
          {
            name: '入职数',
            type: 'bar',
            data: hireData,
            itemStyle: {
              color: '#67C23A'
            }
          }
        ]
      }
      
      this.deptChart.setOption(option)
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
    getRateClass(rate) {
      if (!rate) return ''
      if (rate >= 30) return 'high-rate'
      if (rate >= 15) return 'medium-rate'
      return 'low-rate'
    }
  }
}
</script>

<style lang="scss" scoped>
.mb-20 {
  margin-bottom: 20px;
}
.stat-card {
  padding: 20px;
  border-radius: 4px;
  color: #fff;
  &--blue {
    background: linear-gradient(135deg, #409EFF, #66B1FF);
  }
  &--green {
    background: linear-gradient(135deg, #67C23A, #85CE61);
  }
  &--orange {
    background: linear-gradient(135deg, #E6A23C, #F4C977);
  }
  &--purple {
    background: linear-gradient(135deg, #909399, #A6A9AD);
  }
  .stat-title {
    font-size: 14px;
    opacity: 0.9;
  }
  .stat-value {
    font-size: 36px;
    font-weight: bold;
    margin: 10px 0;
  }
  .stat-footer {
    font-size: 12px;
    opacity: 0.8;
    .highlight {
      font-weight: bold;
      opacity: 1;
    }
  }
}
.chart-container {
  background: #fff;
  border-radius: 4px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}
.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
.chart {
  height: 300px;
}
.high-rate {
  color: #67c23a;
  font-weight: bold;
}
.medium-rate {
  color: #e6a23c;
  font-weight: bold;
}
.low-rate {
  color: #f56c6c;
  font-weight: bold;
}
</style>
