<template>
  <div class="page-container">
    <div class="search-bar">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="耗材">
          <el-select v-model="query.consumableId" placeholder="全部耗材" clearable filterable>
            <el-option v-for="c in consumables" :key="c.id" :label="c.name" :value="c.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="yyyy-MM-dd"
            @change="onDateChange"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="部门">
          <el-input v-model="query.department" placeholder="领用部门" clearable></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="loadData">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <div>
        <el-button type="success" icon="el-icon-download" @click="handleExport">导出Excel</el-button>
        <el-button type="primary" icon="el-icon-plus" @click="openDialog()">新增出库</el-button>
      </div>
    </div>

    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="outNo" label="出库单号" width="170"></el-table-column>
        <el-table-column prop="consumableName" label="耗材名称" min-width="140"></el-table-column>
        <el-table-column prop="consumableCode" label="编码" width="110"></el-table-column>
        <el-table-column prop="specification" label="规格" width="100"></el-table-column>
        <el-table-column prop="quantity" label="数量" width="80" align="center">
          <template slot-scope="{ row }">
            <el-tag type="danger" effect="plain" size="mini">-{{ row.quantity }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="unit" label="单位" width="70" align="center"></el-table-column>
        <el-table-column prop="outDate" label="出库日期" width="110"></el-table-column>
        <el-table-column prop="department" label="领用部门" width="110"></el-table-column>
        <el-table-column prop="receiver" label="领用人" width="90"></el-table-column>
        <el-table-column prop="usePurpose" label="用途" min-width="150" show-overflow-tooltip></el-table-column>
        <el-table-column prop="operatorName" label="操作人" width="90"></el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
          <template slot-scope="{ row }">
            <el-popconfirm title="删除将回滚库存，确认？" @confirm="handleDelete(row.id)">
              <el-button slot="reference" type="text" size="small" style="color: #F56C6C;">删除</el-button>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap">
        <el-pagination
          :current-page.sync="query.page"
          :page-size.sync="query.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        ></el-pagination>
      </div>
    </div>

    <el-dialog :visible.sync="dialogVisible" title="新增出库" width="520px" :destroy-on-close="true">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="耗材" prop="consumableId">
          <el-select v-model="form.consumableId" placeholder="选择耗材" filterable style="width: 100%">
            <el-option v-for="c in consumables" :key="c.id" :label="`${c.name}(${c.code}) 库存:${c.currentStock}`" :value="c.id"></el-option>
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="数量" prop="quantity">
              <el-input-number v-model="form.quantity" :min="1" style="width: 100%"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出库日期" prop="outDate">
              <el-date-picker v-model="form.outDate" type="date" value-format="yyyy-MM-dd" placeholder="选择日期" style="width: 100%"></el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="部门" prop="department">
              <el-input v-model="form.department" placeholder="领用部门"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="领用人" prop="receiver">
              <el-input v-model="form.receiver" placeholder="领用人姓名"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="用途">
          <el-input v-model="form.usePurpose" placeholder="使用目的"></el-input>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getStockOutList, createStockOut, deleteStockOut } from '@/api/stockOut'
import { getConsumableList } from '@/api/consumable'

export default {
  name: 'StockOutList',
  data() {
    return {
      loading: false,
      submitting: false,
      tableData: [],
      total: 0,
      consumables: [],
      dialogVisible: false,
      dateRange: null,
      query: { consumableId: '', startDate: '', endDate: '', department: '', page: 1, size: 10 },
      form: {
        consumableId: '', quantity: 1, outDate: '', department: '', receiver: '', usePurpose: '', remark: ''
      },
      formRules: {
        consumableId: [{ required: true, message: '请选择耗材', trigger: 'change' }],
        quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
        outDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
        department: [{ required: true, message: '请输入部门', trigger: 'blur' }],
        receiver: [{ required: true, message: '请输入领用人', trigger: 'blur' }]
      }
    }
  },
  mounted() {
    this.loadData()
    this.loadConsumables()
  },
  methods: {
    onDateChange(val) {
      this.query.startDate = val ? val[0] : ''
      this.query.endDate = val ? val[1] : ''
    },
    resetQuery() {
      Object.assign(this.query, { consumableId: '', startDate: '', endDate: '', department: '', page: 1 })
      this.dateRange = null
      this.loadData()
    },
    async loadData() {
      this.loading = true
      try {
        const params = { ...this.query }
        Object.keys(params).forEach(k => { if (!params[k]) delete params[k] })
        const res = await getStockOutList(params)
        this.tableData = (res.data && res.data.list) || []
        this.total = (res.data && res.data.total) || 0
      } finally {
        this.loading = false
      }
    },
    async loadConsumables() {
      const res = await getConsumableList({ page: 1, size: 1000 })
      this.consumables = (res.data && res.data.list) || []
    },
    openDialog() {
      Object.assign(this.form, { consumableId: '', quantity: 1, outDate: '', department: '', receiver: '', usePurpose: '', remark: '' })
      this.dialogVisible = true
    },
    async handleSubmit() {
      try {
        await this.$refs.formRef.validate()
      } catch (e) {
        return
      }
      this.submitting = true
      try {
        await createStockOut(this.form)
        this.$message.success('出库成功')
        this.dialogVisible = false
        this.loadData()
        this.loadConsumables()
      } finally {
        this.submitting = false
      }
    },
    async handleDelete(id) {
      await deleteStockOut(id)
      this.$message.success('删除成功，库存已回滚')
      this.loadData()
    },
    handleExport() {
      const params = new URLSearchParams()
      if (this.query.consumableId) params.append('consumableId', this.query.consumableId)
      if (this.query.startDate) params.append('startDate', this.query.startDate)
      if (this.query.endDate) params.append('endDate', this.query.endDate)
      if (this.query.department) params.append('department', this.query.department)
      const url = '/api/stock-out/export?' + params.toString()
      const xhr = new XMLHttpRequest()
      xhr.open('GET', url, true)
      xhr.responseType = 'blob'
      xhr.setRequestHeader('Authorization', 'Bearer ' + localStorage.getItem('token'))
      xhr.onload = () => {
        if (xhr.status === 200) {
          const blob = new Blob([xhr.response], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
          const link = document.createElement('a')
          link.href = URL.createObjectURL(blob)
          link.download = '出库记录.xlsx'
          link.click()
          URL.revokeObjectURL(link.href)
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
.page-container { max-width: 1200px; margin: 0 auto; }
.search-bar {
  display: flex; align-items: flex-start; justify-content: space-between;
  background: #fff; border-radius: 14px; padding: 20px 24px 4px;
  margin-bottom: 20px; box-shadow: 0 2px 12px rgba(0,0,0,0.04); border: 1px solid #f0f0f0;
}
.search-form { flex: 1; }
.table-card {
  background: #fff; border-radius: 14px; padding: 20px 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04); border: 1px solid #f0f0f0;
}
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
