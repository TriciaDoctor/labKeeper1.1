import Vue from 'vue'
import VueRouter from 'vue-router'

Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '仪表盘', icon: 'el-icon-odometer' }
      },
      {
        path: 'consumables',
        name: 'Consumables',
        component: () => import('@/views/consumable/ConsumableList.vue'),
        meta: { title: '耗材管理', icon: 'el-icon-goods' }
      },
      {
        path: 'categories',
        name: 'Categories',
        component: () => import('@/views/consumable/CategoryList.vue'),
        meta: { title: '分类管理', icon: 'el-icon-folder-opened' }
      },
      {
        path: 'stock-in',
        name: 'StockIn',
        component: () => import('@/views/stock/StockInList.vue'),
        meta: { title: '入库管理', icon: 'el-icon-download' }
      },
      {
        path: 'stock-out',
        name: 'StockOut',
        component: () => import('@/views/stock/StockOutList.vue'),
        meta: { title: '出库管理', icon: 'el-icon-upload2' }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/system/UserList.vue'),
        meta: { title: '用户管理', icon: 'el-icon-user', role: 'ADMIN' }
      },
      {
        path: 'operation-logs',
        name: 'OperationLogs',
        component: () => import('@/views/system/OperationLogList.vue'),
        meta: { title: '操作日志', icon: 'el-icon-document', role: 'ADMIN' }
      },
      {
        path: 'change-password',
        name: 'ChangePassword',
        component: () => import('@/views/system/ChangePassword.vue'),
        meta: { title: '修改密码', icon: 'el-icon-lock' }
      }
    ]
  }
]

const router = new VueRouter({
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/dashboard')
  } else {
    if (to.meta.role) {
      const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
      if (userInfo.role !== to.meta.role) {
        next('/dashboard')
        return
      }
    }
    next()
  }
})

export default router
