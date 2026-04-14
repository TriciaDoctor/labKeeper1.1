<template>
  <div class="page-container">
    <!-- 搜索区 -->
    <div class="search-bar">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="耗材名称">
          <el-input v-model="query.name" placeholder="请输入名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="编码">
          <el-input v-model="query.code" placeholder="请输入编码" clearable></el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="query.categoryId" placeholder="全部分类" clearable>
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="库存预警">
          <el-switch v-model="query.stockWarning"></el-switch>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="loadData">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button v-if="isAdmin" type="primary" icon="el-icon-plus" @click="openDialog(null)">新增耗材</el-button>
      <el-button type="success" icon="el-icon-download" @click="handleExport">导出Excel</el-button>
    </div>

    <!-- 表格 -->
    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="code" label="编码" width="120"></el-table-column>
        <el-table-column prop="name" label="耗材名称" min-width="150"></el-table-column>
        <el-table-column prop="categoryName" label="分类" width="110"></el-table-column>
        <el-table-column prop="specification" label="规格" width="110"></el-table-column>
        <el-table-column prop="brand" label="品牌" width="100"></el-table-column>
        <el-table-column prop="unit" label="单位" width="70" align="center"></el-table-column>
        <el-table-column prop="currentStock" label="库存" width="90" align="center">
          <template slot-scope="{ row }">
            <el-tag :type="row.stockWarning ? 'danger' : 'success'" effect="plain" size="mini">
              {{ row.currentStock }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="minStock" label="最低库存" width="90" align="center"></el-table-column>
        <el-table-column prop="price" label="单价(元)" width="100" align="right">
          <template slot-scope="{ row }">{{ row.price ? '¥' + row.price : '-' }}</template>
        </el-table-column>
        <el-table-column prop="storageLocation" label="存放位置" width="120"></el-table-column>
        <el-table-column v-if="isAdmin" label="操作" width="140" fixed="right">
          <template slot-scope="{ row }">
            <el-button type="text" size="small" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确认删除该耗材？" @confirm="handleDelete(row.id)">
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

    <!-- 新增/编辑对话框 -->
    <el-dialog
      :visible.sync="dialogVisible"
      :title="editingId ? '编辑耗材' : '新增耗材'"
      width="600px"
      :destroy-on-close="true"
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="90px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="编码" prop="code">
              <el-input v-model="form.code" placeholder="如 HX-001"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="名称" prop="name">
              <el-input v-model="form.name" placeholder="耗材名称"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 100%">
                <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规格">
              <el-input v-model="form.specification" placeholder="规格型号"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="单位">
              <el-input v-model="form.unit" placeholder="如 瓶、个、盒"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品牌">
              <el-input v-model="form.brand" placeholder="品牌"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="供应商">
              <el-input v-model="form.supplier" placeholder="供应商名称"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单价">
              <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="最低库存">
              <el-input-number v-model="form.minStock" :min="0" style="width: 100%"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="存放位置">
              <el-input v-model="form.storageLocation" placeholder="如 A区-3柜"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注信息"></el-input>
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
import { getConsumableList, createConsumable, updateConsumable, deleteConsumable } from '@/api/consumable'
import { getCategoryList } from '@/api/category'
import { mapGetters } from 'vuex'

export default {
  name: 'ConsumableList',
  data() {
    return {
      loading: false,
      submitting: false,
      tableData: [],
      total: 0,
      categories: [],
      dialogVisible: false,
      editingId: null,
      query: { name: '', code: '', categoryId: '', stockWarning: false, page: 1, size: 10 },
      form: {
        code: '', name: '', categoryId: '', specification: '', unit: '',
        brand: '', supplier: '', price: null, minStock: 0, storageLocation: '', remark: ''
      },
      formRules: {
        code: [{ required: true, message: '请输入编码', trigger: 'blur' }],
        name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
        categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }]
      }
    }
  },
  computed: {
    ...mapGetters(['isAdmin'])
  },
  mounted() {
    this.loadData()
    this.loadCategories()
  },
  methods: {
    resetQuery() {
      Object.assign(this.query, { name: '', code: '', categoryId: '', stockWarning: false, page: 1 })
      this.loadData()
    },
    async loadData() {
      this.loading = true
      try {
        const params = { ...this.query }
        if (!params.stockWarning) delete params.stockWarning
        if (!params.name) delete params.name
        if (!params.code) delete params.code
        if (!params.categoryId) delete params.categoryId
        const res = await getConsumableList(params)
        this.tableData = (res.data && res.data.list) || []
        this.total = (res.data && res.data.total) || 0
      } finally {
        this.loading = false
      }
    },
    async loadCategories() {
      const res = await getCategoryList()
      this.categories = res.data || []
    },
    openDialog(row) {
      if (row) {
        this.editingId = row.id
        Object.assign(this.form, {
          code: row.code, name: row.name, categoryId: row.categoryId,
          specification: row.specification, unit: row.unit, brand: row.brand,
          supplier: row.supplier, price: row.price, minStock: row.minStock,
          storageLocation: row.storageLocation, remark: row.remark
        })
      } else {
        this.editingId = null
        Object.assign(this.form, {
          code: '', name: '', categoryId: '', specification: '', unit: '',
          brand: '', supplier: '', price: null, minStock: 0, storageLocation: '', remark: ''
        })
      }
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
        if (this.editingId) {
          await updateConsumable(this.editingId, this.form)
          this.$message.success('更新成功')
        } else {
          await createConsumable(this.form)
          this.$message.success('添加成功')
        }
        this.dialogVisible = false
        this.loadData()
      } finally {
        this.submitting = false
      }
    },
    async handleDelete(id) {
      await deleteConsumable(id)
      this.$message.success('删除成功')
      this.loadData()
    },
    handleExport() {
      const params = new URLSearchParams()
      if (this.query.name) params.append('name', this.query.name)
      if (this.query.code) params.append('code', this.query.code)
      if (this.query.categoryId) params.append('categoryId', this.query.categoryId)
      if (this.query.stockWarning) params.append('stockWarning', true)
      const token = localStorage.getItem('token')
      const url = '/api/consumables/export?' + params.toString()
      const link = document.createElement('a')
      // 使用 XMLHttpRequest 携带 token 下载
      const xhr = new XMLHttpRequest()
      xhr.open('GET', url, true)
      xhr.setRequestHeader('Authorization', 'Bearer ' + token)
      xhr.responseType = 'blob'
      xhr.onload = () => {
        if (xhr.status === 200) {
          const blob = new Blob([xhr.response])
          const downloadUrl = window.URL.createObjectURL(blob)
          link.href = downloadUrl
          link.download = '耗材列表.xlsx'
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
.page-container {
  max-width: 1200px;
  margin: 0 auto;
}

.search-bar {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  background: #fff;
  border-radius: 14px;
  padding: 20px 24px 4px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
  border: 1px solid #f0f0f0;
}

.search-form {
  flex: 1;
}

.table-card {
  background: #fff;
  border-radius: 14px;
  padding: 20px 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
  border: 1px solid #f0f0f0;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
