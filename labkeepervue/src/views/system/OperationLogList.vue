<template>
  <div class="log-container">
    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="queryParams" size="small">
        <el-form-item label="操作人">
          <el-input v-model="queryParams.username" placeholder="请输入操作人" clearable @keyup.enter.native="handleSearch" />
        </el-form-item>
        <el-form-item label="操作模块">
          <el-select v-model="queryParams.module" placeholder="全部模块" clearable>
            <el-option label="耗材管理" value="耗材管理" />
            <el-option label="入库管理" value="入库管理" />
            <el-option label="出库管理" value="出库管理" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="yyyy-MM-dd"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
          <el-button type="success" icon="el-icon-download" @click="handleExport">导出Excel</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card shadow="never" style="margin-top: 15px">
      <el-table :data="logList" border stripe style="width: 100%">
        <el-table-column prop="username" label="操作人" width="100" />
        <el-table-column prop="module" label="操作模块" width="100" />
        <el-table-column prop="action" label="操作动作" width="120" />
        <el-table-column prop="method" label="请求方法" width="220" show-overflow-tooltip />
        <el-table-column prop="ip" label="操作IP" width="130" />
        <el-table-column label="操作状态" width="90" align="center">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 0 ? 'success' : 'danger'" size="mini">
              {{ scope.row.status === 0 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="errorMsg" label="错误信息" show-overflow-tooltip />
        <el-table-column prop="costTime" label="耗时(ms)" width="90" align="center" />
        <el-table-column prop="createTime" label="操作时间" width="160" />
      </el-table>
      <el-pagination
        style="margin-top: 15px; text-align: right"
        @current-change="handlePageChange"
        :current-page="queryParams.page"
        :page-size="queryParams.size"
        :total="total"
        layout="total, prev, pager, next"
      />
    </el-card>
  </div>
</template>

<script>
import { getOperationLogs } from '@/api/operationLog'

export default {
  name: 'OperationLogList',
  data() {
    return {
      logList: [],
      total: 0,
      dateRange: null,
      queryParams: {
        username: '',
        module: '',
        startDate: '',
        endDate: '',
        page: 1,
        size: 10
      }
    }
  },
  created() {
    this.loadData()
  },
  methods: {
    async loadData() {
      if (this.dateRange && this.dateRange.length === 2) {
        this.queryParams.startDate = this.dateRange[0]
        this.queryParams.endDate = this.dateRange[1]
      } else {
        this.queryParams.startDate = ''
        this.queryParams.endDate = ''
      }
      const res = await getOperationLogs(this.queryParams)
      this.logList = res.data.list
      this.total = res.data.total
    },
    handleSearch() {
      this.queryParams.page = 1
      this.loadData()
    },
    handleReset() {
      this.queryParams = { username: '', module: '', startDate: '', endDate: '', page: 1, size: 10 }
      this.dateRange = null
      this.loadData()
    },
    handlePageChange(page) {
      this.queryParams.page = page
      this.loadData()
    },
    handleExport() {
      const params = new URLSearchParams()
      if (this.queryParams.username) params.append('username', this.queryParams.username)
      if (this.queryParams.module) params.append('module', this.queryParams.module)
      if (this.dateRange && this.dateRange.length === 2) {
        params.append('startDate', this.dateRange[0])
        params.append('endDate', this.dateRange[1])
      }
      const token = localStorage.getItem('token')
      const url = '/api/operation-logs/export?' + params.toString()
      const xhr = new XMLHttpRequest()
      xhr.open('GET', url, true)
      xhr.setRequestHeader('Authorization', 'Bearer ' + token)
      xhr.responseType = 'blob'
      xhr.onload = () => {
        if (xhr.status === 200) {
          const blob = new Blob([xhr.response])
          const downloadUrl = window.URL.createObjectURL(blob)
          const link = document.createElement('a')
          link.href = downloadUrl
          link.download = '操作日志.xlsx'
          link.click()
          window.URL.revokeObjectURL(downloadUrl)
          this.$message.success('导出成功')
        } else {
          this.$message.error('导出失败')
        }
      }
      xhr.send()
    }
  }
}
</script>

<style scoped>
.log-container {
  padding: 0;
}
.search-card {
  margin-bottom: 0;
}
</style>
