<template>
  <div class="page-container">
    <div class="table-card">
      <div class="card-header">
        <h3>分类管理</h3>
        <el-button v-if="isAdmin" type="primary" icon="el-icon-plus" @click="openDialog(null)">新增分类</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading" stripe row-key="id" style="width: 100%">
        <el-table-column prop="name" label="分类名称" min-width="180"></el-table-column>
        <el-table-column prop="code" label="分类编码" width="150"></el-table-column>
        <el-table-column prop="sort" label="排序" width="80" align="center"></el-table-column>
        <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column v-if="isAdmin" label="操作" width="140" fixed="right">
          <template slot-scope="{ row }">
            <el-button type="text" size="small" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确认删除该分类？" @confirm="handleDelete(row.id)">
              <el-button slot="reference" type="text" size="small" style="color: #F56C6C;">删除</el-button>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog
      :visible.sync="dialogVisible"
      :title="editingId ? '编辑分类' : '新增分类'"
      width="480px"
      :destroy-on-close="true"
    >
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="分类名称"></el-input>
        </el-form-item>
        <el-form-item label="编码">
          <el-input v-model="form.code" placeholder="分类编码"></el-input>
        </el-form-item>
        <el-form-item label="上级分类">
          <el-select v-model="form.parentId" placeholder="顶级分类" clearable style="width: 100%">
            <el-option label="无（顶级分类）" :value="0"></el-option>
            <el-option
              v-for="c in filteredCategories"
              :key="c.id"
              :label="c.name"
              :value="c.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" style="width: 100%"></el-input-number>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注"></el-input>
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
import { getCategoryList, createCategory, updateCategory, deleteCategory } from '@/api/category'
import { mapGetters } from 'vuex'

export default {
  name: 'CategoryList',
  data() {
    return {
      loading: false,
      submitting: false,
      tableData: [],
      dialogVisible: false,
      editingId: null,
      form: { name: '', code: '', parentId: 0, sort: 0, remark: '' },
      formRules: {
        name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
      }
    }
  },
  computed: {
    ...mapGetters(['isAdmin']),
    filteredCategories() {
      return this.tableData.filter(c => c.id !== this.editingId)
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const res = await getCategoryList()
        this.tableData = res.data || []
      } finally {
        this.loading = false
      }
    },
    openDialog(row) {
      if (row) {
        this.editingId = row.id
        Object.assign(this.form, { name: row.name, code: row.code, parentId: row.parentId || 0, sort: row.sort || 0, remark: row.remark || '' })
      } else {
        this.editingId = null
        Object.assign(this.form, { name: '', code: '', parentId: 0, sort: 0, remark: '' })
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
          await updateCategory(this.editingId, this.form)
          this.$message.success('更新成功')
        } else {
          await createCategory(this.form)
          this.$message.success('添加成功')
        }
        this.dialogVisible = false
        this.loadData()
      } finally {
        this.submitting = false
      }
    },
    async handleDelete(id) {
      await deleteCategory(id)
      this.$message.success('删除成功')
      this.loadData()
    }
  }
}
</script>

<style scoped>
.page-container {
  max-width: 1200px;
  margin: 0 auto;
}

.table-card {
  background: #fff;
  border-radius: 14px;
  padding: 20px 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
  border: 1px solid #f0f0f0;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.card-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}
</style>
