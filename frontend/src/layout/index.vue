<template>
  <div class="layout-container">
    <el-container>
      <el-aside :width="sidebarWidth" class="layout-aside">
        <el-menu
          :default-active="activeMenu"
          :collapse="sidebarCollapsed"
          :collapse-transition="false"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
          router
        >
          <el-menu-item index="/dashboard">
            <i class="el-icon-data-analysis"></i>
            <span slot="title">数据概览</span>
          </el-menu-item>
          <el-menu-item index="/department">
            <i class="el-icon-office-building"></i>
            <span slot="title">部门管理</span>
          </el-menu-item>
          <el-menu-item index="/position">
            <i class="el-icon-suitcase"></i>
            <span slot="title">职位管理</span>
          </el-menu-item>
          <el-menu-item index="/resume">
            <i class="el-icon-document"></i>
            <span slot="title">简历库</span>
          </el-menu-item>
          <el-menu-item index="/screening">
            <i class="el-icon-search"></i>
            <span slot="title">筛选评估</span>
          </el-menu-item>
          <el-menu-item index="/interview">
            <i class="el-icon-chat-dot-round"></i>
            <span slot="title">面试管理</span>
          </el-menu-item>
          <el-menu-item index="/offer">
            <i class="el-icon-message"></i>
            <span slot="title">Offer管理</span>
          </el-menu-item>
          <el-menu-item index="/onboarding">
            <i class="el-icon-user"></i>
            <span slot="title">入职办理</span>
          </el-menu-item>
          <el-menu-item index="/report">
            <i class="el-icon-pie-chart"></i>
            <span slot="title">招聘报表</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header class="layout-header">
          <div class="header-left">
            <div class="logo">
              <span v-if="!sidebarCollapsed" class="logo-text">招聘管理平台</span>
              <span v-else class="logo-text">HR</span>
            </div>
            <i class="el-icon-s-fold fold-btn" @click="toggleSidebar" v-if="!sidebarCollapsed"></i>
            <i class="el-icon-s-unfold fold-btn" @click="toggleSidebar" v-else></i>
          </div>
          <div class="header-right">
            <span class="user-info">管理员</span>
          </div>
        </el-header>
        <el-main class="layout-main">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'Layout',
  computed: {
    ...mapGetters(['sidebarCollapsed']),
    activeMenu() {
      return this.$route.path
    },
    sidebarWidth() {
      return this.sidebarCollapsed ? '64px' : '200px'
    }
  },
  methods: {
    toggleSidebar() {
      this.$store.dispatch('toggleSidebar')
    }
  }
}
</script>

<style lang="scss" scoped>
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  .logo-text {
    font-size: 18px;
    font-weight: 600;
    color: #fff;
  }
}

.fold-btn {
  margin-left: 20px;
  font-size: 18px;
  cursor: pointer;
  color: #606266;
  &:hover {
    color: #409EFF;
  }
}

.header-left {
  display: flex;
  align-items: center;
}

.header-right {
  display: flex;
  align-items: center;
  .user-info {
    color: #606266;
    font-size: 14px;
  }
}
</style>
