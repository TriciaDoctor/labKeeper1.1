<template>
  <el-container class="main-layout">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="sidebar">
      <div class="logo-area" @click="$router.push('/dashboard')">
        <i class="el-icon-s-cooperation" style="font-size: 28px; color: #fff;"></i>
        <span v-show="!isCollapse" class="logo-text">LabKeeper</span>
      </div>
      <el-menu
        :default-active="$route.path"
        :collapse="isCollapse"
        router
        background-color="transparent"
        text-color="rgba(255,255,255,0.75)"
        active-text-color="#fff"
        class="sidebar-menu"
      >
        <el-menu-item index="/dashboard">
          <i class="el-icon-odometer"></i>
          <span slot="title">仪表盘</span>
        </el-menu-item>

        <el-submenu index="consumable-group">
          <template slot="title">
            <i class="el-icon-goods"></i>
            <span>耗材管理</span>
          </template>
          <el-menu-item index="/consumables">
            <i class="el-icon-goods"></i>
            <span slot="title">耗材列表</span>
          </el-menu-item>
          <el-menu-item index="/categories">
            <i class="el-icon-folder-opened"></i>
            <span slot="title">分类管理</span>
          </el-menu-item>
        </el-submenu>

        <el-submenu index="stock-group">
          <template slot="title">
            <i class="el-icon-data-line"></i>
            <span>库存管理</span>
          </template>
          <el-menu-item index="/stock-in">
            <i class="el-icon-download"></i>
            <span slot="title">入库记录</span>
          </el-menu-item>
          <el-menu-item index="/stock-out">
            <i class="el-icon-upload2"></i>
            <span slot="title">出库记录</span>
          </el-menu-item>
        </el-submenu>

        <el-submenu v-if="isAdmin" index="system-group">
          <template slot="title">
            <i class="el-icon-setting"></i>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/users">
            <i class="el-icon-user"></i>
            <span slot="title">用户管理</span>
          </el-menu-item>
          <el-menu-item index="/operation-logs">
            <i class="el-icon-document"></i>
            <span slot="title">操作日志</span>
          </el-menu-item>
        </el-submenu>
      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-container>
      <el-header class="topbar">
        <div class="topbar-left">
          <i
            :class="isCollapse ? 'el-icon-s-unfold' : 'el-icon-s-fold'"
            class="collapse-btn"
            @click="isCollapse = !isCollapse"
          ></i>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="topbar-right">
          <el-dropdown @command="handleCommand">
            <span class="user-dropdown">
              <el-avatar :size="32" class="user-avatar">
                {{ userInfo.realName ? userInfo.realName[0] : 'U' }}
              </el-avatar>
              <span class="user-name">{{ userInfo.realName || userInfo.username }}</span>
              <i class="el-icon-arrow-down"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="password">
                <i class="el-icon-lock"></i>修改密码
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <i class="el-icon-switch-button"></i>退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main-content">
        <transition name="fade-slide" mode="out-in">
          <router-view />
        </transition>
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import { mapState, mapGetters } from 'vuex'

export default {
  name: 'MainLayout',
  data() {
    return {
      isCollapse: false
    }
  },
  computed: {
    ...mapState(['userInfo']),
    ...mapGetters(['isAdmin'])
  },
  methods: {
    handleCommand(cmd) {
      if (cmd === 'logout') {
        this.$confirm('确定要退出登录吗？', '提示', {
          type: 'warning'
        }).then(() => {
          this.$store.commit('LOGOUT')
          this.$router.push('/login')
        }).catch(() => {})
      } else if (cmd === 'password') {
        this.$router.push('/change-password')
      }
    }
  }
}
</script>

<style scoped>
.main-layout {
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  background: linear-gradient(180deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  transition: width 0.3s ease;
  overflow-x: hidden;
  overflow-y: auto;
  box-shadow: 2px 0 12px rgba(0,0,0,0.15);
}

.sidebar::-webkit-scrollbar {
  width: 0;
}

.logo-area {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  height: 64px;
  color: #fff;
  cursor: pointer;
  border-bottom: 1px solid rgba(255,255,255,0.08);
  transition: all 0.3s;
}

.logo-area:hover {
  background: rgba(255,255,255,0.05);
}

.logo-text {
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 1px;
  background: linear-gradient(135deg, #e2e2e2, #a8d8ea);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.sidebar-menu {
  border-right: none;
}

.sidebar-menu >>> .el-menu-item.is-active {
  background: rgba(255,255,255,0.12) !important;
  border-right: 3px solid #a8d8ea;
}

.sidebar-menu >>> .el-menu-item:hover,
.sidebar-menu >>> .el-submenu__title:hover {
  background: rgba(255,255,255,0.06) !important;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  padding: 0 20px;
  z-index: 10;
}

.topbar-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #555;
  transition: color 0.2s;
}

.collapse-btn:hover {
  color: #0f3460;
}

.topbar-right {
  display: flex;
  align-items: center;
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #333;
}

.user-avatar {
  background: linear-gradient(135deg, #0f3460, #a8d8ea);
  color: #fff;
  font-weight: 600;
}

.user-name {
  font-size: 14px;
}

.main-content {
  background: #f5f7fa;
  overflow-y: auto;
  padding: 20px;
}

/* 路由切换动画 */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.25s ease;
}

.fade-slide-enter {
  opacity: 0;
  transform: translateY(12px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-12px);
}
</style>
